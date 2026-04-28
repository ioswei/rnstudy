package com.sisyphe.mirror

import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.NewTagFlowLayout
import com.sisyphe.framework.view.SearchTitleXView
import com.sisyphe.framework.view.adapter.NewTagAdapter
import com.sisyphe.mirror.event.SearchStoreCleanEvent
import com.sisyphe.mirror.event.SearchStoreEvent
import com.sisyphe.mirror.event.SearchStoreHistoryEvent
import com.sisyphe.mirror.storage.SearchGoodsHistoryDB
import com.sisyphe.mirror.storage.SearchStoreHistoryEntity
import com.sisyphe.mirror.viewModel.SearchViewModel
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivitySearchStoreBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.ActivityScope.mirrorSearchStore, name = "镜像店-搜索门店")
class SearchStoreActivity : AppCompatActivity() {

    @Inject
    lateinit var viewModel: SearchViewModel

    lateinit var binding: LibMirrorActivitySearchStoreBinding

    @Autowired(name = CommonConstant.BundleKey.CURRENT_LOCATION_LATITUDE)
    @JvmField
    var latitude: Double = -1.0

    @Autowired(name = CommonConstant.BundleKey.CURRENT_LOCATION_LONGITUDE)
    @JvmField
    var longitude: Double = -1.0

    @Autowired(name = CommonConstant.BundleKey.TITLE)
    @JvmField
    var cityName = ""

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_TYPE)
    @JvmField
    var locationCity = ""

    /**
     * 页面来源 [Router.FragmentScope.mirrorIndexFragment] [Router.ActivityScope.shopSearch]
     */
    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    lateinit var sourceFrom: String

    /**
     * 默认图标收缩向下
     */
    private val tagAdapter by lazy {
        NewTagAdapter(
            context = this,
            arrayListOf(),
            layout = binding.libMirrorActivitySearchStoreHistoryRecyclerView
        )
    }

    private val searchHistoryDao by lazy {
        Room.databaseBuilder(applicationContext, SearchGoodsHistoryDB::class.java, SearchGoodsHistoryDB.databaseName)
            .fallbackToDestructiveMigration()
            .build()
            .daoStore()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
        binding = LibMirrorActivitySearchStoreBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
    }

    override fun onResume() {
        super.onResume()
        getTagData()
    }

    private fun initView() {
        binding.libMirrorActivitySearchStoreTitle.apply {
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
            setHintStr("搜索全国门店")
            setContentStr("", true)
        }

        initTagList()
        initHistoryArea()
    }

    /**
     * 默认图标收缩向下
     */
    private var isDown = true

    private fun initTagList() {
        with(binding.libMirrorActivitySearchStoreHistoryRecyclerView) {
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
                            binding.libMirrorActivitySearchStoreTitle.setContentStr(keyWord.trim(), false)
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
            is SearchStoreHistoryEvent -> {
                val keyword = event.keyWord
                saveHistory(keyword)
                binding.libMirrorActivitySearchStoreTitle.setContentStr(keyword)
            }
        }
    }

    private var resultFragment: Fragment? = null

    /**
     * 搜索
     */
    private fun searchKeyWord(keyWord: String) {
        if (keyWord.isNotEmpty()) {
            binding.libMirrorActivitySearchResult.visibility = View.VISIBLE
            if (resultFragment != null) {
                EventBus.getDefault().post(SearchStoreEvent(keyWord))
            } else {
                resultFragment = ARouter.getInstance().build(Router.FragmentScope.mirrorSearchStoreResultFragment)
                    .withDouble(CommonConstant.BundleKey.CURRENT_LOCATION_LATITUDE, latitude)
                    .withDouble(CommonConstant.BundleKey.CURRENT_LOCATION_LONGITUDE, longitude)
                    .withString(CommonConstant.BundleKey.CATEGORY_TYPE, locationCity)
                    .withString(CommonConstant.BundleKey.KEY_WORD, keyWord)
                    .withString(CommonConstant.BundleKey.TITLE, cityName)
                    .withString(CommonConstant.BundleKey.SOURCE_FROM, sourceFrom)
                    .navigation() as Fragment
                with(supportFragmentManager.beginTransaction()) {
                    resultFragment?.let {
                        add(R.id.lib_mirror_activity_search_result, it)
                        show(it)
                        commit()
                    }
                }
            }



            viewModel.moveStoreHistoryToFirst(keyWord, searchHistoryDao)
            lifecycleScope.launch(Dispatchers.IO) {
                delay(100)
                withContext(Dispatchers.Main) {
                    getTagData()
                }
            }
        } else {
            binding.libMirrorActivitySearchResult.visibility = View.GONE
            EventBus.getDefault().post(SearchStoreCleanEvent())
        }
    }

    private var isLock = false

    @Synchronized
    private fun saveHistory(keyword: String) {
        synchronized(this) {
            if (!isLock) {
                isLock = true
                lifecycleScope.launch(Dispatchers.IO) {
                    searchHistoryDao.insertIfNoExist(SearchStoreHistoryEntity(keyword = keyword))
                    withContext(Dispatchers.Main) {
                        isLock = false
                    }
                }
            }
        }
    }

    private fun initHistoryArea() {
        binding.libMirrorActivitySearchStoreHistoryClearButton.setRepeatClickListener {
            viewModel.clearStoreSearchHistory(searchHistoryDao).observe(this) {
                binding.libMirrorActivitySearchStoreHistoryArea.visibility = View.GONE
            }
        }
    }

    /**
     * 获取搜索历史
     */
    private fun getTagData() {
        val observable = viewModel.getSearchStoreHistory(searchHistoryDao)
        observable.observe(this) {
            if (it.isNotEmpty()) {
                binding.libMirrorActivitySearchStoreHistoryArea.visibility = View.VISIBLE

                tagAdapter.arrayList.clear()
                it.forEach { searchHistoryEntity ->
                    tagAdapter.arrayList.add(searchHistoryEntity.keyword)
                }
                tagAdapter.notifyDataChanged()
            } else {
                binding.libMirrorActivitySearchStoreHistoryArea.visibility = View.GONE
            }

            observable.removeObservers(this)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (null != currentFocus) {
            val mInputMethodManager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            return mInputMethodManager.hideSoftInputFromWindow(currentFocus?.windowToken, 0)
        }
        return super.onTouchEvent(event)

    }
}