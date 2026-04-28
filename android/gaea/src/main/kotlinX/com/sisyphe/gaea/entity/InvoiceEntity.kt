package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 发票实体
 */
@Serializable
@Parcelize
data class InvoiceEntity(
    /**
     * app发票状态
     * NOT_INVOICE(1, "未开票"),
     * APPLY_INVOICE(2, "已申请开票"),
     * PROCESSING_INVOICE(3, "开票中"),
     * PROCESSED_INVOICE(4, "已开票"),
     * NO_OPEN_INVOICE(5, "不可开票"),
     * CANCEL_INVOICE(6, "已取消");
     * ZERO_AMOUNT_NO_OPEN_INVOICE(7, "金额为0不可开发票");
     */
    var appInvoiceStatusEnum: String? = InvoiceStatus.NOT_INVOICE.name,
    /**
     * 发票状态
     * NORMAL,
     * STAY_OPEN,
     * RED_INVOICE(红冲),
     * CANCEL
     */
    var invoiceStatus: String? = "NORMAL",
    /**
     * 购买方税号
     */
    var buyerTaxpayerId: String? = null,
    /**
     * 购买方名称 (发票抬头)
     */
    var buyerName: String? = null,
    /**
     * 购买方性质;0-企业，1-个人
     */
    var buyerProperty: String = "0",

    var invoiceType: InvoiceTypeEntity = InvoiceTypeEntity(),

    /**
     * 订单编号
     */
    var orderCode: String? = null,
    /**
     * 电子发票收票邮箱
     */
    var buyerRecipientMail: String? = null,
    /**
     * 购买方银行名称
     */
    var buyerBank: String? = "",
    /**
     * 购买方银行账号
     */
    var buyerAccount: String? = "",
    /**
     * 购买方地址
     */
    var buyerAddress: String? = "",
    /**
     * 购买方电话
     */
    var buyerTel: String? = "",
    /**
     * 电子发票收票手机号
     */
    var buyerRecipientPhone: String? = "",
    /**
     * 票据编码
     */
    var code: String? = "",
    /**
     * 是否折叠选填内容
     */
    var isFold: Boolean? = true,

    /**
     * 合计税额
     */
    var totalTaxAmount: Double = 0.0,

    var includeTaxAmount: Double = 0.0,

    var infoDTOList: MutableList<InfoDTOEntity> = mutableListOf(),
    /**
     *是否可以取消开票
     */
    var hasCancelInvoice: Boolean = false,
    /**
     *是否可以换开发票
     */
    var hasReplaceInvoice: Boolean = false,
    /**
     *存在开票中的负数发票申请单时的提示文案（不为空值就跑马灯展示）
     */
    var hasReadInvoiceIngShowText: String = "",

    /**
     * APP发票类型编码(A-电子普通发票, B-电子专用发票)
     */
    var appInvoiceTypeCode: String? = null,

    /**
     * APP可开票类型列表
     */
    var appInvoiceTypeList: MutableList<InvoiceTypeEntity> = mutableListOf(),

    /**
     * APP发票类型
     */
    var appInvoiceType: InvoiceTypeEntity? = null,

    ) : Parcelable {

    @Serializable
    @Parcelize
    data class InfoDTOEntity(
        var invoiceCode: String = "",
        var invoiceFileUrl: String = "",
        var invoiceImageUrl: String = "",
        var invoiceNum: String = "",
    ) : Parcelable


    /**
     * APP可开票类型列表
     */
    @Serializable
    @Parcelize
    data class InvoiceTypeEntity(
        /**
         * APP发票类型编码(A-电子普通发票, B-电子专用发票)
         */
        var code: String = "",
        /**
         * APP发票类型名称
         */
        var name: String = "",
    ) : Parcelable

    enum class InvoiceStatus(val describe: String) {
        NOT_INVOICE("未开票"),
        APPLY_INVOICE("已申请开票"),
        PROCESSING_INVOICE("开票中"),
        PROCESSED_INVOICE("已开票"),
        NO_OPEN_INVOICE("不可开票"),
        CANCEL_INVOICE("已取消"),
        ZERO_AMOUNT_NO_OPEN_INVOICE("可开票金额为0，不可开具发票")
    }
}

