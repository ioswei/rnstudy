package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

@Serializable
data class AddShoppingCartRequest(var cartRequest: MutableList<ShoppingCartBean>) {

    @Serializable
    data class ShoppingCartBean(var quantity: Int, var skuId: String, var skuProperty: String, var spuId: String)
}