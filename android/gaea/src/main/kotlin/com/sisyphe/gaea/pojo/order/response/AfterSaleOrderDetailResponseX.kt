package com.sisyphe.gaea.pojo.order.response

import com.sisyphe.gaea.entity.OrderEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class AfterSaleOrderDetailResponseX(var data: OrderEntity) : SuperResponse()