package com.sisyphe.market.fragment

import android.view.View
import androidx.fragment.app.viewModels
import androidx.room.Room
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.viewModel.TopicViewModel
import com.sisyphe.framework.BaseBindingFragment
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.NewTagFlowLayout
import com.sisyphe.framework.view.adapter.NewTagAdapter
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.framework.widget.CustomGridLayoutManager
import com.sisyphe.framework.widget.GridSpacingItemDecoration
import com.gaea.ext.response.PageEntity
import com.sisyphe.gaea.pojo.request.MainTagRequest
import com.sisyphe.gaea.pojo.topic.TopicListEntity
import com.sisyphe.market.activity.adapter.ThemeSearchBookSearchHistoryHotListAdapter
import com.sisyphe.mobile.databinding.LibMarketFragmentThemeSearchBookSearchHistoryBinding
import com.sisyphe.market.event.SearchTopicHistoryEvent
import com.sisyphe.market.event.ThemeSearchBookSearchHistoryEvent
import com.sisyphe.market.storage.SearchTopicHistoryDB
import com.sisyphe.market.viewModel.SearchViewModel
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

/**
 * 新版主题-搜索主题历史记录页
 * 1 包含搜索的历史记录
 * 2 包含6大热门主题
 */

@AndroidEntryPoint
@Route(path = Router.FragmentScope.SearchThemeBookSearchHistoryFragment, name = "新版主题-搜索主题历史记录 热门主题")
class ThemeSearchBookSearchHistoryFragment : BaseBindingFragment<LibMarketFragmentThemeSearchBookSearchHistoryBinding>() {
    @Inject
    lateinit var searchViewModel: SearchViewModel

    private val topicViewModel: TopicViewModel by viewModels()

    @Inject
    lateinit var mainAdapter: ThemeSearchBookSearchHistoryHotListAdapter

    /**
     * 默认图标收缩向下
     */
    private val tagAdapter by lazy {
        context?.let {
            NewTagAdapter(
                context = it,
                arrayListOf(),
                layout = mViewBinding.libMarketActivityTopicSearchHistoryRecyclerView
            )
        }
    }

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


    override fun initView() {
        EventBus.getDefault().register(this)
        mViewBinding.libMarketActivityTopicSearchHistoryClearButton.setRepeatClickListener {
            showHistoryClearDialog()
        }

        mViewBinding.libMarketActivityTopicSearchHistoryHotThemeRecyclerView.apply {
            val mLayoutManager = CustomGridLayoutManager(activity, 2)
            layoutManager = mLayoutManager
            addItemDecoration(GridSpacingItemDecoration(2, 5f.roundPx(), 11f.roundPx(), false))
            adapter = mainAdapter
        }
        initTagList()
        getTagData()
        loadHotDataList()
    }


    private fun showHistoryClearDialog() {
        showNormalDialog(
            contentStr = "确定删除全部历史记录?", confirmStr = "确定", cancelStr = "取消",
            mFragmentManager = childFragmentManager
        ) {
            if (it) {
                searchHistoryDao?.let { searchHistoryDaoIt ->
                    searchViewModel.clearSearchHistory(searchHistoryDaoIt).observe(this) {
                        showHistory(false)
                    }
                }
            }
        }
    }


    /**
     * 默认图标收缩向下
     */
    private var isDown = true

    private fun initTagList() {
        with(mViewBinding.libMarketActivityTopicSearchHistoryRecyclerView) {
            tagAdapter?.let {
                setAdapter(it)
                setOnTagClickListener(object : NewTagFlowLayout.OnTagClickListener {
                    override fun onTagClick(
                        view: View?,
                        position: Int,
                        parent: NewTagFlowLayout
                    ): Boolean {
                        if (position == it.arrayList.size) {
                            isDown = !isDown
                            //设置值
                            setDown(isDown)
                        } else {
                            val keyWord = it.arrayList[position]
                            if (keyWord.isNotEmpty()) {
                                EventBus.getDefault().post(SearchTopicHistoryEvent(keyWord))
                            }
                        }
                        it.notifyDataChanged()
                        return true
                    }
                })
            }
        }
    }

    /**
     * 获取搜索历史
     */
    private fun getTagData() {
        val observable = searchHistoryDao?.let { searchViewModel.getSearchHistory(it) }
        observable?.observe(this) {
            if (it.isNotEmpty()) {
                showHistory(true)
                tagAdapter?.arrayList?.clear()
                it.forEach { searchHistoryEntity ->
                    tagAdapter?.arrayList?.add(searchHistoryEntity.keyword)
                }
                tagAdapter?.notifyDataChanged()
            } else {
                showHistory(false)
            }
            observable.removeObservers(this)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            //搜索历史记录刷新
            is ThemeSearchBookSearchHistoryEvent -> {
                getTagData()
            }
        }
    }


    /**
     * 显示6个热门数据
     */
    private fun loadHotDataList() {
        topicViewModel.getTopicList(MainTagRequest(type = 3, pageNum = 1, pageSize = 6)).observe(this) {
            it.response?.data?.let { data ->
                getDataSuccess(data)
            }
        }
    }


    /**
     * 动态显示历史记录
     */
    private fun showHistory(isVisible: Boolean = true) {
        if (isVisible) {
            mViewBinding.libMarketActivityTopicSearchHistoryTitle.visibility = View.VISIBLE
            mViewBinding.libMarketActivityTopicSearchHistoryClearButton.visibility = View.VISIBLE
            mViewBinding.libMarketActivityTopicSearchHistoryRecyclerView.visibility = View.VISIBLE
        } else {
            mViewBinding.libMarketActivityTopicSearchHistoryRecyclerView.visibility = View.GONE
            mViewBinding.libMarketActivityTopicSearchHistoryTitle.visibility = View.GONE
            mViewBinding.libMarketActivityTopicSearchHistoryClearButton.visibility = View.GONE
        }
    }

    private fun getDataSuccess(data: PageEntity<TopicListEntity>) {
        mainAdapter.insertData(data.records)
    }


    override fun onVisibleChange(isVisible: Boolean) {
    }

    override fun loadDataLazy() {
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }
}