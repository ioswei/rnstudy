package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

@Serializable
data class ApplyAfterSaleReversedRequest(
    var orderCode: String = "",
    var afterSaleDetailList: MutableList<AfterSaleProductBean> = mutableListOf()
) {

    @Serializable
    data class AfterSaleProductBean(
        var quantity: Int,
        var orderDetailId: String?
    )
}