package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse

/**
 * 文创馆-重点推荐
 */
@kotlinx.serialization.Serializable
data class CulturalMuseumImportantResponse(var data: MutableList<GoodsEntity> = mutableListOf()) :
    SuperResponse()