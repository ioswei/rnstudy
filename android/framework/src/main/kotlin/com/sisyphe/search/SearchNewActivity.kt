package com.sisyphe.search

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.room.Room
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkActivityNewSearchBinding
import com.sisyphe.framework.event.SearchResultEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.view.NewTagFlowLayout
import com.sisyphe.framework.view.SearchTitleNewView
import com.sisyphe.framework.view.adapter.NewTagAdapter
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.pojo.request.AutomatedWordXRequest
import com.sisyphe.gaea.pojo.request.SearchPageRequest
import com.sisyphe.scan.dialog.ScanISBNBottomSheetDialog
import com.sisyphe.search.adapter.AssociatedWordAdapter
import com.sisyphe.search.event.SearchCleanCacheEvent
import com.sisyphe.search.event.SearchEvent
import com.sisyphe.search.event.SearchTabEvent
import com.sisyphe.search.storage.SearchHistoryDB
import com.sisyphe.search.storage.SearchHistoryEntity
import com.sisyphe.search.viewModel.SearchResultViewModel
import com.sisyphe.search.viewModel.SearchViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@Route(path = Router.ActivityScope.searchNewActivity, name = "搜索页面")
@AndroidEntryPoint
class SearchNewActivity : AppCompatActivity(), CoroutineScope by MainScope() {

    @Autowired(name = CommonConstant.BundleKey.SEARCH_SHADING)
    @JvmField
    var shadingKey = ""

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    @JvmField
    var sourceFrom = "其他"

    @Autowired(name = CommonConstant.BundleKey.STYLE)
    @JvmField
    var position: Int = 0

    @Autowired(name = CommonConstant.BundleKey.SHOPPINGCOUNT)
    @JvmField
    var shoppingCount: Int = 0

    @Autowired(name = CommonConstant.BundleKey.KEYWORDS)
    @JvmField
    var keywords: String? = null

    lateinit var binding: LibFrameworkActivityNewSearchBinding

    private var resultFragment: Fragment? = null

    /**
     * 当前搜索结果页选中tab,联想词根据该值进行定向搜索
     */
    private var selectTab = 0

    /**
     * 搜索历史是否有变化,有变化且返回搜索主页时,刷新主页数据
     */
    private var changeKey = false

    private var lastPosition = -1

    /**
     * 联想词
     */
    private val associatedWordAdapter by lazy {
        AssociatedWordAdapter(
            isChildren = false,
            block = { srcKeyWord, isLeft, position, associatedWordEntity ->
                val keyWord = associatedWordEntity.associationalWord
                if (isLeft) {
                    SearchSession.createSessionId(SearchSession.SearchClassType.NORM)
                    isLockAssociated = true
                    searchKeyWord(keyWord)
                    binding.libSearchActivitySearchTitle.setContentStr(keyWord.trim(), false)
                } else {
                    binding.libSearchActivitySearchTitle.setContentStr(keyWord.trim())
                }
                trackLambda("SearchPageSuggestWordClick") {
                    buildJsonObject {
                        put("SourcePage", sourceFrom)
                        put("SearchWord", srcKeyWord)
                        put("SearchSuggestWord", keyWord)
                        put("DisplaySortNo", position + 1)
                        put("SearchSession", SearchSession.getSessionId(SearchSession.SearchClassType.NORM))
                    }
                }
            },
            blockView = { srcKeyWord, position, associationalDTO ->
                if (position != lastPosition) {
                    lastPosition = position
                    trackLambda("SearchPageSuggestWordView") {
                        buildJsonObject {
                            put("SourcePage", sourceFrom)
                            put("SearchWord", srcKeyWord)
                            put("SearchSuggestWord", associationalDTO.associationalWord)
                            put("DisplaySortNo", position + 1)
                        }
                    }
                }
            }
        )
    }

    /**
     * 搜索历史
     */
    private val mTagAdapter by lazy {
        NewTagAdapter(
            context = this,
            arrayListOf(),
            layout = binding.libSearchActivitySearchHistoryRecyclerView,
            isWhiteBackGround = true
        )
    }

