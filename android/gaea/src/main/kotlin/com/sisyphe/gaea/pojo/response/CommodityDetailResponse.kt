package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
class CommodityDetailBaseRequest(
    val spuCode: String,
    val skuCode: String,
)

@Serializable
data class CommodityDetailRequest(
    val spuCode: String,
    val skuCode: String,
    val stationCode: String,
)

@Serializable
data class CommodityDetailResponse(
    val data: CommodityDetailEntity = CommodityDetailEntity()
) : SuperResponse() {

    @Serializable
    data class CommodityDetailEntity(
        val cardList: List<CommodityDetailStruct> = arrayListOf(),
        val bottomInfo: CommodityActionAreaEntity = CommodityActionAreaEntity(),
        val spuInfo: CommoditySpuInfo = CommoditySpuInfo(),
        val shareInfo: CommodityShareInfo = CommodityShareInfo(),
    ) {

        /**
         * 数据结构
         */
        @Serializable
        data class CommodityDetailStruct(
            val cardID: Int = 0,
            val info: JsonElement? = null
        )

        /**
         * 底部交互区域
         */
        @Serializable
        data class CommodityActionAreaEntity(
            val collected: Boolean = false,
            val onSaleInfo: CommodityOnSaleEntity? = null,
            val presaleInfo: CommodityPresaleEntity? = null,
            @SerialName(value = "seckillInfo")
            val secKillInfo: CommoditySecKillEntity? = null,
            val buttonList: List<CommodityButtonType> = arrayListOf()
        ) {

            @Serializable
            data class CommodityOnSaleEntity(
                val showText: String = "",
            )

            @Serializable
            data class CommodityPresaleEntity(
                val startShowText: String = "",
                val endShowText: String = "",
                val startTime: String = "",
                val id: Long = 0L,
            )

            @Serializable
            data class CommoditySecKillEntity(
                val hasInActivitySession: Boolean = true,
                val linkType: String = "",
                val showText: String = "",
                val skipValue: String = "",
                val hasInReleaseCalendar: Boolean = true,
            )

            enum class CommodityButtonType {
                /**
                 * 加入购物车
                 */
                CART,

                /**
                 * 预售未订阅开售通知
                 */
                SUBSCRIBE_PRESALE,

                /**
                 * 预售已订阅开售通知
                 */
                SUBSCRIBED_PRESALE,

                /**
                 * 预售购买
                 */
                BUY_PRESALE,

                /**
                 * 预售售罄
                 */
                PRESALE_SOLD_OUT,

                /**
                 * 到货提醒
                 */
                ARRIVAL_REMINDER,

                /**
                 * 立即购买
                 */
                BUY_NOW,

                /**
                 * 不支持购买
                 */
                BUY_NOT_SUPPORTED,

                /**
                 * 秒杀中
                 */
                SECKILL_IN_PROGRESS,

                /**
                 * 立即购买（不可购买）
                 */
                BUY_NOW_DISABLED,

                /**
                 * 加入购物车（不可购买）
                 */
                CART_DISABLED
            }
        }

        /**
         * spu 相关信息
         */
        @Serializable
        data class CommoditySpuInfo(
            val spuCode: String = "",
            val spuType: Int = 1
        )

        /**
         * 分享相关信息
         */
        @Serializable
        data class CommodityShareInfo(
            val h5Url: String = "",
            val author: String = "",
            val spuShareSubTitle: String = "",
            val spuShareTitle: String = "",
            val spuShareImage: String = "",
            val spuPosterImage: String = "",
        )
    }
}

/**
 * 40001: banner
 */
@Serializable
data class CommodityBannerEntity(
    val appImageUrl: String = "",
    val videos: List<String> = arrayListOf(),
    val detailImageList: List<String> = arrayListOf(),
    val exclusive: CommodityExclusiveEntity? = null
) {

    @Serializable
    data class CommodityExclusiveEntity(
        val title: String = "",
        val comment: String = "",
    )
}

/**
 * 40002: 基础信息（价格，营销）
 */
