package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class AnimeDetailResponse(var data: AnimeDetailModuleEntity = AnimeDetailModuleEntity()) : SuperResponse() {

    @Serializable
    data class AnimeDetailModuleEntity(
        val channelType: ChannelType = ChannelType.ANIME,
        val properties: Properties = Properties(),
        val cartList: List<AnimeCardModule> = arrayListOf(),
    ) {

        @Serializable
        data class Properties(var topBackgroundColor: String = "#0B9DD8")

        @Serializable
        enum class ChannelType {
            ANIME
        }

        @Serializable
        data class AnimeCardModule(
            val cardID: Int = 0,
            val info: JsonElement? = null
        )
    }
}

/**
 * 30001
 */
@Serializable
data class AnimeCategoryModule(
    val categoryList: List<BannerEntity> = arrayListOf(),
    val animeCategoryCode: String = ""
)

/**
 * 30002
 */
@Serializable
data class BannerModule(
    val bannerList: List<BannerEntity> = arrayListOf(),
)

/**
 * 30003
 */
@Serializable
data class IpBannerModule(
    val ipFloorList: List<BannerEntity> = arrayListOf(),
)

/**
 * 30004
 */
@Serializable
data class ActivityBannerModule(
    val activityFloorList: List<BannerEntity> = arrayListOf(),
)

@Serializable
data class BannerEntity(
    var imgUrl: String = "",
    var linkType: String = "",
    var skipName: String = "",
    var skipValue: String = "",
    var subSkipType: Int = 0,
    var subSkipValue: String = "",
    var title: String = "",
)

@Serializable
data class AnimeFeedListResponse(var data: PageEntity<FeedRecordsEntity>) : SuperResponse() {
    @Serializable
    data class FeedRecordsEntity(
        val adv: AdvEntity = AdvEntity(),
        val productInfo: ProductInfoEntity = ProductInfoEntity(),
        val type: Int = 0,
    ) {
        @Serializable
        data class AdvEntity(
            var imgUrl: String = "",
            var linkType: String = "",
            var skipName: String = "",
            var skipValue: String = "",
            var subSkipType: String = "",
            var subSkipValue: String = "",
            var title: String = "",
        )

        @Serializable
        data class ProductInfoEntity(
            var backgroundColor: String = "#FFFFFF",
            var frontColor: String = "#000000",
            //(1:图书 2:咖啡 3:文创 4:少儿图书)
            var contentType: Int = 0,
            //1 是全部铺满封面 2是图书
            var imgType: Int = 1,
            var imgUrl: String = "",
            var spuCode: String = "",
            var spuName: String = "",
            //前合类目二级名称
            var frontCategoryLevel2Name: String = "",
            //前合类目三级名称
            var frontCategoryLevel3Name: String = "",

            )
    }
}

