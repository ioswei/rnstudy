package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 物流追踪明细
 * 包含后端返回的:App下单信息+出货详细信息流+物流包裹跟踪信息
 */
@Serializable
@Parcelize
data class LogisticsTrackEntity(
    /**
     * 创建时间
     */
    var createTime: String? = "",
    /**
     * 包裹状态
     * 物流包裹跟踪信息: DELIVERED=已发货、TRANSPORTING=运输中、SIGNED=已签收、RETURN=退件中、RETURN_SIGNED=退件签收、EXCEPTION=异常
     *
     * 出货详细信息流: TASK_CREATE_SUCCESS(1, "任务创建成功", "仓库已接单，商品正在准备中"),
     * STORED(2, "已出库", "商品已出库，包裹正在等待揽收"),
     * INVALID_ING(3, "作废中", "正在为您拦截商品发货"),
     * INVALID_SUCCESS(4, "作废成功", "已为您拦截商品出库，正在取消订单"),
     * INVALID_FAIL(5, "作废失败", "仓库正在拣货，暂无法取消订单")
     *
     * App下单信息: 已下单
     */
    var logisticsPackageStatusEnum: String = "",
    /**
     * 内容
     */
    var traceContent: String? = "",
    /**
     * 日期、时间
     */
    var traceDateTime: String? = "",
    /**
     * 更新时间
     */
    var updateTime: String? = "",

    // local本地字段
    /**
     * 物流追踪状态(用于物流详情列表item显示标题)
     */
    var stateStr: String = "",
    /**
     * 出货任务状态
     * "已下单"
     * TASK_CREATE_SUCCESS(1, "任务创建成功", "仓库已接单，商品正在准备中"),
     * STORED(2, "已出库", "商品已出库，包裹正在等待揽收"),
     * INVALID_ING(3, "作废中", "正在为您拦截商品发货"),
     * INVALID_SUCCESS(4, "作废成功", "已为您拦截商品出库，正在取消订单"),
     * INVALID_FAIL(5, "作废失败", "仓库正在拣货，暂无法取消订单")
     */
    var deliveryTaskStatus: String = "",
) : Parcelable
