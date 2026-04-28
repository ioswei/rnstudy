package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

@Serializable
data class ApplyAfterSaleOrderRefundRequest(
    /**
     * 申请退款金额
     */
    var applyReturnAmount: Double = 0.0,
    /**
     * 售后描述
     */
    var description: String = "",
    /**
     * 售后原因
     */
    var reason: String = "",
    /**
     * 售后类型：1仅退款（已收到货） 2.退款（未收到货） 3.仅退款(包裹丢失)
     */
    var receiveStatus: String = "",
    /**
     * 售后原因编码
     */
    var reasonCode: String = "",
    /**
     * 订单编号
     */
    var orderCode: String = "",
    /**
     * 凭证图片url
     */
    var evidenceImageUrls: MutableList<String> = mutableListOf(),
    /**
     * 明细
     */
    var details: MutableList<AfterSaleDetail> = mutableListOf()
) {

    @Serializable
    data class AfterSaleDetail(
        /**
         * 活动编码
         */
        var activityInfoCode: String = "",
        /**
         *可用值:WAIT_DELIVER,COMPLETE_DELIVER
         */
        var deliverStatus: String = "",
        /**
         * 订单明细ID
         */
        var orderDetailId: String = "",
        /**
         * SKU数量
         */
        var quantity: Int = 0,
        /**
         * 单SKU退款金额
         */
        var refundAmount: Double = 0.00,
        /**
         * SKU编码
         */
        var skuCode: String = ""
    )
}