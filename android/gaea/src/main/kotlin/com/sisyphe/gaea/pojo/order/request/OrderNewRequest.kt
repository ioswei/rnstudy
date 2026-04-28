package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

@Serializable
data class OrderNewRequest(var orderCode: String = "")