@Serializable
data class CommodityBasicEntity(
    val rollingCopyList: List<String> = arrayListOf(),
    val productPrice: CommodityProductPriceEntity = CommodityProductPriceEntity(),
    val labelList: List<CommodityLabelEntity> = arrayListOf(),
) {

    @Serializable
    data class CommodityProductPriceEntity(
        val minSalePrice: Double = 0.0,
        val maxSalePrice: Double = 0.0,
    )

    @Serializable
    data class CommodityLabelEntity(
        val labelList: List<LabelEntity> = arrayListOf(),
        val giftProductInfo: GiftProductInfo? = null
    )

    @Serializable
    data class LabelEntity(
        val code: String = "",
        val showText: String = "",
        val type: CommodityLabelType = CommodityLabelType.UNDEFINED,
        val receive: Boolean = false,
    )

    @Serializable
    @Parcelize
    data class GiftProductInfo(
        val activityCode: String = "",
        val mainProductMinQuantity: Int = 0,
        val showText: String = "",
        /**
         * 活动类型（满赠：REACH_GIFT； 每满赠：EACH_REACH_GIFT）
         */
        val conditionActivityType: String = "",
    ) : Parcelable
}

enum class CommodityLabelType {
    /**
     * 预售活动
     */
    PRESALE,

    /**
     * 券活动
     */
    COUPON,

    /**
     * 条件活动
     */
    CONDITION,

    /**
     * 未定义
     */
    UNDEFINED
}

/**
 * 40003: 售后保障
 */
@Serializable
data class CommodityPromiseEntity(
    val promiseInfoList: List<PromiseEntity> = arrayListOf(),
) {

    @Serializable
    data class PromiseEntity(
        val title: String = "",
        val content: String = "",
        val support: Boolean = true,
    )
}

/**
 * 40004: 名称，推荐语
 */
@Serializable
data class CommodityNameEntity(
    val title: String = "",
    val recommendText: String = "",
)

/**
 * 40005: 排行榜
 */
@Serializable
data class CommodityRankEntity(
    val name: String = "",
    val rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType = BookDetailBrandResponse.BookDetailBrandEntity.RankType.NEW,
    val categoryCode: String = "",
    val ranking: Int = 0,
)

/**
 * 40006: 销售属性（规格，作者，出版社）
 */
@Serializable
data class CommoditySalePropertiesEntity(
    val skuInfo: CommoditySaleProperties = CommoditySaleProperties(),
    val authorList: List<CommodityAuthorEntity> = arrayListOf(),
    val pressInfo: CommodityPressEntity? = null,
) {

    @Serializable
    data class CommoditySaleProperties(
        val checkedSkuCode: String = "",
        val checkedSkuName: String = "",
        val imageList: List<String> = arrayListOf(),
        val count: Int = 0,
    )

    @Serializable
    @Parcelize
    data class CommodityAuthorEntity(
        val code: String = "",
        val name: String = "",
    ) : Parcelable

    @Serializable
    data class CommodityPressEntity(
        val name: String = "",
        val h5Url: String = ""
    )


}

/**
 * 40007: 附近门店（占位）
 */
@Serializable
data class CommodityStoreEntity(
    val open: Boolean = true
)

/**
 * 40008: 插图广告
 */
@Serializable
data class CommodityAdvEntity(
    val imgUrl: String = "",
    val linkType: String = "",
    val skipValue: String = "",
    val skipName: String = "",
    val subSkipType: Int = 0,
    val subSkipValue: String = "",
)

/**
 * 40009: 网页富文本内容
 */
@Serializable
data class CommodityRichTextEntity(
    val h5Url: String = ""
)

/**
 * 40010: 相关推荐（占位）
 */
@Serializable
data class CommodityRecommendEntity(
    val open: Boolean = true
)

/**
 * 40011: 所属分类（占位）
 */
@Serializable
data class CommodityClassifyEntity(
    val open: Boolean = true,
    val frontCategoryTree: List<CommodityCategoryEntity> = arrayListOf(),
) {

    @Serializable
    data class CommodityCategoryEntity(
        val categoryCode: String = "",
        val categoryName: String = "",
    )
}