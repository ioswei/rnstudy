package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

@Serializable
class ApplyAfterSalePackageRequest(var reason: String, var orderCode: String?, var details: MutableList<AfterSaleProductBean>) {

    @Serializable
    data class AfterSaleProductBean(
        var deliverStatus: String = "WAIT_DELIVER",
        var quantity: Int,
        var refundAmount: Double,
        var skuCode: String?,
        var orderDetailId: String?
    )
}