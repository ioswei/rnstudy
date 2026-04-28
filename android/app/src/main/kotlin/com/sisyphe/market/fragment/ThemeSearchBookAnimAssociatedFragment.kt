package com.sisyphe.market.fragment

import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.viewModel.TopicViewModel
import com.sisyphe.framework.BaseBindingFragment
import com.sisyphe.gaea.pojo.request.MainTagRequest
import com.sisyphe.market.activity.adapter.ThemeSearchBookAnimAssociateAdapter
import com.sisyphe.mobile.databinding.LibMarketFragmentTopicSearchAssociateBinding
import com.sisyphe.market.event.SearchTopicEvent
import com.sisyphe.market.event.SearchTopicHistoryEvent
import com.sisyphe.market.viewModel.SearchViewModel
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

/**
 * 主题-搜索主题联想词页
 */
@AndroidEntryPoint
@Route(path = Router.FragmentScope.ThemeSearchBookAnimAssociatedFragment, name = "主题-搜索主题联想词页")
class ThemeSearchBookAnimAssociatedFragment : BaseBindingFragment<LibMarketFragmentTopicSearchAssociateBinding>() {

    private val topicViewModel: TopicViewModel by viewModels()

    private var pageIndex = 1

    @Inject
    lateinit var searchViewModel: SearchViewModel

    private var keyWord: String = ""

    private val associatedWordAdapter by lazy {
        ThemeSearchBookAnimAssociateAdapter { _, topicListEntity ->
            //通知
            EventBus.getDefault().post(SearchTopicHistoryEvent(topicListEntity.tagName))
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    override fun initView() {
        EventBus.getDefault().register(this)
        with(mViewBinding.libMarketTopicSearchAssociatedRecyclerView) {
            layoutManager = LinearLayoutManager(activity)
            adapter = associatedWordAdapter
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is SearchTopicEvent -> {
                keyWord = event.keyWord
                getData()
            }
        }
    }


    /**
     * 请求搜索记录
     */
    private fun getData(isFirstPage: Boolean = false) {
        if (keyWord.isEmpty()) {
            return
        }
        if (isFirstPage) {
            pageIndex = 1
        }
        topicViewModel.getTopicSearch(MainTagRequest(pageNum = pageIndex, pageSize = 10, keyword = keyWord)).observe(this) {
            it.response?.data?.let { data ->
                associatedWordAdapter.insertData(data.records, keyWord)
            } ?: it.errorResponse?.let {
            }
        }
    }


    override fun onVisibleChange(isVisible: Boolean) {
    }

    override fun loadDataLazy() {
    }
}