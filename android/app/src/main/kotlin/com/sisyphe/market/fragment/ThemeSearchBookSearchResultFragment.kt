package com.sisyphe.market.fragment

import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.room.Room
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.ext.response.PageEntity
import com.gaea.viewModel.TopicViewModel
import com.sisyphe.framework.BaseBindingFragment
import com.sisyphe.gaea.pojo.request.MainTagRequest
import com.sisyphe.gaea.pojo.topic.TopicListEntity
import com.sisyphe.market.activity.adapter.ThemeSearchBookSearchResultListAdapter
import com.sisyphe.mobile.databinding.LibMarketFragmentThemeSearchBookSearchResultBinding
import com.sisyphe.market.event.SearchBookSearchSearchResultEvent
import com.sisyphe.market.storage.SearchTopicHistoryDB
import com.sisyphe.market.storage.SearchTopicHistoryEntity
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.FragmentScope.ThemeSearchBookSearchResultFragment, name = "主题-搜索主题结果页")
class ThemeSearchBookSearchResultFragment : BaseBindingFragment<LibMarketFragmentThemeSearchBookSearchResultBinding>() {

    @Inject
    lateinit var mThemeSearchBookSearchResultListAdapter: ThemeSearchBookSearchResultListAdapter

    private val mTopicViewModel: TopicViewModel by viewModels()

    private var mKeyWord: String = ""

    private var mPageIndex = 1

    private var mIsLock = false

    private val searchHistoryDao by lazy {
        context?.let {
            Room.databaseBuilder(
                it,
                SearchTopicHistoryDB::class.java,
                SearchTopicHistoryDB.databaseName
            )
                .fallbackToDestructiveMigration()
                .build()
                .dao()
        }
    }


    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    override fun initView() {
        EventBus.getDefault().register(this)
        mViewBinding.libMarketActivityTopicSearchHistoryResultRefreshView.apply {
            setOnRefreshListener { getData(true) }
            setOnLoadMoreListener { getData() }
        }

        mViewBinding.libMarketActivityTopicSearchHistoryResultRecyclerview.apply {
            layoutManager = GridLayoutManager(activity, 2)
            adapter = mThemeSearchBookSearchResultListAdapter
        }

    }

    @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
    fun onEvent(event: Any?) {
        when (event) {
            is SearchBookSearchSearchResultEvent -> {
                if (event.isRecord) {
                    mKeyWord = event.keyWord
                    //保存历史记录
                    saveHistory(mKeyWord)
                }
            }
        }
    }

    private fun getData(isFirstPage: Boolean = false) {
        if (mKeyWord.isEmpty()) {
            return
        }
        if (isFirstPage) {
            mPageIndex = 1
            mViewBinding.libMarketActivityTopicSearchHistoryResultRefreshView.setEnableLoadMore(true)
        }
        mTopicViewModel.getTopicSearch(MainTagRequest(keyword = mKeyWord, pageNum = mPageIndex, pageSize = 10)).observe(this) {
            it.response?.data?.let { data ->
                getDataSuccess(data)
            }
        }
    }

    /**
     * 获取数据成功
     */
    private fun getDataSuccess(data: PageEntity<TopicListEntity>) {

        if (data.records.isEmpty()) {
            mViewBinding.libMarketActivityTopicSearchHistoryResultRefreshView.setEnableLoadMore(false)
            loadHotDataList()
            return
        }

        mViewBinding.libMarketActivityTopicSearchHistoryResultRefreshView.apply {
            finishLoadMore()
            finishRefresh()
            if (!data.hasNextPage) {
                setEnableLoadMore(false)
            } else {
                setEnableLoadMore(true)
            }
        }

        if (mPageIndex == 1) {
            mThemeSearchBookSearchResultListAdapter.insertData(data.records, mKeyWord)
            mViewBinding.libMarketActivityTopicSearchHistoryResultRecyclerview.post {
                mViewBinding.libMarketActivityTopicSearchHistoryResultRecyclerview.scrollToPosition(0)
            }
        } else {
            mThemeSearchBookSearchResultListAdapter.addData(data.records, mKeyWord)
        }

        if (data.hasNextPage) {
            mViewBinding.libMarketActivityTopicSearchHistoryResultRefreshView.setEnableLoadMore(true)
        } else {
            mViewBinding.libMarketActivityTopicSearchHistoryResultRefreshView.setEnableLoadMore(false)
        }
        mPageIndex++
    }

    @Synchronized
    private fun saveHistory(keyword: String) {
        synchronized(this) {
            if (!mIsLock) {
                mIsLock = true
                getData(true)
                lifecycleScope.launch(Dispatchers.IO) {
                    searchHistoryDao?.insertIfNoExist(SearchTopicHistoryEntity(keyword = keyword))
                    withContext(Dispatchers.Main) {
                        mIsLock = false
                    }
                }
            }
        }
    }


    override fun onVisibleChange(isVisible: Boolean) {
    }

    override fun loadDataLazy() {
    }

    /**
     * 显示主题推荐
     * filterCode 默认为false
     * 用来过滤是否过滤登录用户订阅及浏览历史，未登录用户不过滤,默认不过滤
     */
    private fun loadHotDataList() {
        mTopicViewModel.getTopicList(MainTagRequest(type = 1, pageNum = 1, pageSize = 6, filterCode = true)).observe(this) {
            it.response?.data?.let { data ->
                if (data.records.isNotEmpty()) {
                    mThemeSearchBookSearchResultListAdapter.addNoData(data.records, mKeyWord)
                }
            }
        }
    }

}