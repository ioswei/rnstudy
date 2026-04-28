package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 售后订单商品优惠明细信息
 */
@Serializable
@Parcelize
data class OrderDiscountDetailEntity(
    /**
     * 订单明细id
     */
    var orderDetailId: String? = "",
) : Parcelable