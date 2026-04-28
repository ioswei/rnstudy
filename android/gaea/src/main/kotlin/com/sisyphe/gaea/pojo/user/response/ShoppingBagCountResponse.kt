package com.sisyphe.gaea.pojo.user.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 购物车数量
 */
@Serializable
class ShoppingBagCountResponse(var data: Int) : SuperResponse()