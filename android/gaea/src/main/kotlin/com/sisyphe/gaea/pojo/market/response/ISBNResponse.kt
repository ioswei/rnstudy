package com.sisyphe.gaea.pojo.market.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ISBNResponse(var data: MutableList<GoodsEntity> = mutableListOf()) : SuperResponse()