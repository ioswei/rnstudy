package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 购物车商品管控
 */
@Serializable
data class ShoppingCartControlStatusRequest(var goodsSkuList: MutableList<String>)