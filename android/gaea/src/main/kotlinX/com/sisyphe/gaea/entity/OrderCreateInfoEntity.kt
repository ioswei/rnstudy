package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * App下单信息
 */
@Serializable
@Parcelize
class OrderCreateInfoEntity(
    /**
     * 订单消息
     */
    var createOrderMessage: String = "",
    /**
     * 创建时间
     */
    var createTime: String = "",
    /**
     * 订单编号
     */
    var orderCode: String = "",
    /**
     * 订单ID
     */
    var orderId: String?
) : Parcelable