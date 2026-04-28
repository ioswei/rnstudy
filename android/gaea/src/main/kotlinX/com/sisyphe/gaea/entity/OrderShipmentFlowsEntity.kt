package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 出货详细信息流
 */
@Serializable
@Parcelize
class OrderShipmentFlowsEntity(
    /**
     * 出货流创建时间
     */
    var createTime: String = "",
    /**
     * 出货任务状态
     * TASK_CREATE_SUCCESS(1, "任务创建成功", "仓库已接单，商品正在准备中"),
     * STORED(2, "已出库", "商品已出库，包裹正在等待揽收"),
     * INVALID_ING(3, "作废中", "正在为您拦截商品发货"),
     * INVALID_SUCCESS(4, "作废成功", "已为您拦截商品出库，正在取消订单"),
     * INVALID_FAIL(5, "作废失败", "仓库正在拣货，暂无法取消订单")
     */
    var deliveryTaskStatus: String = "",
    /**
     * 出货任务状态信息
     */
    var deliveryTaskStatusInfo: String = "",
    /**
     * 出货信息ID
     */
    var shipmentInfoId: String = "",
    /**
     * 订单ID
     */
    var orderId: String = "",
) : Parcelable