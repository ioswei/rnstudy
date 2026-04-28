package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 订单发货详情信息
 */
@Serializable
@Parcelize
class AppOrderDeliveryDetailsEntity(
    /**
     * 交货流水
     */
    var detailsRunningWaterDTOS: MutableList<DeliveryDetailsRunningWaterEntity> = mutableListOf(),
    /**
     * 配货单号 -> 可用于匹配物流信息 distributionCode 出货单号
     */
    var distributionCode: String = "",
    /**
     * 包裹内商品详情
     */
    var orderLogisticsDetailDTOS: MutableList<OrderLogisticsDetailEntity> = mutableListOf(),
    /**
     * 物流运单号
     */
    var packageInfoNo: String = "",
    /**
     * 物流状态描述
     */
    var deliveryTypeDesc: String = "",
    /**
     * 场景 3=下单信息+发货信息+物流信息、2=下单信息+发货信息 1=下单信息 备注：有物流信息就是场景3
     */
    var scenario: Int = 0,

    /**
     * 出货订单商品明细
     */
    var orderDetailV2DTOList: MutableList<OrderProductEntity> = mutableListOf(),

    /**
     * 物流包裹跟踪信息
     */
    var orderLogisticsEntity: LogisticsEntity? = null,
    /**
     * 包裹内总发货数量
     */
    var deliverTotalAmount: Int = 0,

    /**
     * 是否改签,可用值:YES,NO
     */
    var isChange:String = "",
) : Parcelable