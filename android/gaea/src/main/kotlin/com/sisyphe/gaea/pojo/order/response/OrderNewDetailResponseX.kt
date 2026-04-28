package com.sisyphe.gaea.pojo.order.response

import com.sisyphe.gaea.entity.OrderEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class OrderNewDetailResponseX(var `data`: OrderEntity? = null) : SuperResponse()