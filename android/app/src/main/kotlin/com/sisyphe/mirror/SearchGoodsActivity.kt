package com.sisyphe.mirror

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.NewTagFlowLayout
import com.sisyphe.framework.view.SearchTitleXView
import com.sisyphe.framework.view.adapter.NewTagAdapter
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mirror.event.SearchGoodsChangeStationEvent
import com.sisyphe.mirror.event.SearchGoodsCleanEvent
import com.sisyphe.mirror.event.SearchGoodsEvent
import com.sisyphe.mirror.event.SearchGoodsHistoryEvent
import com.sisyphe.mirror.storage.SearchGoodsHistoryDB
import com.sisyphe.mirror.storage.SearchGoodsHistoryEntity
import com.sisyphe.mirror.viewModel.SearchViewModel
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivitySearchGoodsBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.ActivityScope.mirrorSearchGoods, name = "镜像店-搜索商品")
class SearchGoodsActivity : AppCompatActivity() {

    @Inject
    lateinit var viewModel: SearchViewModel

    lateinit var binding: LibMirrorActivitySearchGoodsBinding

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    @JvmField
    var storeCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.STORE_INFO_ENTITY)
    @JvmField
    var storeInfoEntity: StoreInfoEntity? = null

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    @JvmField
    var stroeType: Int = -1

    @Autowired(name = CommonConstant.BundleKey.COME_FROM_INFO)
    @JvmField
    var comeFromInfo: String = ""

    @Autowired(name = CommonConstant.BundleKey.SHOW_STORE_INFO)
    @JvmField
    var showStoreInfo: Boolean = false

    @Autowired(name = CommonConstant.BundleKey.TITLE)
    @JvmField
    var searchStr: String = ""

    @Autowired(name = Glue.mirrorDialogGlue)
    lateinit var mirrorDialogGlue: IMirrorDialogGlue

    private var configBean: IMirrorDialogGlue.ConfigBean? = null

    private var blockBean: IMirrorDialogGlue.BlockBean? = null

    /**
     * 默认图标收缩向下
     */
    private val tagAdapter by lazy {
        NewTagAdapter(
            context = this,
            arrayListOf(),
            layout = binding.libMirrorActivitySearchGoodsHistoryRecyclerView
        )
    }

    private val searchHistoryDao by lazy {
        Room.databaseBuilder(applicationContext, SearchGoodsHistoryDB::class.java, SearchGoodsHistoryDB.databaseName)
            .fallbackToDestructiveMigration()
            .build()
            .dao()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
        binding = LibMirrorActivitySearchGoodsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
    }

    override fun onResume() {
        super.onResume()
        getTagData()
    }

    private fun initView() {
        binding.libMirrorActivitySearchGoodsStoreCl.apply {
            visibility = if (comeFromInfo == "StoreSelectBookDialog" && showStoreInfo) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libMirrorActivitySearchGoodsStore.apply {
            setRepeatClickListener {
                binding.libMirrorActivitySearchGoodsChange.performClick()
            }
            text = storeInfoEntity?.showName
        }
        configBean = IMirrorDialogGlue.ConfigBean(
            storeInfoEntity = storeInfoEntity,
            comeFromInfo = 2,
        )
        blockBean = IMirrorDialogGlue.BlockBean(
            cityCallback = object : ((IMirrorDialogGlue.ConfigBean?) -> Unit) {
                override fun invoke(bean: IMirrorDialogGlue.ConfigBean?) {
                    configBean?.storeInfoEntity = bean?.storeInfoEntity
                    storeInfoEntity = bean?.storeInfoEntity
                    storeCurrentCode = bean?.storeInfoEntity?.stationCode
                    binding.libMirrorActivitySearchGoodsStore.apply {
                        text = storeInfoEntity?.showName
                    }
                    bean?.storeInfoEntity?.let {
                        EventBus.getDefault().post(
                            SearchGoodsChangeStationEvent(
                                storeInfoEntity = it
                            )
                        )
                    }
                }
            }
        )
        binding.libMirrorActivitySearchGoodsChange.apply {
            setRepeatClickListener {
                mirrorDialogGlue.glue(
                    dialogType = IMirrorDialogGlue.DialogType.SELECT_STORE,
                    fm = supportFragmentManager,
                    configBean = configBean,
                    blockBean = blockBean,
                )
            }
        }
        binding.libMirrorActivitySearchGoodsTitle.apply {
            setBackState(false)
            setClickBlock { type, searchStr ->
                when (type) {
                    SearchTitleXView.CLICK_BACK -> {
                        onBackPressed()
                    }

                    SearchTitleXView.CLICK_SEARCH -> {
                        searchKeyWord(searchStr)
                    }

                    SearchTitleXView.INPUT_CONTENT -> {
                        if (searchStr.isEmpty()) {
                            searchKeyWord(searchStr)
                        }
                    }
                }
            }
            setHintStr("搜索店内商品")
            if (comeFromInfo == "StoreSelectBookDialog") {
                setContentStr(searchStr, false)
            } else {
                setContentStr("", true)
            }
        }
        if (comeFromInfo == "StoreSelectBookDialog") {
            searchKeyWord(searchStr)
        } else {
            initTagList()
            initHistoryArea()
        }

    }

    /**
     * 默认图标收缩向下
     */
    private var isDown = true

    private fun initTagList() {
        with(binding.libMirrorActivitySearchGoodsHistoryRecyclerView) {
            setAdapter(tagAdapter)
            setOnTagClickListener(object : NewTagFlowLayout.OnTagClickListener {
                override fun onTagClick(
                    view: View?,
                    position: Int,
                    parent: NewTagFlowLayout
                ): Boolean {
                    if (position == tagAdapter.arrayList.size) {
                        isDown = !isDown
                        //设置值
                        setDown(isDown)
                    } else {
                        val keyWord = tagAdapter.arrayList[position]
                        if (keyWord.isNotEmpty()) {
                            binding.libMirrorActivitySearchGoodsTitle.setContentStr(keyWord.trim(), false)
                            searchKeyWord(keyWord)
                        }
                    }
                    tagAdapter.notifyDataChanged()
                    return true
                }
            })
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is SearchGoodsHistoryEvent -> {
                if (comeFromInfo != "StoreSelectBookDialog") {
                    val keyword = event.keyWord
                    saveHistory(keyword)
                    binding.libMirrorActivitySearchGoodsTitle.setContentStr(keyword)
                }
            }
        }
    }

    private var resultFragment: Fragment? = null

    /**
     * 搜索
     */
    private fun searchKeyWord(keyWord: String) {
        if (keyWord.isNotEmpty()) {
            binding.libMirrorActivitySearchGoodsResult.visibility = View.VISIBLE
            if (resultFragment != null) {
                EventBus.getDefault().post(SearchGoodsEvent(keyWord))
            } else {
                resultFragment?.let {
                    supportFragmentManager.beginTransaction().remove(it)
                }
                resultFragment = ARouter.getInstance()
                    .build(Router.FragmentScope.mirrorSearchGoodsResultFragment)
                    .withString(CommonConstant.BundleKey.TITLE, keyWord)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeCurrentCode)
                    .withString(CommonConstant.BundleKey.COME_FROM_INFO, comeFromInfo)
                    .withInt(CommonConstant.BundleKey.SOURCE_FROM, stroeType)
                    .navigation() as Fragment
                with(supportFragmentManager.beginTransaction()) {
                    resultFragment?.let {
                        add(R.id.lib_mirror_activity_search_goods_result, it)
                        show(it)
                        commit()
                    }
                }
            }

            if (comeFromInfo != "StoreSelectBookDialog") {
                viewModel.moveHistoryToFirst(keyWord, searchHistoryDao)
            }
            lifecycleScope.launch(Dispatchers.IO) {
                delay(100)
                withContext(Dispatchers.Main) {
                    getTagData()
                }
            }
        } else {
            if (comeFromInfo != "StoreSelectBookDialog") {
                binding.libMirrorActivitySearchGoodsResult.visibility = View.GONE
                EventBus.getDefault().post(SearchGoodsCleanEvent())
            }
        }
    }

    private var isLock = false

    @Synchronized
    private fun saveHistory(keyword: String) {
        synchronized(this) {
            if (!isLock) {
                isLock = true
                lifecycleScope.launch(Dispatchers.IO) {
                    searchHistoryDao.insertIfNoExist(SearchGoodsHistoryEntity(keyword = keyword))
                    withContext(Dispatchers.Main) {
                        isLock = false
                    }
                }
            }
        }
    }

    private fun initHistoryArea() {
        binding.libMirrorActivitySearchGoodsHistoryClearButton.setRepeatClickListener {
            viewModel.clearSearchHistory(searchHistoryDao).observe(this) {
                binding.libMirrorActivitySearchGoodsHistoryArea.visibility = View.GONE
            }
        }
    }

    /**
     * 获取搜索历史
     */
    private fun getTagData() {
        val observable = viewModel.getSearchHistory(searchHistoryDao)
        observable.observe(this) {
            if (it.isNotEmpty()) {
                binding.libMirrorActivitySearchGoodsHistoryArea.visibility = View.VISIBLE

                tagAdapter.arrayList.clear()
                it.forEach { searchHistoryEntity ->
                    tagAdapter.arrayList.add(searchHistoryEntity.keyword)
                }
                tagAdapter.notifyDataChanged()
            } else {
                binding.libMirrorActivitySearchGoodsHistoryArea.visibility = View.GONE
            }

            observable.removeObservers(this)
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }
}