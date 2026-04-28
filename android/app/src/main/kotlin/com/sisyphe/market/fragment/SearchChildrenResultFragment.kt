package com.sisyphe.market.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.request.SortDirection
import com.gaea.ext.request.SortEntity
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.SearchViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.pojo.request.SearchResultRequest
import com.sisyphe.market.fragment.adapter.SearchBookAdapter
import com.sisyphe.mobile.databinding.LibMarketFragmentSearchChildrenResultBinding
import com.sisyphe.search.SearchSession
import com.sisyphe.search.adapter.BookListAdapter
import com.sisyphe.search.event.SearchEvent
import com.sisyphe.search.viewModel.SearchResultViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@Route(path = Router.FragmentScope.searchChildrenResultFragment, name = "搜索结果页-少儿馆")
@AndroidEntryPoint
class SearchChildrenResultFragment : Fragment() {

    @Autowired(name = CommonConstant.BundleKey.TITLE)
    lateinit var keyWord: String

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    lateinit var sourceFrom: String

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM_ROUTER)
    @JvmField
    var sourceFromRouter: String? = ""

    lateinit var mViewBinding: LibMarketFragmentSearchChildrenResultBinding

    @Inject
    lateinit var searchResultViewModel: SearchResultViewModel

    private val searchViewModel: SearchViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    /**
     * 少儿馆、文创馆列表
     */
    @Inject
    lateinit var bookListAdapterForChildren: SearchBookAdapter

    /**
     * 普通搜索列表
     */
    @Inject
    lateinit var bookListAdapterForNormal: BookListAdapter

    private var pageNum = 1

    /**
     * 排序类型 0默认 1价格正序 2价格倒序 3销量
     */
    private var sortType = 0

    private var hasGetPageData = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
        mViewBinding = LibMarketFragmentSearchChildrenResultBinding.inflate(inflater, container, false)
        initRecyclerView()
        initRefreshView()
        initFilterView()
        mViewBinding.libSearchFragmentBookEmptyView.setFailedType(FailedView.FAILED_NORMAL)
        return mViewBinding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        searchKeyWord(keyWord, "")
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is SearchEvent -> {
                keyWord = event.keyWord
                searchKeyWord(keyWord, "")
            }
        }
    }

    private fun searchKeyWord(inputKeyword: String, correctKeyword: String) {
        searchResultViewModel.setSearchKeyWord(inputKeyword)

        sortType = 0
        setSortView()
    }

    /**
     * -----------------------------------APP搜索商品页拷过来的start--------------------------------------------------------
     */

    private fun initRecyclerView() {
        if (Router.ActivityScope.animeDetailActivity == sourceFromRouter) {
            mViewBinding.libSearchFragmentBookRecyclerView.apply {
                layoutManager = LinearLayoutManager(context)
                bookListAdapterForNormal.setSearchStr(keyWord)
                bookListAdapterForNormal.setSourceFrom(sourceFrom)
                bookListAdapterForNormal.fragmentManager = childFragmentManager
                bookListAdapterForNormal.productViewModel = productViewModel
                bookListAdapterForNormal.shoppingCartViewModel = shoppingCartViewModel
                bookListAdapterForNormal.sourceName = "搜索结果页"
                adapter = bookListAdapterForNormal
            }
        } else if (Router.ActivityScope.CHILDREN_BOOK_ACTIVITY == sourceFromRouter) {
            mViewBinding.libSearchFragmentBookRecyclerView.apply {
                layoutManager = LinearLayoutManager(context)
                bookListAdapterForChildren.setSearchStr(keyWord)
                bookListAdapterForChildren.setSourceFrom(sourceFrom)
                bookListAdapterForChildren.fragmentManager = childFragmentManager
                bookListAdapterForChildren.productViewModel = productViewModel
                bookListAdapterForChildren.shoppingCartViewModel = shoppingCartViewModel
                bookListAdapterForChildren.sourceName = "童书馆"
                adapter = bookListAdapterForChildren
            }
        } else {
            mViewBinding.libSearchFragmentBookRecyclerView.apply {
                layoutManager = LinearLayoutManager(context)
                bookListAdapterForChildren.setSearchStr(keyWord)
                bookListAdapterForChildren.setSourceFrom(sourceFrom)
                bookListAdapterForChildren.fragmentManager = childFragmentManager
                bookListAdapterForChildren.productViewModel = productViewModel
                bookListAdapterForChildren.shoppingCartViewModel = shoppingCartViewModel
                bookListAdapterForChildren.sourceName = "搜索结果页"
                adapter = bookListAdapterForChildren
            }
        }
    }

    private fun initRefreshView() {
        mViewBinding.libSearchFragmentBookRefreshView.apply {
            setOnRefreshListener {
                getData(true)
            }
            setOnLoadMoreListener {
                getData()
            }
            mViewBinding.libSearchFragmentBookRefreshView.setEnableLoadMore(false)
        }
    }

    private fun initFilterView() {
        mViewBinding.libSearchFragmentBookFilterDefault.setRepeatClickListener {
            sortType = 0
            setSortView()
        }
        mViewBinding.libSearchFragmentBookFilterPrice.setRepeatClickListener {
            when (sortType) {
                1 -> {
                    sortType = 2
                    setSortView()
                }

                else -> {
                    sortType = 1
                    setSortView()
                }
            }
        }
        mViewBinding.libSearchFragmentBookFilterSales.setRepeatClickListener {
            sortType = 3
            setSortView()
        }
    }

    /**
     * 设置排序按钮样式
     */
    private fun setSortView() {
        getData(true)
        val orderIndicatorNormal = ResourcesCompat.getDrawable(resources, R.drawable.lib_search_ic_order_indicator_normal, null)?.apply {
            setBounds(0, 0, minimumWidth, minimumHeight)
        }

        val orderIndicatorAsc = ResourcesCompat.getDrawable(resources, R.drawable.lib_search_ic_order_indicator_asc, null)?.apply {
            setBounds(0, 0, minimumWidth, minimumHeight)
        }

        val orderIndicatorDesc = ResourcesCompat.getDrawable(resources, R.drawable.lib_search_ic_order_indicator_desc, null)?.apply {
            setBounds(0, 0, minimumWidth, minimumHeight)
        }

        when (sortType) {
            0 -> {
                mViewBinding.libSearchFragmentBookFilterDefault.setTextColor(Color.parseColor("#C89839"))
                mViewBinding.libSearchFragmentBookFilterPrice.also { orderView ->
                    orderView.setTextColor(Color.parseColor("#BCBCBC"))
                    orderView.setCompoundDrawables(null, null, orderIndicatorNormal, null)
                }
                mViewBinding.libSearchFragmentBookFilterSales.setTextColor(Color.parseColor("#BCBCBC"))
            }

            1 -> {
                mViewBinding.libSearchFragmentBookFilterDefault.setTextColor(Color.parseColor("#BCBCBC"))
                mViewBinding.libSearchFragmentBookFilterPrice.also { orderView ->
                    orderView.setTextColor(Color.parseColor("#C89839"))
                    orderView.setCompoundDrawables(null, null, orderIndicatorAsc, null)
                }
                mViewBinding.libSearchFragmentBookFilterSales.setTextColor(Color.parseColor("#BCBCBC"))
            }

            2 -> {
                mViewBinding.libSearchFragmentBookFilterDefault.setTextColor(Color.parseColor("#BCBCBC"))
                mViewBinding.libSearchFragmentBookFilterPrice.also { orderView ->
                    orderView.setTextColor(Color.parseColor("#C89839"))
                    orderView.setCompoundDrawables(null, null, orderIndicatorDesc, null)
                }
                mViewBinding.libSearchFragmentBookFilterSales.setTextColor(Color.parseColor("#BCBCBC"))
            }

            3 -> {
                mViewBinding.libSearchFragmentBookFilterDefault.setTextColor(Color.parseColor("#BCBCBC"))
                mViewBinding.libSearchFragmentBookFilterPrice.also { orderView ->
                    orderView.setTextColor(Color.parseColor("#BCBCBC"))
                    orderView.setCompoundDrawables(null, null, orderIndicatorNormal, null)
                }
                mViewBinding.libSearchFragmentBookFilterSales.setTextColor(Color.parseColor("#C89839"))
            }
        }
    }

    private fun getData(isFirstPage: Boolean = false) {
        if (keyWord.isEmpty()) {
            return
        }
        if (isFirstPage) {
            pageNum = 1
        } else {
            pageNum++
        }
        val sortList = arrayListOf<String>()
        when (sortType) {
            0 -> {
            }

            1, 2 -> {
                sortList.add(SortEntity.PRICE.desc)
            }

            3 -> {
                sortList.add(SortEntity.SOLD_VOLUME.desc)
            }
        }
        val orderDirection = if (sortType == 0) {
            null
        } else {
            if (sortType == 2 || sortType == 3) {
                SortDirection.DESC.desc
            } else {
                SortDirection.ASC.desc
            }
        }

        val request1 = SearchResultRequest(
            searchKey = keyWord,
            searchPageDetailChannel = if (Router.FragmentScope.marketCulturalFragment == sourceFromRouter) {
                "5"
            } else if (Router.ActivityScope.animeDetailActivity == sourceFromRouter) {
                "7"
            } else {
                "2"
            },
            correctKey = "",
            searchType = if (Router.FragmentScope.marketCulturalFragment == sourceFromRouter) {
                "5"
            } else {
                "6"
            },
            pageNum = pageNum,
            pageSize = 10,
            orderDirection = orderDirection,
            orderField = sortList
        )
        searchViewModel.getSearchByKey(request1).observe(this.viewLifecycleOwner) {
            mViewBinding.libSearchFragmentBookRefreshView.apply {
                finishLoadMore()
                finishRefresh()
            }

            if (Router.ActivityScope.animeDetailActivity == sourceFromRouter) {
                bookListAdapterForNormal.setAbTestValue(it.response?.data?.trace)
            } else {
                bookListAdapterForChildren.setAbTestValue(it.response?.data?.trace)
            }

            mViewBinding.libSearchFragmentBookEmptyView.setFailedDataTips("暂无内容，先看看别的吧")
            SearchSession.statisticsChildrenCulturalResult(
                it.response?.data?.user?.userPage?.records?.size.toString(),
                it.response?.data?.good?.goodsPage?.records?.size.toString(),
                it.response?.data?.article?.articlePage?.records?.size.toString(),
                keyWord,
                ""
            )
            hasGetPageData = true
            trackLambda("SearchResultPageView") {
                buildJsonObject {
                    put("SearchWord", keyWord)
                    put("SearchSession", SearchSession.getSessionId(SearchSession.SearchClassType.CHILDREN_CULTURAL))
                    put("SearchRoutine", it.response?.data?.trace)
                }
            }
            it.response?.data?.good?.let { good ->
                val dataList = good.goodsPage.records
                if (isFirstPage) {
                    if (Router.ActivityScope.animeDetailActivity == sourceFromRouter) {
                        bookListAdapterForNormal.insertData(dataList)
                    } else {
                        bookListAdapterForChildren.insertData(dataList)
                    }
                } else {
                    if (Router.ActivityScope.animeDetailActivity == sourceFromRouter) {
                        bookListAdapterForNormal.addData(dataList)
                    } else {
                        bookListAdapterForChildren.addData(dataList)
                    }
                }
                if (dataList.isNotEmpty()) {
                    mViewBinding.libSearchFragmentBookEmptyView.setFailedType(FailedView.FAILED_NORMAL)
                } else {
                    mViewBinding.libSearchFragmentBookEmptyView.setFailedType(FailedView.V2_NO_DATA)
                }
                if (good.goodsPage.hasNextPage) {
                    mViewBinding.libSearchFragmentBookRefreshView.setEnableLoadMore(true)
                } else {
                    mViewBinding.libSearchFragmentBookRefreshView.setEnableLoadMore(false)
                }
            } ?: it.response?.data?.restricted?.let { restricted ->
                if (!restricted) {
                    mViewBinding.libSearchFragmentBookEmptyView.setFailedDataTips("根据相关法律法规和政策，搜索结果不予显示")
                    mViewBinding.libSearchFragmentBookEmptyView.setFailedType(FailedView.V2_NO_DATA)
                }
            } ?: let {
                mViewBinding.libSearchFragmentBookEmptyView.setFailedType(FailedView.V2_NO_DATA)
            }
        }
    }

    /**
     * -----------------------------------APP搜索商品页拷过来的end--------------------------------------------------------
     */

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }
}