package com.sisyphe.market.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.trackLambda
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.gaea.pojo.market.entity.RankingEntity
import com.sisyphe.gaea.pojo.request.BrandHomeCommonCategoryListRequest
import com.sisyphe.gaea.pojo.request.BrandHomeHotConcernListRequest
import com.sisyphe.gaea.pojo.request.BrandHomeThemeListRequest
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.market.fragment.adapter.MarketRankingAdapter
import com.sisyphe.mobile.databinding.LibMarketHomeChartsBinding
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商城首页-西西弗榜单控件
 */
@AndroidEntryPoint
class MarketHomeChartsView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    //榜单及商品列表
    private var chartsList = mutableListOf<RankingEntity>()

    @Inject
    lateinit var mAdapter: MarketRankingAdapter

    private var binding =
        LibMarketHomeChartsBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        initView()
        //getChartsData()
    }

    private fun initView() {
        with(binding.libMarketHomeChartsMoreRecyclerView) {
            layoutManager = LinearLayoutManager(context).apply {
                orientation = LinearLayoutManager.HORIZONTAL
            }
            adapter = mAdapter
        }
        jumpPage()
    }

    private fun jumpPage() {
        binding.libMarketHomeChartsMoreLayout.setRepeatClickListener {
            //埋点处理
            trackLambda("OnlineStorePageRankAreaAllButtonClick")
            // 西西弗榜单页面跳转
            ARouter.getInstance().build(Router.ActivityScope.brandHomeActivity).navigation()
        }
    }

    fun upData(block: (() -> Unit)? = null) {
        getData(block)
    }


    /**
     * 分类楼层
     */
    private fun getData(block: (() -> Unit)? = null) {
        marketHomeViewmodel.marketRankingConfig().observe(activity) { response ->
            when (response) {
                is CacheWrapResponse.Cache -> {
                    val configs = response.cacheResponse?.data
                    if ((configs?.size ?: 0) > 0) {
                        this.visibility = VISIBLE
                        val data = configs ?: mutableListOf<MarketHomeCommonEntity>()
                        dealCharts(data.toMutableList())
                    } else {
                        this.visibility = GONE
                    }
                    block?.invoke()
                }

                is CacheWrapResponse.Error -> {
                    block?.invoke()
                }
            }
        }
    }

    private fun dealCharts(chartsConfigs: MutableList<MarketHomeCommonEntity?>) {
        // 榜单配置数据
        chartsList.clear()
        val rankingConfigCount = chartsConfigs.size
        for (i in 0 until rankingConfigCount) {
            val rankingConfigEntity = chartsConfigs[i]
            when (rankingConfigEntity?.rankType) {
                BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL,
                BookDetailBrandResponse.BookDetailBrandEntity.RankType.WEEK -> {
                    requestRanking2HotProduct(
                        code = rankingConfigEntity.rankCode,
                        name = rankingConfigEntity.rankName,
                        desc = rankingConfigEntity.rankDesc,
                        color = rankingConfigEntity.color,
                        rankingTotalCount = rankingConfigCount,
                        sort = rankingConfigEntity.sort,
                        rankType = rankingConfigEntity.rankType,
                        hasShow = rankingConfigEntity.hasShow,
                        isBr = rankingConfigEntity.isBr
                    )
                }

                BookDetailBrandResponse.BookDetailBrandEntity.RankType.NEW -> {
                    requestRanking2NewProduct(
                        code = rankingConfigEntity.rankCode,
                        name = rankingConfigEntity.rankName,
                        desc = rankingConfigEntity.rankDesc,
                        color = rankingConfigEntity.color,
                        rankingTotalCount = rankingConfigCount,
                        sort = rankingConfigEntity.sort,
                        rankType = rankingConfigEntity.rankType,
                        hasShow = rankingConfigEntity.hasShow,
                        isBr = rankingConfigEntity.isBr
                    )
                }

                BookDetailBrandResponse.BookDetailBrandEntity.RankType.CATEGORY -> {
                    requestRanking2CategoryProduct(
                        code = rankingConfigEntity.rankCode,
                        name = rankingConfigEntity.rankName,
                        desc = rankingConfigEntity.rankDesc,
                        color = rankingConfigEntity.color,
                        rankingTotalCount = rankingConfigCount,
                        sort = rankingConfigEntity.sort,
                        rankType = rankingConfigEntity.rankType,
                        hasShow = rankingConfigEntity.hasShow,
                        isBr = rankingConfigEntity.isBr
                    )
                }

                BookDetailBrandResponse.BookDetailBrandEntity.RankType.SUBJECT -> {
                    requestRanking2ThemeProduct(
                        code = rankingConfigEntity.rankCode,
                        name = rankingConfigEntity.rankName,
                        desc = rankingConfigEntity.rankDesc,
                        color = rankingConfigEntity.color,
                        rankingTotalCount = rankingConfigCount,
                        sort = rankingConfigEntity.sort,
                        rankType = rankingConfigEntity.rankType,
                        hasShow = rankingConfigEntity.hasShow,
                        isBr = rankingConfigEntity.isBr
                    )
                }

                else -> {}
            }
        }
    }

    /**
     * 查询榜单商品（根据上一接口返回的数据查询商品列表:实时和一周）
     */
    private fun requestRanking2HotProduct(
        code: String,
        name: String,
        desc: String,
        color: String,
        rankingTotalCount: Int,
        sort: Int,
        rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType,
        hasShow: Boolean,
        isBr: Boolean
    ) {
        marketViewmodel.doBrandHomeHotConcernListForMarketIndex(
            BrandHomeHotConcernListRequest(
                rankType
            )
        ).observe(activity) {
            convertRankingData(
                code = code,
                name = name,
                desc = desc,
                color = color,
                rankingTotalCount = rankingTotalCount,
                sort = sort,
                rankType = rankType,
                goodsBeans = it.cacheResponse?.data ?: arrayListOf(),
                hasShow = hasShow,
                isBr = isBr
            )
        }
    }

    /**
     * 查询榜单商品（根据上一接口返回的数据查询商品列表:新书榜）
     */
    private fun requestRanking2NewProduct(
        code: String,
        name: String,
        desc: String,
        color: String,
        rankingTotalCount: Int,
        sort: Int,
        rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType,
        hasShow: Boolean,
        isBr: Boolean
    ) {
        marketViewmodel.doBrandHomeNewBookCategoryListForMarketIndex(
            BrandHomeCommonCategoryListRequest()
        ).observe(activity) {
            convertRankingData(
                code = code,
                name = name,
                desc = desc,
                color = color,
                rankingTotalCount = rankingTotalCount,
                sort = sort,
                rankType = rankType,
                goodsBeans = it.cacheResponse?.data ?: mutableListOf(),
                hasShow = hasShow,
                isBr = isBr
            )
        }
    }

    /**
     * 查询榜单商品（根据上一接口返回的数据查询商品列表:分类榜）
     */
    private fun requestRanking2CategoryProduct(
        code: String,
        name: String,
        desc: String,
        color: String,
        rankingTotalCount: Int,
        sort: Int,
        rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType,
        hasShow: Boolean,
        isBr: Boolean
    ) {
        marketViewmodel.doBrandHomeCategoryListForMarketIndex(
            BrandHomeCommonCategoryListRequest(
                code
            )
        ).observe(activity) {
            convertRankingData(
                code = code,
                name = name,
                desc = desc,
                color = color,
                rankingTotalCount = rankingTotalCount,
                sort = sort,
                rankType = rankType,
                goodsBeans = it.cacheResponse?.data ?: mutableListOf(),
                hasShow = hasShow,
                isBr = isBr
            )
        }
    }

    /**
     * 查询榜单商品（根据上一接口返回的数据查询商品列表:主题榜）
     */
    private fun requestRanking2ThemeProduct(
        code: String,
        name: String,
        desc: String,
        color: String,
        rankingTotalCount: Int,
        sort: Int,
        rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType,
        hasShow: Boolean,
        isBr: Boolean
    ) {
        marketViewmodel.doBrandHomeThemeList(
            BrandHomeThemeListRequest(
                code
            )
        ).observe(activity) {
            convertRankingData(
                code = code,
                name = name,
                desc = desc,
                color = color,
                rankingTotalCount = rankingTotalCount,
                sort = sort,
                rankType = rankType,
                goodsBeans = it.response?.data ?: mutableListOf(),
                hasShow = hasShow,
                isBr = isBr
            )
        }
    }

    /**
     * 榜单数据循环请求数据拼接转换
     */
    private fun convertRankingData(
        code: String,
        name: String,
        desc: String,
        color: String,
        rankingTotalCount: Int,
        sort: Int,
        rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType,
        goodsBeans: List<GoodsEntity>,
        hasShow: Boolean,
        isBr: Boolean
    ) {
        val rankingBean = RankingEntity(
            code = code,
            title = name,
            describe = desc,
            color = color,
            categoryCode = code,
            productBeans = goodsBeans,
            sort = sort,
            rankType = rankType,
            hasShow = hasShow,
            isBr = isBr
        )
        chartsList.add(rankingBean)

        if (rankingTotalCount == chartsList.size) {
            val bookRankingList =
                chartsList.filter { entity -> entity.productBeans.size != 0 }
            val rankingList =
                bookRankingList.sortedBy { rankingEntity -> rankingEntity.sort }

            if ((rankingList.size) > 0) {
                mAdapter.setDatas(rankingList.toMutableList())
            }
        }
    }
}