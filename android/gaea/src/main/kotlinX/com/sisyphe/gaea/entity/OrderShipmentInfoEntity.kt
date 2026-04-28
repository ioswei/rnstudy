package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 订单发货信息
 */
@Serializable
@Parcelize
class OrderShipmentInfoEntity(
    /**
     * 调出站点编码
     */
    var calloutStationCode: String = "",
    /**
     * 调出站点名称
     */
    var calloutStationName: String = "",
    /**
     * 配货单号 -> 可用于匹配物流信息 distributionCode 出货单号
     */
    var distributionCode: String = "",
    /**
     * 出货主表ID
     */
    var id: String = "",
    /**
     * 订单ID
     */
    var orderId: String = "",
    /**
     * 出货详细信息流
     */
    var orderShipmentFlows: MutableList<OrderShipmentFlowsEntity> = mutableListOf(),
    /**
     * 出货商品明细
     */
    var shipmentDetails: MutableList<OrderLogisticsDetailEntity> = mutableListOf(),

    // local本地字段
    /**
     * 订单物流信息 -> App下单信息+出货详细信息流+物流包裹跟踪信息
     */
    var orderLogisticsLocals: MutableList<LogisticsTrackEntity> = mutableListOf(),

    /**
     * 物流包裹跟踪信息
     */
    var orderLogisticsEntity: LogisticsEntity? = null,

    /**
     * 出货订单商品明细
     */
    var orderDetailV2DTOList: MutableList<OrderProductEntity> = mutableListOf(),

    /**
     * 配送方式
     */
    var deliveryMode: DeliveryMode = DeliveryMode.EXPRESS

) : Parcelable

@Serializable
@Parcelize
enum class DeliveryMode : Parcelable {
    /**
     * 快递
     */
    EXPRESS,

    /**
     * 急送
     */
    FAST_EXPRESS,

    /**
     * 门店配送
     */
    SELF_DELIVERY,
}