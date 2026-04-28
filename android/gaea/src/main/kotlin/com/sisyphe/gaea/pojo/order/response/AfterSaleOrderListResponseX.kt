package com.sisyphe.gaea.pojo.order.response

import com.sisyphe.gaea.entity.OrderEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class AfterSaleOrderListResponseX(var `data`: PageEntity<OrderEntity> = PageEntity()) : SuperResponse()