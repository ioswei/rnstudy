package com.sisyphe.gaea.pojo.market.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class MarketProductResponse(var data: PageEntity<GoodsEntity> = PageEntity()) : SuperResponse()