package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonElement

@Serializable
data class IndexLayoutStructResponse(var data: List<IndexLayoutStruct> = arrayListOf()) :
    SuperResponse()

@Serializable
data class IndexLayoutStruct(
    val cardID: Int = 0,
    val info: JsonElement? = null
)

@Serializable
data class BannerInfo(val bannerList: List<BannerEntity> = arrayListOf()) {

    @Serializable
    data class BannerEntity(
        /**
         * Banner展示图
         */
        var operationPositionPatternUrl: String = "",
        var themeColor: String = "",
        var linkType: String = "",
        var skipName: String = "",
        var skipValue: String = "",
        var subSkipType: Int = 0,
        var subSkipValue: String = "",
    )
}

@Serializable
data class KingKongInfo(val kingKongList: List<KingKongEntity> = arrayListOf()) {
    @Serializable
    data class KingKongEntity(
        /**
         * 是否有小红点
         */
        var floatingRed: Boolean = false,
        /**
         * 图片
         */
        var imgUrl: String = "",

        /**
         * 名称
         */
        var name: String = "",
        var linkType: String = "",
        var skipName: String = "",
        var skipValue: String = "",
        var subSkipType: Int = 0,
        var subSkipValue: String = "",
    )
}

@Serializable
data class HeavyInfo(
    /**
     * 重磅模块标题
     */
    var heavyTitle: String = "",
    /**
     * 重磅卡片列表
     */
    var heavyList: List<HeavyProductListResponse.HeavyProductListEntity> = arrayListOf()
)

@Serializable
data class TileInfo(var tileList: List<TileEntity> = arrayListOf()) {

    @Serializable
    data class TileEntity(
        var patchImage: String = "",
        var patchName: String = "",
        var linkType: String = "",
        var skipName: String = "",
        var skipValue: String = "",
        var subSkipType: Int = 0,
        var subSkipValue: String = "",
    )
}

@Serializable
data class SpecialLargeModuleEntity(
    var title: String = "",
    var hasNextPage: Boolean = false,
    var cardType: String = "",
    var specialLargeEntityList: List<SpecialLargeEntity> = arrayListOf(),

    @Transient
    var index: Int = 0,
) {

    @Serializable
    data class SpecialLargeEntity(
        var imgUrl: String = "",
        var linkType: String = "",
        var skipName: String = "",
        var skipValue: String = "",
        var subSkipType: Int = 0,
        var subSkipValue: String = "",
    )
}

@Serializable
data class SpecialShortModuleEntity(
    var title: String = "",
    var hasNextPage: Boolean = false,
    var cardType: String = "",
    var specialShortEntityList: List<SpecialShortEntity> = arrayListOf(),

    @Transient
    var index: Int = 0
) {

    @Serializable
    data class SpecialShortEntity(
        var spuCode: String = "",
        var spuType: Int = 1,
        var coverUrl: String = "",
        var productName: String = "",
        var description: String = "",
        var label: String = "",
        var labelType: LabelType = LabelType.NONE
    )
}

@Serializable
data class InsertBannerEntity(
    var cardType: String = "",
    var bannerList: List<BannerInfo.BannerEntity> = arrayListOf()
)

@Serializable
data class NewArrivalBookModuleEntity(
    var title: String = "",
    var cardType: String = "",
    var newArrivalBookEntity: List<NewArrivalBookEntity> = arrayListOf(),

    @Transient
    var index: Int = 0,
) {

    @Serializable
    data class NewArrivalBookEntity(
        var spuCode: String = "",
        var spuType: Int = 0,
        var coverUrl: String = "",
        var bookName: String = "",
        var themeColor: String = "",
        /**
         * 1 白色； 2 黑色
         */
        var textColor: Int = 1,
        var authorName: String = "",
        var publishing: String = "",
        var publishCompany: String = "",
        var categoryFlagList: List<CategoryFlagEntity> = arrayListOf(),
        var recommendContent: String = "",
    ) {

        @Serializable
        data class CategoryFlagEntity(
            var categoryName: String = "",
            var categoryCode: String = "",
        )
    }
}

@Serializable
data class CategoryEntity(
    var categoryCode: String = "",
    var categoryName: String = "",
    /**
     * 分类Code完整路径
     */
    @Transient
    var categoryFullCode: String = "",
    @Transient
    var isFirstCategory: Boolean = false,
    @Transient
    var localSaveCategoryBean: LocalSaveCategoryBean = LocalSaveCategoryBean(),
) {
    fun getRequestCategoryCode(): String {
        return categoryFullCode.ifEmpty {
            categoryCode
        }
    }
}

/**
 * 本地暂存数据使用字段
 */
@Serializable
data class LocalSaveCategoryBean(
    var categoryEntity: CategoryEntity? = null,
    //回显使用
    var topCurrentCategory: MarketCategoryListResponse.MarketCategoryEntity? = null,
    var currentCategory: MarketCategoryListResponse.MarketCategoryEntity? = null,
    var leftCategory: MarketCategoryListResponse.MarketCategoryEntity? = null,
    var rightCategory: MarketCategoryListResponse.MarketCategoryEntity? = null,
    var leftPosition: Int = 0,
    var rightPosition: Int = 0,
)

@Serializable
data class CategoryModuleEntity(
    var title: String = "",
    var hasNextPage: Boolean = false,
    var cardType: String = "",
    var categoryLabelList: List<CategoryEntity> = arrayListOf(),
    var categoryFirstPageList: List<CategoryPageEntity> = arrayListOf()
) {

    @Serializable
    data class CategoryPageEntity(
        var spuCode: String = "",
        var spuType: String = "",
        var coverUrl: String = "",
        var productName: String = "",
        var description: String = "",
        var label: String = "",
        var labelType: LabelType = LabelType.NONE,
    )
}

