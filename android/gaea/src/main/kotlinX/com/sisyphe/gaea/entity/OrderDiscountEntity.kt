package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 售后订单商品优惠信息
 */
@Serializable
@Parcelize
data class OrderDiscountEntity(
    /**
     * 活动code
     */
    var discountId: String = "",
    /**
     * 优惠明细
     */
    var discountDetails: MutableList<OrderDiscountDetailEntity> = mutableListOf()
) : Parcelable