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
 * 分类榜单详情页
 *
 * 上级页面 @see [com.sisyphe.market.activity.BrandHomeActivity]
 *
 * 父页面 @see [com.sisyphe.market.activity.BrandDetailActivity]
 *
 */
@Route(path = Router.ActivityScope.categoryBrandDetailActivity, name = "分类榜单详情")
@AndroidEntryPoint
class CategoryBrandDetailActivity : BrandDetailActivity(), BrandDetailActivity.FilterChangeListener {

    private var pageNum = 1

    @Inject
    lateinit var brandDetailProductListAdapter: BrandDetailProductListAdapter

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CODE)
    lateinit var parentCategoryCode: String

    /**
     * 记录分类榜单请求分类的类型
     */
    @Autowired(name = CommonConstant.BundleKey.CHILD_CATEGORY_CODE)
    @JvmField
    var childCategoryCode: String = ""

    /**
     * 是否来自商品详情
     */
    @Autowired(name = CommonConstant.BundleKey.CATEGORY_RANK_FROM_STORE_DETAIL)
    @JvmField
    var isFromStoreDetail: Boolean = false


    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    private var filterType = BrandDetailFilterType.DAY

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
        return BookDetailBrandResponse.BookDetailBrandEntity.RankType.CATEGORY
    }

    override fun getShareCode(): String {
        return parentCategoryCode
    }

    override fun getShareChildCode(): String {
        return childCategoryCode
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
                requestProductList(childCategoryCode = childCategoryCode)
            }
            setOnLoadMoreListener {
                requestProductList(childCategoryCode = childCategoryCode)
            }
        }
    }

    /**
     * 请求分类榜单头部信息
     */
    private fun requestBaseInfo() {
        marketViewModel.getCategoryBrandBaseInfo(BrandDetailBaseInfoRequest(categoryCode = parentCategoryCode)).observe(this) { response ->
            response?.response?.let {
                dealHeader(name = it.data.name, desc = it.data.description, count = it.data.top)
                val categoryList = it.data.categories
                if (categoryList.isNotEmpty()) {
                    categoryList.add(
                        0,
                        BrandDetailBaseInfoResponse.CategoryBrandBaseInfoResponse.CategoryBean(
                            categoryCode = "",
                            categoryName = "总榜",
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
                        pageNum = 1
                        requestProductList(childCategoryCode = bookDetailHorizontalIndicatorEntity.code)
                        binding.libMarketActivityBrandDetailRecyclerView.smoothScrollToPosition(0)
                        scrollToTargetIndicator(position)
                    }

                    setOnRenderListener { position, bookDetailHorizontalIndicatorEntity ->
                        requestProductList(childCategoryCode = bookDetailHorizontalIndicatorEntity.code)
                        scrollToTargetIndicator(position)
                    }

                    val newCategoryList = categoryList.pick { categoryBean ->
                        BookDetailHorizontalIndicatorViewAdapter.BookDetailHorizontalIndicatorEntity(
                            name = categoryBean.categoryName,
                            code = categoryBean.categoryCode,
                            isSelect = categoryBean.categoryCode == childCategoryCode
                        )
                    }
                    if (newCategoryList.isNotEmpty() && !newCategoryList.any { categoryEntity -> categoryEntity.isSelect }) {
                        newCategoryList[0].isSelect = true
                    }
                    insert(newCategoryList)
                }

                if (categoryList.isEmpty()) {
                    pageNum = 1
                    requestProductList(childCategoryCode = childCategoryCode)
                }
            }
        }
    }

    /**
     * 请求分类榜单列表
     */
    private fun requestProductList(childCategoryCode: String?) {
        this.childCategoryCode = childCategoryCode ?: ""
        marketViewModel.getCategoryBrandProductList(
            BrandDetailProductListRequest(
                pageNum = pageNum,
                categoryCode = parentCategoryCode,
                childCategoryCode = childCategoryCode ?: "",
                rankTimeType = filterType
            )
        ).observe(this) { response ->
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
        requestProductList(childCategoryCode = childCategoryCode)
    }

}