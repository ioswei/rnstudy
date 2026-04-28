package com.sisyphe.gaea.entity.shoppingcart

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 购物车，计价结果
 * 上级实体：ShoppingCartEntity
 */
@Serializable
@Parcelize
data class CalculatorBean(
    /**
     * 优惠后金额
     */
    val afterDiscountPrice: Double = 0.0,
    /**
     * 优惠金额
     */
    @Deprecated("V1.12.0用于展示优惠券优惠金额，从V1.13.0开始废弃此字段")
    val discountPrice: Double = 0.0,

    /**
     * 总优惠金额
     */
    val totalDiscountPrice: Double = 0.0,

    /**
     * 优惠券金额
     */
    @Deprecated("V1.12.0用于展示优惠券优惠金额，从V1.13.0开始废弃此字段")
    val couponDiscountPrice: Double = 0.0,
    /**
     * 商品总价额
     */
    val totalPrice: Double = 0.0,

    /**
     * 营销活动验证,不为空表示有参与次数不足的活动
     */
    val activityInfoCheckResponses: List<ActivityInfoCheckBean> = arrayListOf(),

    /**
     * 优惠明细
     */
    val discountDetails: List<CartDiscountDetail> = arrayListOf(),

    ) : Parcelable {

    @Serializable
    @Parcelize
    data class ActivityInfoCheckBean(
        /**
         * 活动编码
         */
        val activityCode: String = "",
        /**
         * 用户可参加次数
         */
        val userCanJoinAmount: Int = 0,
        /**
         * 可见的活动名称
         */
        val visibleName: String = "",
    ) : Parcelable

    /**
     * 优惠明细
     */
    @Serializable
    @Parcelize
    data class CartDiscountDetail(
        /**
         * 优惠金额
         */
        val discountAmount: Double = 0.0,
        /**
         * 优惠项
         */
        val discountItem: String = "",
    ) : Parcelable
}