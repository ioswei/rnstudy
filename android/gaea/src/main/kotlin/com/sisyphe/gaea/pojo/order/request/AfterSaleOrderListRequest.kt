package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

@Serializable
data class AfterSaleOrderListRequest(
    var afterOderStatus: Int = 0,
    var pageNum: Int = 0,
    var pageSize: Int = 10,
    var sourceOrderCode: String = ""
)