package com.sisyphe.gaea.pojo.order.request

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.InvoiceEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class CreateIntegralOrderRequest(
    val integralInfoList: ArrayList<IntegralInfo> = arrayListOf(),
    var memo: String? = null,
    var orderConsigneeInfo: OrderConsigneeInfo? = null,
    var orderInvoiceApplyDTO: OrderInvoiceApplyDTO? = null,

    @Transient
    var invoiceEntity: InvoiceEntity? = null
) {

    @Serializable
    @Parcelize
    data class IntegralInfo(
        val number: Int,
        val productCode: String,
        val productType: String,
        val ruleId: Long? = null,
    ) : Parcelable

    @Serializable
    data class OrderConsigneeInfo(
        val addressDetail: String,
        val cityCode: Int,
        val cityName: String,
        val consignee: String,
        val consigneePhone: String,
        val consigneePhoneAreaCode: String,
        val districtCode: Int,
        val districtName: String,
        val lat: String,
        val lng: String,
        val provinceCode: Int,
        val provinceName: String,
    )

    @Serializable
    data class OrderInvoiceApplyDTO(
        val dutyParagraph: String? = null,
        val invoiceContent: String? = null,
        val invoiceTitleName: String? = null,
        val invoiceTitleType: String? = null,
        val memo: String? = null,
        val orderCode: String? = null,
        val userEmail: String? = null,
    ) {

        @Serializable
        data class InvoiceTitleType(
            val code: String? = null,
            val name: String? = null,
        )
    }
}

@Serializable
data class CreateIntegralOrderResponse(
    val data: CreateIntegralOrderEntity? = null
) : SuperResponse() {

    @Serializable
    data class CreateIntegralOrderEntity(
        val freightAmount: Double = 0.0,
        val freightDiscountAmount: Double = 0.0,
        val orderCode: String = "",
        val orderStatus: Int = 0,
        val payRemainingTime: Long = 0L,
        val productDiscountAmount: Double = 0.0,
        val totalAmount: Double = 0.0,
        val tradeAmount: Double = 0.0,
    )
}

@Serializable
data class IntegralOrderCalculateResponse(
    val data: IntegralOrderCalculateEntity = IntegralOrderCalculateEntity()
) : SuperResponse() {

    @Serializable
    data class IntegralOrderCalculateEntity(
        val consumeIntegralAmount: Double = 0.0,
        val freightAmount: Double = 0.0,
        val freightDiscountAmount: Double = 0.0,
        val integralProductInfos: List<IntegralInfo> = arrayListOf(),
        val totalAmount: String = "",
        val tradeAmount: Double = 0.0,
    ) {

        @Serializable
        @Parcelize
        data class IntegralInfo(
            val needValue: Double? = 0.0,
            val number: Int = 0,
            val productCode: String = "",
            val productImg: String = "",
            val productType: String = "",
            val productName: String = "",
            val ruleId: Long? = 0,
        ) : Parcelable
    }
}