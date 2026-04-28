package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

@Serializable
data class SubmitPostBackInfoRequest(var afterSaleOrderCode: String?, var logisticsCompanyCode: String?, var packageInfoNo: String)