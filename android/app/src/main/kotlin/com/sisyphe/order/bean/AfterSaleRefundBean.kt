package com.sisyphe.order.bean

import android.os.Parcelable
import com.sisyphe.gaea.entity.OrderProductEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 退款实体
 */
@Serializable
@Parcelize
data class AfterSaleRefundBean(
    /**
     * 订单商品明细
     */
    var orderDetailV2DTOList: MutableList<OrderProductEntity>? = null
) : Parcelable