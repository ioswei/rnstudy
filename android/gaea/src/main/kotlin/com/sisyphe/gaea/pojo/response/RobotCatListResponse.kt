package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 客服机器人购物车查询响应体
 */
@Serializable
data class RobotCatListResponse(var `data`: MutableList<ProductBean>?) : SuperResponse()