@Serializable
data class ShortModuleEntity(
    var title: String = "",
    var hasNextPage: Boolean = false,
    var cardType: String = "",
    var specialShortEntityList: List<SpecialShortModuleEntity.SpecialShortEntity> = arrayListOf()
)

enum class LabelType {
    /**
     * 不显示
     */
    NONE,

    /**
     * 独家信息
     */
    EXCLUSIVE_INFO,

    /**
     * 畅销信息
     */
    SELL_WELL_INFO,

    /**
     * 人气信息
     */
    POPULARITY_INFO
}

@Serializable
data class RecommendCategoryModuleEntity(
    var recommendTitle: String = "",
    var hasNextPage: Boolean = false,
    var cardType: String = "",
    var recommendLabelList: List<CategoryEntity> = arrayListOf(),
    var recommendFirstPageList: List<RecommendCategoryPageEntity> = arrayListOf()
) {

    @Serializable
    data class RecommendCategoryPageEntity(
        var spuCode: String = "",
        var spuType: String = "",
        var coverUrl: String = "",
        var productName: String = "",
        var description: String = "",
        var label: String = "",
    )
}

@Serializable
data class IndexModuleEntityRequest(val cardType: String)

@Serializable
data class PagerEntityRequest(val pageNum: Int, val pageSize: Int = 10)


@Serializable
data class PagerEntityExclusiveRequest(
    val pageNum: Int,
    val pageSize: Int = 10,
    val categoryFullCode: String? = null,
)


@Serializable
data class IndexModulePagerEntityRequest(
    val cardType: String,
    val pageNum: Int,
    val pageSize: Int = 10
)

@Serializable
data class IndexModulePagerEntityByIdRequest(
    val cardType: String,
    val cardTypeId: String,
    val pageNum: Int,
    val pageSize: Int = 10
)

@Serializable
data class TileEntityResponse(var data: List<TileInfo.TileEntity> = arrayListOf()) : SuperResponse()

@Serializable
data class BannerEntityResponse(var data: List<BannerInfo.BannerEntity> = arrayListOf()) :
    SuperResponse()

@Serializable
data class KingKongEntityResponse(var data: List<KingKongInfo.KingKongEntity> = arrayListOf()) :
    SuperResponse()

@Serializable
data class SpecialLargeEntityResponse(var data: PageEntity<SpecialLargeModuleEntity.SpecialLargeEntity> = PageEntity()) :
    SuperResponse()

@Serializable
data class SpecialShortEntityResponse(var data: PageEntity<SpecialShortModuleEntity.SpecialShortEntity> = PageEntity()) :
    SuperResponse()

@Serializable
data class InsertBannerEntityResponse(var data: List<BannerInfo.BannerEntity> = arrayListOf()) :
    SuperResponse()

@Serializable
data class NewArrivalEntityResponse(var data: PageEntity<NewArrivalBookModuleEntity.NewArrivalBookEntity> = PageEntity()) :
    SuperResponse()

@Serializable
data class CategoryEntityResponse(var data: List<CategoryEntity> = arrayListOf()) : SuperResponse()

@Serializable
data class CategoryBookEntityResponse(var data: PageEntity<CategoryModuleEntity.CategoryPageEntity> = PageEntity()) :
    SuperResponse()

@Serializable
data class RecommendBookEntityResponse(var data: PageEntity<RecommendCategoryModuleEntity.RecommendCategoryPageEntity> = PageEntity()) :
    SuperResponse()

@Serializable
data class CalendarNoticeResponse(var data: Boolean) : SuperResponse()

@Serializable
data class IndexPagerEntityResponse(var data: PageEntity<IndexPagerEntity> = PageEntity()) :
    SuperResponse() {

    @Serializable
    data class IndexPagerEntity(

        val spuCode: String = "",
        /**
         * 类型(1:图书 2:咖啡 3:文创 4:少儿图书)
         */
        @SerialName("contentType")
        val spuType: Int = 1,
        /**
         * spu名称
         */
        val spuName: String = "",
        /**
         * 商品封面图
         */
        val appImage: String = "",
        /**
         * 作者名称
         */
        val authorName: String = "",
        /**
         * 出版社名称
         */
        val pressName: String = "",
        /**
         * 9字推荐
         */
        val recommendation9w: String = "",
        /**
         * 独家信息
         */
        val exclusiveInfo: String = "",
        /**
         * 人气信息
         */
        val popularityInfo: String = "",
        /**
         * 畅销信息
         */
        val sellWellInfo: String = "",
    )
}


@Serializable
data class ExclusiveBannerEntityResponse(var data: PageEntity<ExclusiveBannerEntity> = PageEntity()) :
    SuperResponse() {
    @Serializable
    data class ExclusiveBannerEntity(
        var imgUrl: String = "",
        var linkType: String = "",
        var skipName: String = "",
        var skipValue: String = "",
        var subSkipType: Int = 0,
        var subSkipValue: String = "",
    )
}

@Serializable
data class ExclusiveCategoryFlagEntityResponse(var data: PageEntity<CategoryFlagEntity> = PageEntity()) :
    SuperResponse() {

    @Serializable
    data class CategoryFlagEntity(
        var categoryName: String = "",
        var categoryCode: String = "",
    )
}





