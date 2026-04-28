package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CalendarEasterEggResponse(var data: CalendarEasterEggEntity = CalendarEasterEggEntity()) : SuperResponse() {

    @Serializable
    data class CalendarEasterEggEntity(
        /**
         * 优惠券列表
         */
        var applyCouponResponseDTOS: ArrayList<CouponEntity> = arrayListOf(),
        /**
         * 积分数据
         */
        var integralPrizeRespDTO: IntegralEntity? = null,
        /**
         * 奖品标题
         */
        var prizeTitle: String = "",
        /**
         * 券、积分配置展示图片
         */
        var rewardImgUrl: String = "",
        /**
         * 奖励类型 1 积分； 2 券； 3 图文
         */
        var rewardType: Int = 0,
        /**
         * 图文数据（阅历部分使用）
         */
        var textResDto: TextResEntity? = null,
        /**
         * 图文数据（龙字部分使用）
         */
        var imageTextRecommendDTO: ImageTextRecommendEntity? = null,
    )

    @Serializable
    data class TextResEntity(
        var buttonText: String? = null,
        var guidingLanguage: String = "",
        var imgUrl: String = "",
        var linkType: String = "",
        var skipName: String = "",
        var skipValue: String = "",
        var subSkipType: String = "",
        var subSkipValue: String = "",
        var thumbnailUrl: String = "",
    )

    @Serializable
    data class ImageTextRecommendEntity(
        var abbreviationsImgUrl: String = "",
        var buttonCopy: String? = null,
        var linkType: String = "",
        var recommendImgUrl: String = "",
        var skipName: String = "",
        var skipValue: String = "",
        var subSkipType: String = "",
        var subSkipValue: String = "",
    )

    @Serializable
    data class CouponEntity(
        var backgroundImage: String = "",
        var businessPurposes: BusinessPurpose = BusinessPurpose.MARKET_BUSINESS,
        var couponType: CouponType = CouponType.NORMAL_DISCOUNT,
        var discount: Double = 0.0,
        var discountStr: String = "",
        var endDate: String = "",
        var startDate: String = "",
        var visibleDescription: String = "",
        var visibleName: String = "",
    ) {
        enum class CouponType {
            /**
             * 普通折扣券
             */
            NORMAL_DISCOUNT,

            /**
             * 满金额减现金券
             */
            FULL_PRICE_MINUS_CASH,

            /**
             * 满数量折扣券
             */
            FULL_QUANTITY_DISCOUNT,

            /**
             * 代金券
             */
            CASH_VOUCHER,

            /**
             * 兑换券
             */
            EXCHANGE,

            /**
             * 固定数量折扣券
             */
            FIXED_QUANTITY_DISCOUNT,

            /**
             * 满免券
             */
            FULL_QUANTITY_FREE,

            /**
             * 运费券
             */
            FREIGHT_COUPON
        }

        enum class BusinessPurpose {
            MARKET_BUSINESS,
            BULK_BUSINESS,
            E_COMMERCE_BUSINESS,
            INTEGRAL_BUSINESS,
            EMPLOYEE_BUSINESS
        }
    }

    @Serializable
    data class IntegralEntity(var integral: Double = 0.0, var integralStr: String = "")
}