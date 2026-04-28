package com.sisyphe.gaea.pojo.order.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ShoppingCartNumberResponse(var data: Int = 0) : SuperResponse()