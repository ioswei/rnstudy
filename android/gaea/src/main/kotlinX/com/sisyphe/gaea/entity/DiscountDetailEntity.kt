package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 优惠明细
 */
@Serializable
@Parcelize
class DiscountDetailEntity(
    /**
     * 优惠后金额
     */
    var afterDiscountAmount: Double = 0.00,
    /**
     * 数量
     */
    var amount: Int = 0,
    /**
     * 起始金额
     */
    var beforeDiscountAmount: Double = 0.00,
    /**
     * 优惠金额
     */
    var discountAmount: Double = 0.00,
    /**
     * discountDescribe
     */
    var discountDescribe: String?,
    /**
     * 优惠记录id
     */
    var discountInfoId: String?,
    /**
     * 优惠标签,可用值:GIFT,EXCHANGE_PURCHASE,EXCITATION_COUPON,EXCITATION_GIFT,EXCITATION_USER
     */
    var discountTag: String?,
    /**
     * ID
     */
    var id: String?,
    /**
     * 是否是条件,可用值:YES,NO
     */
    var isCondition: String?,
    /**
     * 是否是结果,可用值:YES,NO
     */
    var isResults: String?,
    /**
     * 订单明细id
     */
    var orderDetailId: String?,
) : Parcelable