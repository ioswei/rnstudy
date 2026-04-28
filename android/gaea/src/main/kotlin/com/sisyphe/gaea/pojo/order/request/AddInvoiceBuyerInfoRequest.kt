package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

/**
 * 新增购方信息 （发票中台）
 */
@Serializable
data class AddInvoiceBuyerInfoRequest(
    /**
     * 购买方账号
     */
    val buyerAccount: String? = "",
    /**
     * 购买方地址
     */
    val buyerAddress: String? = "",
    /**
     * 购买方银行
     */
    val buyerBank: String? = "",
    /**
     * 购买方名称（发票抬头）
     */
    val buyerName: String? = "",
    /**
     * 购买方性质;0-企业，1-个人
     */
    val buyerProperty: String = "0",
    /**
     * 电子发票收票邮箱
     */
    val buyerRecipientMail: String? = "",
    /**
     * 电子发票收票手机号
     */
    val buyerRecipientPhone: String? = "",
    /**
     * 购买方税号
     */
    val buyerTaxpayerId: String? = "",
    /**
     * 购买方电话
     */
    val buyerTel: String? = "",
    /**
     * 订单编码
     */
    val orderCode: String? = "",

    /**
     * 发票类型code
     */
    val invoiceTypeCode: String? = "",

    /**
     * APP发票类型编码(A-电子普通发票, B-电子专用发票)
     */
    val appInvoiceTypeCode: String? = "",
)