package com.sisyphe.market.activity

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.room.Room
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.LoginJumpUtils

import com.sisyphe.framework.event.SearchResultEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.NewTagFlowLayout
import com.sisyphe.framework.view.SearchTitleXView
import com.sisyphe.framework.view.adapter.NewTagAdapter
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.pojo.request.AutomatedWordXRequest
import com.sisyphe.gaea.pojo.request.SearchPageRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityChildrenSearchBinding
import com.sisyphe.search.SearchHotNormView
import com.sisyphe.search.SearchSession
import com.sisyphe.search.adapter.AssociatedWordAdapter
import com.sisyphe.search.event.SearchEvent
import com.sisyphe.search.event.SearchTabEvent
import com.sisyphe.search.storage.SearchHistoryAnimeDao
import com.sisyphe.search.storage.SearchHistoryAnimeEntity
import com.sisyphe.search.storage.SearchHistoryChildrenDao
import com.sisyphe.search.storage.SearchHistoryChildrenEntity
import com.sisyphe.search.storage.SearchHistoryCommonDB
import com.sisyphe.search.storage.SearchHistoryCulturalDao
import com.sisyphe.search.storage.SearchHistoryCulturalEntity
import com.sisyphe.search.viewModel.SearchResultViewModel
import com.sisyphe.search.viewModel.SearchViewModel
import com.sisyphe.framework.trackLambda
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

/**
 * 少儿馆搜索页面
 */
