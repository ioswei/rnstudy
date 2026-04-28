package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 提交订单
 */
@Serializable
data class CommitOrderRequest(
    /**
     * 阅读计划唯一编码
     */
    var readingPlanCode: String? = null,

    var orderInvoiceApplyDTO: OrderInvoice? = null

) : ConfirmOrderMoneyRequest() {

    @Serializable
    data class OrderInvoice(
        /**
         * 税号
         */
        var dutyParagraph: String? = null,
        /**
         * 发票内容
         */
        var invoiceContent: String? = null,
        /**
         * 抬头名称
         */
        var invoiceTitleName: String? = null,
        /**
         * 抬头类型 PERSONAL | ENTERPRISE
         */
        var invoiceTitleType: String? = null,
        /**
         * 用户邮箱
         */
        var userEmail: String? = null,
    )
}