package com.sisyphe.gaea.pojo.order.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import com.sisyphe.gaea.entity.GoodsEntity
import kotlinx.serialization.Serializable

@Serializable
data class RecommendProductResponse(val data: PageEntity<GoodsEntity> = PageEntity()) : SuperResponse()
