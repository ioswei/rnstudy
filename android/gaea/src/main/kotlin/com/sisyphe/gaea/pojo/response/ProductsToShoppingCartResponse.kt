package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.shoppingcart.ShoppingCartEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 购物车商品列表响应体
 */
@Serializable
data class ProductsToShoppingCartResponse(val data: ShoppingCartEntity?) : SuperResponse()