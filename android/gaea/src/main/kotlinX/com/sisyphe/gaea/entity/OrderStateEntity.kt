package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 订单状态
 */
@Serializable
@Parcelize
data class OrderStateEntity(
    /**
     *          AFTER_SALE_APPLY:提交申请
     *          CUSTOMER_SERVICE_AUDIT:客服审核
     *          GOODS_SENT_BACK:寄回商品
     *          CONFIRM_RETURN_GOODS:确认寄回
     *          AFTER_SALE_SUCCESS:售后成功
     *          AFTER_SALE_FAILED:售后失败
     *          AFTER_SALE_CANCEL:售后取消
     */
    var node: String? = "",
    /**
     * 节点状态
     *          0:未开始
     *          1:已完成
     *          2:当前节点
     *          3:异常节点
     */
    var state: String? = "",
) : Parcelable
