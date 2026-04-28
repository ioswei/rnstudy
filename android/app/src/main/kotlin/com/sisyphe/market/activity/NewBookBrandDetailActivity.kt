package com.sisyphe.market.activity

import android.os.Bundle
import android.view.View
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.gaea.pojo.request.BrandDetailBaseInfoRequest
import com.sisyphe.gaea.pojo.request.BrandDetailFilterType
import com.sisyphe.gaea.pojo.request.BrandDetailProductListRequest
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.gaea.pojo.response.BrandDetailBaseInfoResponse
import com.sisyphe.market.activity.adapter.BookDetailHorizontalIndicatorViewAdapter
import com.sisyphe.market.activity.fragment.adapter.BrandDetailProductListAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.pick
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 新书榜单详情页
 *
 * 上级页面 @see [com.sisyphe.market.activity.BrandHomeActivity]
 *
 * 父页面 @see [com.sisyphe.market.activity.BrandDetailActivity]
 *
 */
@Route(path = Router.ActivityScope.newBookBrandDetailActivity, name = "新品榜单详情")
@AndroidEntryPoint
class NewBookBrandDetailActivity : BrandDetailActivity(), BrandDetailActivity.FilterChangeListener {

    private var pageNum = 1

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CODE)
    @JvmField
    var parentCategoryCode: String = "NEW"

    @Inject
    lateinit var brandDetailProductListAdapter: BrandDetailProductListAdapter

    private var filterType = BrandDetailFilterType.DAY

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    /**
     * 是否来着商品详情
     */
    @Autowired(name = CommonConstant.BundleKey.CATEGORY_RANK_FROM_STORE_DETAIL)
    @JvmField
    var isFromStoreDetail: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initRefreshView()
        setFilterViewVisibility(View.VISIBLE)
        if (isFromStoreDetail) {
            filterType = BrandDetailFilterType.WEEK
            binding.libMarketActivityBrandDetailFilter.text = "最近一周"
        }
    }

    override fun getProductAdapter(): BrandDetailProductListAdapter {
        return brandDetailProductListAdapter
    }

    override fun getRankType(): BookDetailBrandResponse.BookDetailBrandEntity.RankType {
        return BookDetailBrandResponse.BookDetailBrandEntity.RankType.NEW
    }

    override fun getShareCode(): String {
        return parentCategoryCode
    }

    override fun getShareChildCode(): String {
        return ""
    }

    override fun getFilterChangeListener(): FilterChangeListener {
        return this
    }

    override fun getFilterType(): BrandDetailFilterType {
        return filterType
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
                requestProductList(categoryCode = parentCategoryCode)
            }
            setOnLoadMoreListener {
                requestProductList(categoryCode = parentCategoryCode)
            }
        }
    }

    /**
     * 请求新书榜单头部信息
     */
    private fun requestBaseInfo() {
        marketViewModel.getNewBookBrandBaseInfo(BrandDetailBaseInfoRequest(categoryCode = parentCategoryCode)).observe(this) { response ->
            response?.response?.let {
                dealHeader(name = it.data.name, desc = it.data.description, count = it.data.top)

                val categoryList = it.data.categories

                if (categoryList.isNotEmpty()) {
                    categoryList.add(
                        0,
                        BrandDetailBaseInfoResponse.CategoryBrandBaseInfoResponse.CategoryBean(
                            categoryCode = "NEW",
                            categoryName = "全部"
                        )
                    )
                }

                binding.libMarketActivityBrandDetailIndicator.apply {
                    visibility = if (categoryList.isEmpty()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                }

                with(bookDetailHorizontalIndicatorViewAdapter) {
                    setOnItemClickListener { position, bookDetailHorizontalIndicatorEntity ->
                        this@NewBookBrandDetailActivity.parentCategoryCode = bookDetailHorizontalIndicatorEntity.code

                        requestHeaderInfo(categoryCode = parentCategoryCode)

                        pageNum = 1
                        requestProductList(categoryCode = bookDetailHorizontalIndicatorEntity.code)

                        binding.libMarketActivityBrandDetailRecyclerView.smoothScrollToPosition(0)

                        scrollToTargetIndicator(position)
                    }

                    setOnRenderListener { position, bookDetailHorizontalIndicatorEntity ->
                        requestProductList(categoryCode = bookDetailHorizontalIndicatorEntity.code)

                        scrollToTargetIndicator(position)
                    }

                    insert(categoryList.pick { categoryBean ->
                        BookDetailHorizontalIndicatorViewAdapter.BookDetailHorizontalIndicatorEntity(
                            name = categoryBean.categoryName,
                            code = categoryBean.categoryCode,
                            isSelect = categoryBean.categoryCode == parentCategoryCode
                        )
                    })
                }
            }
        }
    }

    private fun requestHeaderInfo(categoryCode: String) {
        marketViewModel.getNewBookBrandBaseInfo(BrandDetailBaseInfoRequest(categoryCode = categoryCode)).observe(this) { response ->
            response?.response?.let {
                dealHeader(name = it.data.name, desc = it.data.description, count = it.data.top)
            }
        }
    }

    /**
     * 请求热门关注榜单列表
     */
    private fun requestProductList(categoryCode: String) {
        val convertedCategoryCode = if ("NEW" == categoryCode) {
            ""
        } else {
            categoryCode
        }
        marketViewModel.getNewBookBrandProductList(BrandDetailProductListRequest(pageNum = pageNum, categoryCode = convertedCategoryCode, rankTimeType = filterType))
            .observe(this) { response ->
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
        this.filterType = filterType

        pageNum = 1
        requestProductList(categoryCode = parentCategoryCode)
    }

}