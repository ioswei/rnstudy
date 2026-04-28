package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 交货流水
 */
@Serializable
@Parcelize
class OrderLogisticsDetailEntity(
    /**
     * 业务明细id 订单明细id或者售后单明细id
     */
    var businessDetailId: String = "",
    /**
     * 发货数量
     */
    var deliverAmount: Int = 0,

    ) : Parcelable