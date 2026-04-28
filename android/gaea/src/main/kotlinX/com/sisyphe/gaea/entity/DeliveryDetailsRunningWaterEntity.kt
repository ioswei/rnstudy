package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 交货流水
 */
@Serializable
@Parcelize
class DeliveryDetailsRunningWaterEntity(
    /**
     * 内容描述
     */
    var content: String = "",
    /**
     * 交付流程类型
     * CREATE_ORDER=订单创建成功、TASK_CREATE_SUCCESS=任务创建成功、INVALID_ING=作废中、INVALID_SUCCESS_SYSTEM=作废成功、INVALID_SUCCESS_USER=作废成功、INVALID_FAIL=作废失败、
     * STORED=已出库、DELIVERED=已发货、TRANSPORTING=运输中、SIGNED=已签收、RETURN=退件中、RETURN_SIGNED=退件签收、EXCEPTION=异常0
     */
    var deliveryType: String = "",
    /**
     * 物流状态描述
     */
    var deliveryTypeDesc: String = "",
    /**
     * 流程时间
     */
    var time: String = "",

    // local本地字段
    /**
     * 物流追踪状态(用于物流详情列表item显示标题)
     */
    var stateStr: String = "",

    ) : Parcelable