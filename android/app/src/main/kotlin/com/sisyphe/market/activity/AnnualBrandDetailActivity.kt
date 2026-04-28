package com.sisyphe.market.activity

import android.os.Bundle
import android.view.View
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.gaea.pojo.request.AnnualBrandDetailBaseInfoRequest
import com.sisyphe.gaea.pojo.request.AnnualBrandDetailProductListRequest
import com.sisyphe.gaea.pojo.request.BrandDetailFilterType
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
 * 年度榜单详情页
 *
 * 上级页面 @see [com.sisyphe.market.activity.BrandHomeActivity]
 *
 * 父页面 @see [com.sisyphe.market.activity.BrandDetailActivity]
 *
 */
@Route(path = Router.ActivityScope.annualBrandDetailActivity, name = "年度榜单详情")
@AndroidEntryPoint
class AnnualBrandDetailActivity : BrandDetailActivity(), BrandDetailActivity.FilterChangeListener {

    private var pageNum = 1

    @Inject
    lateinit var brandDetailProductListAdapter: BrandDetailProductListAdapter

    @Autowired(name = CommonConstant.BundleKey.RANK_YEAR_ID)
    @JvmField
    var parentYankYearId: Int = 0

    @Autowired(name = CommonConstant.BundleKey.CHILD_RANK_YEAR_ID)
    @JvmField
    var rankYearSubId = 0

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
        return BookDetailBrandResponse.BookDetailBrandEntity.RankType.YEAR
    }

    override fun getShareCode(): String {
        return parentYankYearId.toString()
    }

    override fun getShareChildCode(): String {
        return rankYearSubId.toString()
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
                requestProductList(rankYearSubId = rankYearSubId)
            }
            setOnLoadMoreListener {
                requestProductList(rankYearSubId = rankYearSubId)
            }
        }
    }

    /**
     * 请求年度榜单头部信息
     */
    private fun requestBaseInfo() {
        marketViewModel.getAnnualBrandBaseInfo(AnnualBrandDetailBaseInfoRequest(rankYearId = parentYankYearId)).observe(this) { response ->
            response?.response?.let {
                dealHeader(yearRank = it.data.yearRank, name = it.data.name, desc = it.data.description, count = it.data.top)

                val rankYearIdList = it.data.yearSubs
                binding.libMarketActivityBrandDetailIndicator.apply {
                    visibility = if (rankYearIdList.isEmpty()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                }

                with(bookDetailHorizontalIndicatorViewAdapter) {
                    setOnItemClickListener { position, bookDetailHorizontalIndicatorEntity ->
                        requestHeaderInfo()

                        pageNum = 1
                        requestProductList(bookDetailHorizontalIndicatorEntity.id)

                        binding.libMarketActivityBrandDetailRecyclerView.smoothScrollToPosition(0)

                        scrollToTargetIndicator(position)
                    }

                    setOnRenderListener { position, bookDetailHorizontalIndicatorEntity ->
                        requestProductList(rankYearSubId = bookDetailHorizontalIndicatorEntity.id)

                        scrollToTargetIndicator(position)
                    }

                    val newRankYearIdList = rankYearIdList.pick { categoryBean ->
                        BookDetailHorizontalIndicatorViewAdapter.BookDetailHorizontalIndicatorEntity(
                            name = categoryBean.rankYearSubName,
                            id = categoryBean.rankYearSubId,
                            isSelect = categoryBean.rankYearSubId == rankYearSubId
                        )
                    }
                    if (newRankYearIdList.isNotEmpty() && !newRankYearIdList.any { rankEntity -> rankEntity.isSelect }) {
                        newRankYearIdList[0].isSelect = true
                    }
                    insert(newRankYearIdList)
                }
            }
        }
        binding.libMarketActivityBrandDetailIndicator.visibility = View.GONE
    }

    private fun requestHeaderInfo() {
        marketViewModel.getAnnualBrandBaseInfo(AnnualBrandDetailBaseInfoRequest(rankYearId = parentYankYearId)).observe(this) { response ->
            response?.response?.let {
                dealHeader(yearRank = it.data.yearRank, name = it.data.name, desc = it.data.description, count = it.data.top)
            }
        }
    }

    /**
     * 请求年度榜单列表
     */
    private fun requestProductList(rankYearSubId: Int) {
        this.rankYearSubId = rankYearSubId
        marketViewModel.getAnnualBookBrandProductList(AnnualBrandDetailProductListRequest(pageNum = pageNum, rankYearSubId = rankYearSubId)).observe(this) { response ->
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