    @Inject
    lateinit var searchResultViewModel: SearchResultViewModel

    @Inject
    lateinit var searchViewModel: SearchViewModel

    private val searchNewViewModel: com.gaea.viewModel.SearchViewModel by viewModels()

    private var isLockAssociated = false

    private val searchHistoryDao by lazy {
        Room.databaseBuilder(
            applicationContext,
            SearchHistoryDB::class.java,
            SearchHistoryDB.databaseName
        )
            .fallbackToDestructiveMigration()
            .build()
            .dao()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        searchResultViewModel.resetSearchCondition()
        binding = LibFrameworkActivityNewSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(R.color.lib_framework_ic_color_search_base_color)
        statusBarLightMode()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
        searchResultViewModel.cleanCacheData()
        binding.libSearchActivitySearchTitle.setHotStr(shadingKey, true)
        initInputView()
        initHistoryArea()
        initTagList()

        trackLambda("SearchPageView") {
            buildJsonObject {
                put("SourcePage", sourceFrom)
            }
        }
        SearchSession.createSessionId(SearchSession.SearchClassType.NORM)
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        getPageData()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is SearchTabEvent -> {
                selectTab = event.index
            }
        }
    }

    // 搜索历史区
    private fun initHistoryArea() {
        binding.libSearchActivitySearchHistoryClearButton.setOnClickListener {
            showNormalDialog(
                contentStr = "确定删除全部历史记录?", confirmStr = "确定", cancelStr = "取消",
                mFragmentManager = supportFragmentManager
            ) {
                if (it) {
                    if (LoginJumpUtils.isLoginJump(
                            context = this@SearchNewActivity,
                            isJump = false
                        )
                    ) {
                        // 已登录,删除云端数据
                        searchNewViewModel.deleteSearch(SearchPageRequest(searchPageDetailChannel = "1")).observe(this@SearchNewActivity) {
                            binding.libSearchActivitySearchHistoryArea.visibility = View.GONE
                        }
                    } else {
                        // 未登录,删除本地数据
                        searchViewModel.clearSearchHistory(searchHistoryDao).observe(this) {
                            binding.libSearchActivitySearchHistoryArea.visibility = View.GONE
                        }
                    }
                }
            }
        }
        searchResultViewModel.getSearchKeyWord().observe(this) { keyword ->
            if (keyword.isNotEmpty()) {
                if (!LoginJumpUtils.isLoginJump(context = this@SearchNewActivity, isJump = false))
                    saveHistory(keyword)
                changeKey = true
            }
        }
    }

    private fun initAssociatedRecyclerView() {
        with(binding.libSearchActivitySearchAssociatedRecyclerView) {
            layoutManager = LinearLayoutManager(this@SearchNewActivity)
            adapter = associatedWordAdapter
            setItemViewCacheSize(-1)
        }
    }

    private fun initInputView() {
        initAssociatedRecyclerView()

        binding.libSearchActivitySearchTitle.apply {
            setClickBlock { type, content, isShader ->
                when (type) {
                    SearchTitleNewView.CLICK_BACK -> {
                        onBackPressed()
                    }

                    SearchTitleNewView.CLICK_SCAN -> {
                        ScanISBNBottomSheetDialog().showNow(supportFragmentManager, "ScanISBNBottomSheetDialog")
                    }

                    SearchTitleNewView.CLICK_SEARCH -> {
                        SearchSession.createSessionId(SearchSession.SearchClassType.NORM)
                        searchKeyWord(content, "是（默认）" == isShader)
                    }

                    SearchTitleNewView.INPUT_CONTENT -> {
                        if (content.isNotEmpty()) {
                            isLockAssociated = false
                            requestAssociated(content)
                        } else {
                            // 输入栏为空回退到主页
                            searchResultViewModel.resetSearchCondition()
                            isLockAssociated = true
                            binding.libSearchActivitySearchAssociatedArea.visibility = View.GONE
                            binding.libSearchActivitySearchResult.visibility = View.GONE
                            if (changeKey) {
                                getPageData()
                            }
                            changeKey = false
                            EventBus.getDefault().post(SearchCleanCacheEvent(""))
                            EventBus.getDefault().post(SearchResultEvent(0))
                        }
                    }
                }
            }
            setFocusBlock { hasFocus, content ->
                if (hasFocus) {
                    isLockAssociated = false
                    requestAssociated(content)
                } else {
                    isLockAssociated = true
                    binding.libSearchActivitySearchAssociatedArea.visibility = View.GONE
                }
            }
            post { showHideSearch(true) }
        }
    }

    /**
     * 搜索
     */
    private fun searchKeyWord(keyWord: String, isHint: Boolean = false) {
        if (keyWord.isNotEmpty()) {
            binding.libSearchActivitySearchResult.visibility = View.VISIBLE
            if (resultFragment != null) {
                EventBus.getDefault().post(SearchEvent(keyWord))
            } else {
                resultFragment = ARouter.getInstance()
                    .build(Router.FragmentScope.searchResultFragment)
                    .withInt(CommonConstant.BundleKey.STYLE, position)
                    .withString(CommonConstant.BundleKey.TITLE, keyWord)
                    .withString(CommonConstant.BundleKey.SOURCE_FROM, sourceFrom)
                    .navigation() as Fragment
                with(supportFragmentManager.beginTransaction()) {
                    resultFragment?.let {
                        add(R.id.lib_search_activity_search_result, it)
                        show(it)
                        commit()
                    }
                }
            }

            trackLambda("SearchPageSearchButtonClick") {
                buildJsonObject {
                    put("SourcePage", sourceFrom)
                    put("SearchWord", keyWord)
                    if (isHint) {
                        put("IsDefaultFillWord", "是")
                    } else {
                        put("IsDefaultFillWord", "否")
                    }
                    put("SearchSession", SearchSession.getSessionId(SearchSession.SearchClassType.NORM))
                }
            }
        } else {
            binding.libSearchActivitySearchResult.visibility = View.GONE
            EventBus.getDefault().post(SearchEvent(keyWord))
        }
    }

    /**
     * 请求联想词
     */
    private fun requestAssociated(keyWord: String) {
        if (keyWord.isNotEmpty()) {
            val searchType = when (selectTab) {
                //文章
                1 -> "3"
                //商品
                2 -> "2"
                //用户
                3 -> "4"
                //综合
                else -> "1"
            }
            val request2 = AutomatedWordXRequest(
                searchKey = keyWord,
                searchType = searchType,
                searchPageDetailChannel = "1"
            )
            searchNewViewModel.getSelectAssociationalWord(request2)
                .observe(this@SearchNewActivity) {
                    val response = it.response
                    if (null != response) {
                        val associatedWordList = response.data?.result
                        if (associatedWordList?.isNotEmpty() == true) {
                            associatedWordAdapter.setKeyWord(keyWord)
                            associatedWordAdapter.insertData(associatedWordList)
                        } else {
                            associatedWordAdapter.clearData()
                        }
                    }
                    if (!isLockAssociated) {
                        binding.libSearchActivitySearchAssociatedArea.visibility = View.VISIBLE
                    } else {
                        binding.libSearchActivitySearchAssociatedArea.visibility = View.GONE
                    }
                }
        }
    }

    private var isLock = false

    @Synchronized
    private fun saveHistory(keyword: String) {
        synchronized(this) {
            if (!isLock) {
                isLock = true
                launch(Dispatchers.IO) {
                    searchHistoryDao.searchKeyWord(SearchHistoryEntity(keyword = keyword))
                    withContext(Dispatchers.Main) {
                        isLock = false
                    }
                }
            }
        }
    }

    private fun getPageData() {
        //请求搜索基础数据
        searchNewViewModel.getSearchPageBaseInfo(SearchPageRequest(searchPageDetailChannel = "1")).observe(this@SearchNewActivity) {
            it.response?.data?.let { data ->
                // 搜索发现
                data.discovery?.let { _ ->
                    binding.libSearchActivitySearchHotNewArea.visibility = View.VISIBLE
                    binding.libSearchActivitySearchHotNewArea.setContent {
                        data.discovery?.let {
                            SearchHotNormView(it) { title ->
                                isLockAssociated = true
                                searchKeyWord(title)
                                binding.libSearchActivitySearchTitle.setContentStr(title, false)
                            }
                        }
                    }
                } ?: let {
                    binding.libSearchActivitySearchHotNewArea.visibility = View.GONE
                }

                // 历史记录
                if (LoginJumpUtils.isLoginJump(context = this@SearchNewActivity, isJump = false)) {
                    // 已登录
                    if (data.searchHistory?.isNotEmpty() == true) {
                        binding.libSearchActivitySearchHistoryArea.visibility = View.VISIBLE
                        mTagAdapter.arrayList.clear()
                        data.searchHistory?.forEach { searchHistoryEntity ->
                            mTagAdapter.arrayList.add(searchHistoryEntity)
                        }
                        mTagAdapter.notifyDataChanged()
                    } else {
                        binding.libSearchActivitySearchHistoryArea.visibility = View.GONE
                    }
                } else {
                    // 未登录,获取本地搜索历史
                    getLocalHistory()
                }
            }
        }
    }



    override fun onBackPressed() {
        if (binding.libSearchActivitySearchTitle.getContentStr().isNotEmpty()) {
            binding.libSearchActivitySearchTitle.setContentStr("", true)
        } else {
            super.onBackPressed()
        }
    }

    // 获取搜索历史
    private fun getLocalHistory() {
        val observable = searchViewModel.getSearchHistory(searchHistoryDao)
        observable.observe(this) {
            if (it.isNotEmpty()) {
                binding.libSearchActivitySearchHistoryArea.visibility = View.VISIBLE

                mTagAdapter.arrayList.clear()
                it.forEach { searchHistoryEntity ->
                    mTagAdapter.arrayList.add(searchHistoryEntity.keyword)
                }
                mTagAdapter.notifyDataChanged()
            } else {
                binding.libSearchActivitySearchHistoryArea.visibility = View.GONE
            }

            observable.removeObservers(this)
        }
    }

    /**
     * 默认图标收缩向下
     */
    private var isDown = true

    private fun initTagList() {
        with(binding.libSearchActivitySearchHistoryRecyclerView) {
            setAdapter(mTagAdapter)
            setOnTagClickListener(object : NewTagFlowLayout.OnTagClickListener {
                override fun onTagClick(view: View?, position: Int, parent: NewTagFlowLayout): Boolean {
                    if (position == mTagAdapter.arrayList.size) {
                        isDown = !isDown
                        //设置值
                        setDown(isDown)
                    } else {
                        val keyWord = mTagAdapter.arrayList[position]
                        if (!TextUtils.isEmpty(keyWord)) {
                            var isDefaultFillWord = "否"
                            val hint = binding.libSearchActivitySearchTitle.getContentHint()
                            if (hint == keyWord) {
                                isDefaultFillWord = "是"
                            }
                            trackLambda("SearchPageSearchHistoryAreaSearchWordButtonClick") {
                                buildJsonObject {
                                    put("SourcePage", sourceFrom)
                                    put("SearchWord", keyWord)
                                    put("IsDefaultFillWord", isDefaultFillWord)
                                    put("SearchSession", SearchSession.getSessionId(SearchSession.SearchClassType.NORM))
                                }
                            }
                            binding.libSearchActivitySearchTitle.setContentStr(keyWord.trim(), false)
                            searchKeyWord(keyWord)
                        }
                    }
                    mTagAdapter.notifyDataChanged()
                    return true
                }
            })
        }
    }

    override fun onDestroy() {
        searchResultViewModel.setSearchKeyWord("")
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

}