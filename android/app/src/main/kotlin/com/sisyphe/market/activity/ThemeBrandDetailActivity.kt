package com.sisyphe.market.activity

import android.os.Bundle
import android.view.View
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.gaea.pojo.request.BrandDetailFilterType
import com.sisyphe.gaea.pojo.request.ThemeBrandDetailBaseInfoRequest
import com.sisyphe.gaea.pojo.request.ThemeBrandDetailProductListRequest
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.market.activity.fragment.adapter.BrandDetailProductListAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 主题榜单详情页
 *
 * 上级页面 @see [com.sisyphe.market.activity.BrandHomeActivity]
 *
 * 父页面 @see [com.sisyphe.market.activity.BrandDetailActivity]
 *
 */
@Route(path = Router.ActivityScope.themeBrandDetailActivity, name = "主题榜单详情")
@AndroidEntryPoint
class ThemeBrandDetailActivity : BrandDetailActivity(), BrandDetailActivity.FilterChangeListener {

    private var pageNum = 1

    @Inject
    lateinit var brandDetailProductListAdapter: BrandDetailProductListAdapter

    @Autowired(name = CommonConstant.BundleKey.THEME_ID)
    @JvmField
    var themeId: Int = 0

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
        return BookDetailBrandResponse.BookDetailBrandEntity.RankType.SUBJECT
    }

    override fun getShareCode(): String {
        return themeId.toString()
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
                requestProductList()
            }
            setOnLoadMoreListener {
                requestProductList()
            }
        }
    }

    /**
     * 请求主题榜单头部信息
     */
    private fun requestBaseInfo() {
        binding.libMarketActivityBrandDetailIndicator.visibility = View.GONE
        marketViewModel.getThemeBrandBaseInfo(ThemeBrandDetailBaseInfoRequest(id = themeId)).observe(this) { response ->
            response?.response?.let {
                dealHeader(name = it.data.name, desc = it.data.description, count = it.data.top)
            }
        }

        requestProductList()
    }

    /**
     * 请求主题榜单列表
     */
    private fun requestProductList() {
        marketViewModel.getThemeBookBrandProductList(ThemeBrandDetailProductListRequest(pageNum = pageNum, id = themeId)).observe(this) { response ->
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