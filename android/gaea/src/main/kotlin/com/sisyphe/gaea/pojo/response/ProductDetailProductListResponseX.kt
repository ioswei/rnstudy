package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ProductDetailProductListResponseX(var `data`: MutableList<GoodsEntity>? = mutableListOf()) : SuperResponse()