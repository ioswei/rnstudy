package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.GoodsSimilarityEntity
import kotlinx.serialization.Serializable

@Serializable
data class ProductSimilarityResponse(var data: MutableList<GoodsSimilarityEntity> = mutableListOf()) : SuperResponse()