@Route(path = Router.ActivityScope.searchChildrenActivity, name = "少儿馆搜索页面")
@AndroidEntryPoint
class SearchChildrenActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.SEARCH_SHADING)
    @JvmField
    var shadingKey = ""

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    @JvmField
    var sourceFrom = ""

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM_ROUTER)
    @JvmField
    var sourceFromRouter = ""

    lateinit var binding: LibMarketActivityChildrenSearchBinding

    private var resultFragment: Fragment? = null

    // 搜索历史是否有变化,有变化且返回搜索主页时,刷新主页数据
    private var changeKey = false

    private var lastPosition = -1

    // 联想词
    private val associatedWordAdapter by lazy {
        AssociatedWordAdapter(
            isChildren = true,
            block = { _, isLeft, position, associatedWordEntity ->
                val keyWord = associatedWordEntity.associationalWord
                if (isLeft) {
                    SearchSession.createSessionId(SearchSession.SearchClassType.CHILDREN_CULTURAL)
                    isLockAssociated = true
                    searchKeyWord(keyWord)
                    binding.libSearchActivitySearchTitle.setContentStr(keyWord.trim(), false)
                } else {
                    binding.libSearchActivitySearchTitle.setContentStr(keyWord.trim())
                }

                trackLambda("SearchPageSuggestWordClick") {
                    buildJsonObject {
                        put("SourcePage", sourceFrom)
                        put("SearchWord", binding.libSearchActivitySearchTitle.getContentStr())
                        put("SearchSuggestWord", keyWord)
                        put("DisplaySortNo", position + 1)
                        put(
                            "SearchSession",
                            SearchSession.getSessionId(SearchSession.SearchClassType.CHILDREN_CULTURAL)
                        )
                    }
                }
            },
            blockView = { _, position, associatedWordEntity ->
                if (position != lastPosition) {
                    lastPosition = position
                    val keyWord = associatedWordEntity.associationalWord
                    trackLambda("SearchPageSuggestWordView") {
                        buildJsonObject {
                            put("SourcePage", sourceFrom)
                            put("SearchWord", binding.libSearchActivitySearchTitle.getContentStr())
                            put("SearchSuggestWord", keyWord)
                            put("DisplaySortNo", position + 1)
                        }
                    }
                }
            }
        )
    }

    // 搜索历史
    private val tagAdapter by lazy {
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

    private var searchHistoryChildrenDao: SearchHistoryChildrenDao? = null

    private var searchHistoryAnimeDao: SearchHistoryAnimeDao? = null

    private var searchHistoryCulturalDao: SearchHistoryCulturalDao? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarColor(com.sisyphe.framework.R.color.lib_framework_ic_color_search_base_color)
        statusBarLightMode()
        binding = LibMarketActivityChildrenSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        binding.libSearchActivitySearchTitle.setHotStr(shadingKey, true)
        binding.libSearchActivitySearchTitle.showHideScan(false)
        if (Router.FragmentScope.marketCulturalFragment == sourceFromRouter) {
            searchHistoryCulturalDao = Room.databaseBuilder(
                applicationContext,
                SearchHistoryCommonDB::class.java,
                SearchHistoryCommonDB.databaseName
            ).fallbackToDestructiveMigration()
                .build()
                .searchHistoryCulturalDao()
        } else if (Router.ActivityScope.animeDetailActivity == sourceFromRouter) {
            searchHistoryAnimeDao = Room.databaseBuilder(
                applicationContext,
                SearchHistoryCommonDB::class.java,
                SearchHistoryCommonDB.databaseName
            ).fallbackToDestructiveMigration()
                .build()
                .searchHistoryAnimeDao()
        } else {
            searchHistoryChildrenDao = Room.databaseBuilder(
                applicationContext,
                SearchHistoryCommonDB::class.java,
                SearchHistoryCommonDB.databaseName
            ).fallbackToDestructiveMigration()
                .build()
                .searchHistoryChildrenDao()
        }
        initInputView()
        initHistoryArea()
        initTagList()

        trackLambda("SearchPageView") {
            buildJsonObject {
                put("SourcePage", sourceFrom)
            }
        }
        SearchSession.createSessionId(SearchSession.SearchClassType.CHILDREN_CULTURAL)
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        getPageData()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is SearchTabEvent -> {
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
                            context = this@SearchChildrenActivity,
                            isJump = false
                        )
                    ) {
                        // 已登录,删除云端数据
                        searchNewViewModel.deleteSearch(
                            SearchPageRequest(
                                searchPageDetailChannel = if (Router.FragmentScope.marketCulturalFragment == sourceFromRouter) {
                                    "5"
                                } else if (Router.ActivityScope.animeDetailActivity == sourceFromRouter) {
                                    "7"
                                } else {
                                    "2"
                                }
                            )
                        ).observe(this@SearchChildrenActivity) {
                            binding.libSearchActivitySearchHistoryArea.visibility = View.GONE
                        }
                    } else {
                        // 未登录,删除本地数据
                        searchHistoryCulturalDao?.let { dao ->
                            searchViewModel.clearSearchHistoryCommon(dao).observe(this) {
                                binding.libSearchActivitySearchHistoryArea.visibility = View.GONE
                            }
                        } ?: searchHistoryChildrenDao?.let { dao ->
                            searchViewModel.clearSearchHistoryCommon(dao).observe(this) {
                                binding.libSearchActivitySearchHistoryArea.visibility = View.GONE
                            }
                        } ?: searchHistoryAnimeDao?.let { dao ->
                            searchViewModel.clearSearchHistoryCommon(dao).observe(this) {
                                binding.libSearchActivitySearchHistoryArea.visibility = View.GONE
                            }
                        }
                    }
                }
            }
        }
        searchResultViewModel.getSearchKeyWord().observe(this) { keyword ->
            if (keyword.isNotEmpty()) {
                if (!LoginJumpUtils.isLoginJump(
                        context = this@SearchChildrenActivity,
                        isJump = false
                    )
                )
                    saveHistory(keyword)
                changeKey = true
            }
        }
    }

    private fun initAssociatedRecyclerView() {
        with(binding.libSearchActivitySearchAssociatedRecyclerView) {
            layoutManager = LinearLayoutManager(this@SearchChildrenActivity)
            adapter = associatedWordAdapter
            setItemViewCacheSize(-1)
        }
    }

    private fun initInputView() {
        initAssociatedRecyclerView()

        binding.libSearchActivitySearchTitle.apply {
            setClickBlock { type, content, isShader ->
                when (type) {
                    SearchTitleXView.CLICK_BACK -> {
                        onBackPressed()
                    }

                    SearchTitleXView.CLICK_SEARCH -> {
                        SearchSession.createSessionId(SearchSession.SearchClassType.CHILDREN_CULTURAL)
                        searchKeyWord(content, "是（默认）" == isShader)
                    }

                    SearchTitleXView.INPUT_CONTENT -> {
                        if (content.isNotEmpty()) {
                            isLockAssociated = false
                            requestAssociated(content)
                        } else {
                            // 输入栏为空回退到主页
                            isLockAssociated = true
                            binding.libSearchActivitySearchAssociatedArea.visibility = View.GONE
                            binding.libSearchActivitySearchResult.visibility = View.GONE
                            if (changeKey) getPageData()
                            changeKey = false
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
                    .build(Router.FragmentScope.searchChildrenResultFragment)
                    .withString(CommonConstant.BundleKey.TITLE, keyWord)
                    .withString(CommonConstant.BundleKey.SOURCE_FROM, sourceFrom)
                    .withString(CommonConstant.BundleKey.SOURCE_FROM_ROUTER, sourceFromRouter)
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
                    put(
                        "SearchSession",
                        SearchSession.getSessionId(SearchSession.SearchClassType.CHILDREN_CULTURAL)
                    )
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
            val request2 = AutomatedWordXRequest(
                searchKey = keyWord,
                searchType = if (Router.FragmentScope.marketCulturalFragment == sourceFromRouter) {
                    "5"
                } else {
                    "6"
                },
                searchPageDetailChannel = if (Router.FragmentScope.marketCulturalFragment == sourceFromRouter) {
                    "5"
                } else if (Router.ActivityScope.animeDetailActivity == sourceFromRouter) {
                    "7"
                } else {
                    "2"
                }
            )
            searchNewViewModel.getSelectAssociationalWord(request2)
                .observe(this@SearchChildrenActivity) {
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
                lifecycleScope.launch(Dispatchers.IO) {
                    searchHistoryCulturalDao?.apply {
                        searchKeyWord(SearchHistoryCulturalEntity(keyword = keyword))
                    } ?: searchHistoryChildrenDao?.apply {
                        searchKeyWord(SearchHistoryChildrenEntity(keyword = keyword))
                    } ?: searchHistoryAnimeDao?.apply {
                        searchKeyWord(SearchHistoryAnimeEntity(keyword = keyword))
                    }
                    withContext(Dispatchers.Main) {
                        isLock = false
                    }
                }
            }
        }
    }

    private fun getPageData() {
        //请求搜索基础数据
        searchNewViewModel.getSearchPageBaseInfo(
            SearchPageRequest(
                searchPageDetailChannel = if (Router.FragmentScope.marketCulturalFragment == sourceFromRouter) {
                    "5"
                } else if (Router.ActivityScope.animeDetailActivity == sourceFromRouter) {
                    "7"
                } else {
                    "2"
                }
            )
        )
            .observe(this@SearchChildrenActivity) {
                it.response?.data?.let { data ->
                    // 搜索发现
                    data.discovery?.let { discovery ->
                        binding.libMarketActivityChildrenSearchHotNewArea.visibility = View.VISIBLE
                        binding.libMarketActivityChildrenSearchHotNewArea.setContent {
                            data.discovery?.let {
                                SearchHotNormView(it) { title ->
                                    isLockAssociated = true
                                    searchKeyWord(title)
                                    binding.libSearchActivitySearchTitle.setContentStr(
                                        title,
                                        false
                                    )
                                }
                            }
                        }
                    } ?: let {
                        binding.libMarketActivityChildrenSearchHotNewArea.visibility = View.GONE
                    }

                    // 历史记录
                    if (LoginJumpUtils.isLoginJump(
                            context = this@SearchChildrenActivity,
                            isJump = false
                        )
                    ) {
                        // 已登录
                        if (data.searchHistory?.isNotEmpty() == true) {
                            binding.libSearchActivitySearchHistoryArea.visibility = View.VISIBLE

                            tagAdapter.arrayList.clear()
                            data.searchHistory?.forEach { searchHistoryEntity ->
                                tagAdapter.arrayList.add(searchHistoryEntity)
                            }
                            tagAdapter.notifyDataChanged()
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
        val observable = searchHistoryChildrenDao?.let {
            searchViewModel.getSearchHistoryCommon(it)
        } ?: searchHistoryCulturalDao?.let {
            searchViewModel.getSearchHistoryCommon(it)
        } ?: searchHistoryAnimeDao?.let {
            searchViewModel.getSearchHistoryCommon(it)
        }
        observable?.observe(this) {
            if (it.isNotEmpty()) {
                binding.libSearchActivitySearchHistoryArea.visibility = View.VISIBLE

                tagAdapter.arrayList.clear()
                it.forEach { searchHistoryEntity ->
                    when (searchHistoryEntity) {
                        is SearchHistoryChildrenEntity -> {
                            tagAdapter.arrayList.add(searchHistoryEntity.keyword)
                        }

                        is SearchHistoryCulturalEntity -> {
                            tagAdapter.arrayList.add(searchHistoryEntity.keyword)
                        }

                        is SearchHistoryAnimeEntity -> {
                            tagAdapter.arrayList.add(searchHistoryEntity.keyword)
                        }
                    }
                }
                tagAdapter.notifyDataChanged()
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
                        if (!android.text.TextUtils.isEmpty(keyWord)) {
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
                                    put(
                                        "SearchSession",
                                        SearchSession.getSessionId(SearchSession.SearchClassType.CHILDREN_CULTURAL)
                                    )
                                }
                            }
                            binding.libSearchActivitySearchTitle.setContentStr(
                                keyWord.trim(),
                                false
                            )
                            searchKeyWord(keyWord)
                        }
                    }
                    tagAdapter.notifyDataChanged()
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