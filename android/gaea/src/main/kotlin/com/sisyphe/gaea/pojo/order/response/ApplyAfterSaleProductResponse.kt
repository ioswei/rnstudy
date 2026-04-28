package com.sisyphe.gaea.pojo.order.response

import com.sisyphe.gaea.entity.OrderDiscountEntity
import com.sisyphe.gaea.entity.OrderProductEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ApplyAfterSaleProductResponse(var `data`: Data) : SuperResponse() {

    @Serializable
    data class Data(
        var detailList: MutableList<OrderProductEntity> = mutableListOf(),
        var discountList: MutableList<OrderDiscountEntity> = mutableListOf()
    )
}