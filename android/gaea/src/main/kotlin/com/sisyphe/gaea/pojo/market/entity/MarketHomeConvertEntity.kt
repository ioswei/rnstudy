package com.sisyphe.gaea.pojo.market.entity

import android.os.Parcelable
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.read.response.PresaleRecommendResponse
import com.sisyphe.gaea.pojo.topic.TopicRecommendEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商城首页通用实体
 */
@Serializable
@Parcelize
data class MarketHomeConvertEntity(
    /**
     * 是否有分割线
     */
    var isDiv: Boolean? = true,
    /**
     * 列表Holder类型
     */
    var modelType: ViewType = ViewType.Default,
    /**
     * Banner列表数据
     */
    var banners: MutableList<MarketHomeCommonEntity>? = mutableListOf(),
    /**
     * 金刚区列表数据
     */
    var kings: MutableList<MarketHomeCommonEntity>? = mutableListOf(),
    /**
     * 营销楼层数据
     */
    var marketingFloor: MarketHomeMarketingFloorEntity? = null,
    /**
     * 精选推荐列表数据
     */
    var recommends: MutableList<MarketHomeCommonEntity?>? = mutableListOf(),
    /**
     * 新书速递列表数据
     */
    var newBooks: MutableList<GoodsEntity>? = mutableListOf(),
    /**
     * 新品预售
     */
    var presales: MutableList<PresaleRecommendResponse.DataBean>? = mutableListOf(),
    /**
     * 榜单列表数据
     */
    var rankings: MutableList<RankingEntity>? = mutableListOf(),
    /**
     * 热搜列表数据
     */
    var searchHots: MutableList<MarketHomeCommonEntity>? = mutableListOf(),
    /**
     * 特色专区列表数据
     */
    var featureAreas: MutableList<MarketHomeCommonEntity>? = mutableListOf(),
    /**
     * 名家作品列表数据
     */
    var writerBooks: MutableList<MarketHomeCommonEntity?>? = mutableListOf(),
    /**
     * 大奖书系列表数据
     */
    var prizeBooks: MutableList<MarketHomeCommonEntity?>? = mutableListOf(),
    /**
     * 出版社推荐列表数据
     */
    var pressRecommends: MutableList<MarketHomeCommonEntity?>? = mutableListOf(),
    /**
     * 品管推荐列表数据
     */
    var qaRecommendBooks: MutableList<GoodsEntity>? = mutableListOf(),

    /**
     * 文创（不二生活）列表数据
     */
    var stationeryBooks: MutableList<GoodsEntity>? = mutableListOf(),

    /**
     * 分类好书列表数据
     */
    var floorBooks: MutableList<FloorEntity>? = mutableListOf(),

    val floorBook: FloorEntity? = null,
    /**
     * 更多好书列表数据
     */
    var moreBooks: MutableList<TopicRecommendEntity>? = mutableListOf(),

    /**
     * 主题找书
     */
    var themeBooks: MutableList<TopicRecommendEntity>? = mutableListOf(),


    ) : Parcelable

enum class ViewType(val type: Int, val value: String) {
    Default(-1, "缺省值"),
    Banner(0, "banner"),
    KingArea(1, "金刚区"),
    HotArea(2, "大家都在看"),
    MarketingFloor(3, "营销楼层"),
    NewBook(4, "新书速递"),
    Presale(5, "新品预售"),
    FeatureArea(6, "特色专区"),
    ThemeBook(7, "主题选书"),
    Ranking(8, "西西弗榜单"),
    Writer(9, "名家作品"),
    PrizeBook(10, "大奖书系"),
    Press(11, "出版社推荐"),
    Quality(12, "品管推荐"),
    Culture(13, "文创"),
    CategoryBook(14, "分类好书"),
    MoreBook(15, "更多好书"),
}
