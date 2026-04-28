package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * CouponResponse
 *
 * @author : Snow
 * @date : 2019-11-11 11:28
 */
@Serializable
data class CouponResponseX(var data: PageEntity<ListBean> = PageEntity()) : SuperResponse() {

    @Serializable
    @Parcelize
    data class ListBean(
        /**
         * 活动名称
         */
        var activityName: String? = "",
        /**
         * 券批次名称
         */
        var couponBatchName: String? = "",
        /**
         * 活动Code
         */
        var couponActivityCode: String? = "",
        /**
         * 券号
         */
        var couponCode: String? = "",
        /**
         * 优惠券类别:
         * NORMAL_DISCOUNT 普通折扣券
         * FULL_PRICE_MINUS_CASH  满金额减现金券
         * FULL_QUANTITY_DISCOUNT  满数量折扣券
         * CASH_VOUCHER  代金券
         * EXCHANGE  兑换券
         * FIXED_QUANTITY_DISCOUNT  固定数量折扣券
         * FULL_QUANTITY_FREE  满免券"
         */
        var couponType: String? = null,
        /**
         * 是否显示去使用
         */
        var hasShowUse: Boolean = false,
        /**
         * 面值
         */
        var discount: String = "",
        /**
         * 使用说明
         */
        var couponMemo: String? = "",
        /**
         * 状态: 0 已使用，1 未使用，2 已过期
         */
        var couponStatus: String? = "",
        /**
         * 到期时间
         */
        var endTime: String? = "",
        /**
         * 图片地址
         */
        var pictureUrl: String? = "",
        /**
         * 领取时间
         */
        var pushTime: String? = "",
        /**
         * 开始时间
         */
        var startTime: String? = "",
        /**
         * 优惠值颜色值
         */
        var discountValueColor: String? = "#046626",
        /**
         * 展示名称颜色值
         */
        var displayNameColor: String? = "#046626",
        /**
         * 有效期颜色值
         */
        var receiveDateColor: String? = "#046626",
        /**
         * 可见的活动名称
         */
        var visibleName: String? = null,

        /**
         * 券规则的准入条件
         */
        var activityRuleConditionDTO: GoodsActivityEntity.ActivityRuleConditionEntity? = null,

        /**
         * 券规则的优惠结果
         */
        var activityRuleResultItemDTO: GoodsActivityEntity.ActivityRuleResultItemEntity? = null,
        //分享内容
        /**
         * 失效时间戳
         */
        var expirationTimeStamp: Long = 0L,
        /**
         * 分享地址
         */
        var shareUrl: String? = "",
        /**
         * 昵称
         */
        var nickName: String? = "",
        /**
         * 真实姓名
         */
        var name: String? = "",
    ) : Parcelable {
        /**
         * 券展示分类
         */
        val couponShowType: GoodsActivityEntity.CouponShowType
            get() {
                return when (couponType) {
                    "NORMAL_DISCOUNT", "FULL_QUANTITY_DISCOUNT", "FIXED_QUANTITY_DISCOUNT" -> GoodsActivityEntity.CouponShowType.TYPE_DISCOUNT
                    "FULL_QUANTITY_FREE" -> GoodsActivityEntity.CouponShowType.FULL_QUANTITY_FREE
                    "EXCHANGE" -> GoodsActivityEntity.CouponShowType.EXCHANGE
                    "FULL_PRICE_MINUS_CASH", "CASH_VOUCHER" -> GoodsActivityEntity.CouponShowType.TYPE_CASH
                    else -> GoodsActivityEntity.CouponShowType.TYPE_CASH
                }
            }
    }
}