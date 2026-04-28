package com.sisyphe.market.activity

import android.os.Bundle
import android.view.View
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.gaea.pojo.request.BrandDetailFilterType
import com.sisyphe.gaea.pojo.request.HotBrandDetailBaseInfoRequest
import com.sisyphe.gaea.pojo.request.HotBrandDetailProductListRequest
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.market.activity.adapter.BookDetailHorizontalIndicatorViewAdapter
import com.sisyphe.market.activity.fragment.adapter.BrandDetailProductListAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.pick
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 热门关注榜单详情页
 *
 * 上级页面 @see [com.sisyphe.market.activity.BrandHomeActivity]
 *
 * 父页面 @see [com.sisyphe.market.activity.BrandDetailActivity]
 *
 */
@Route(path = Router.ActivityScope.hotBrandDetailActivity, name = "热门关注榜单详情")
@AndroidEntryPoint
class HotBrandDetailActivity : BrandDetailActivity(), BrandDetailActivity.FilterChangeListener {

    private var pageNum = 1

    @Autowired(name = CommonConstant.BundleKey.RANK_TYPE)
    lateinit var parentRankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType

    /**
     * 记录热门关注请求分类的类型
     */
    private var rankType = BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL

    @Inject
    lateinit var brandDetailProductListAdapter: BrandDetailProductListAdapter

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initRefreshView()

        setFilterViewVisibility(View.GONE)
    }

    override fun getProductAdapter(): BrandDetailProductListAdapter {
        return brandDetailProductListAdapter
    }

    override fun getRankType(): BookDetailBrandResponse.BookDetailBrandEntity.RankType {
        return rankType
    }

    override fun getShareCode(): String {
        return ""
    }

    override fun getShareChildCode(): String {
        return ""
    }

    override fun getFilterChangeListener(): FilterChangeListener {
        return this
    }

    override fun getFilterType(): BrandDetailFilterType {
        return BrandDetailFilterType.DAY
    }

    override fun getIProductDetailDialogGlue(): IProductDetailDialogGlue {
        return skuBottomSheetGlue
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestBaseInfo()
    }

    private fun initRefreshView() {
        with(binding.libMarketActivityBrandDetailRefreshView) {
            setOnRefreshListener {
                pageNum = 1
                requestProductList(rankType = rankType)
            }
            setOnLoadMoreListener {
                requestProductList(rankType = rankType)
            }
        }
    }

    /**
     * 请求热门关注榜单头部信息
     */
    private fun requestBaseInfo() {
        marketViewModel.getHotBrandBaseInfo(HotBrandDetailBaseInfoRequest(rankType = parentRankType)).observe(this) { response ->
            response?.response?.let {
                dealHeader(name = it.data.name, desc = it.data.description, count = it.data.top)

                val rankTypes = it.data.rankTypes

                binding.libMarketActivityBrandDetailIndicator.apply {
                    visibility = if (rankTypes.isEmpty()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                }

                with(bookDetailHorizontalIndicatorViewAdapter) {
                    setOnItemClickListener { position, bookDetailHorizontalIndicatorEntity ->
                        requestHeaderInfo(rankType = bookDetailHorizontalIndicatorEntity.rankType)

                        pageNum = 1
                        requestProductList(rankType = bookDetailHorizontalIndicatorEntity.rankType)

                        binding.libMarketActivityBrandDetailRecyclerView.smoothScrollToPosition(0)

                        scrollToTargetIndicator(position)
                    }

                    setOnRenderListener { position, bookDetailHorizontalIndicatorEntity ->
                        requestProductList(rankType = bookDetailHorizontalIndicatorEntity.rankType)

                        scrollToTargetIndicator(position)
                    }

                    insert(rankTypes.pick { categoryBean ->
                        BookDetailHorizontalIndicatorViewAdapter.BookDetailHorizontalIndicatorEntity(
                            name = categoryBean.label,
                            rankType = categoryBean.value,
                            isSelect = categoryBean.value == parentRankType
                        )
                    })
                }
            }
        }
    }

    /**
     * 请求头部标题信息
     */
    private fun requestHeaderInfo(rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType) {
        marketViewModel.getHotBrandBaseInfo(HotBrandDetailBaseInfoRequest(rankType = rankType)).observe(this) { response ->
            response?.response?.let {
                dealHeader(name = it.data.name, desc = it.data.description, count = it.data.top)
            }
        }
    }

    /**
     * 请求热门关注榜单列表
     */
    private fun requestProductList(rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType) {
        this.rankType = rankType

        marketViewModel.getHotBrandProductList(HotBrandDetailProductListRequest(pageNum = pageNum, rankType = rankType)).observe(this) { response ->
            binding.libMarketActivityBrandDetailRefreshView.finishRefresh()
            binding.libMarketActivityBrandDetailRefreshView.finishLoadMore()
            response?.response?.let {
                val records = it.data.records
                if (1 == pageNum) {
                    brandDetailProductListAdapter.insert(records)

                    if (records.isNotEmpty()) {
                        val url = records[0].appImgUrl
                        renderOverlayImage(url)
                    } else {
                        renderOverlayImage()
                    }
                } else {
                    brandDetailProductListAdapter.append(records)
                }

                if (it.data.hasNextPage) {
                    pageNum++
                    binding.libMarketActivityBrandDetailRefreshView.setEnableLoadMore(true)
                } else {
                    pageNum = 1
                    binding.libMarketActivityBrandDetailRefreshView.setEnableLoadMore(false)
                }
            }
        }
    }

    override fun onFilterChange(filterType: BrandDetailFilterType) {
        /* Empty implementation */
    }

}