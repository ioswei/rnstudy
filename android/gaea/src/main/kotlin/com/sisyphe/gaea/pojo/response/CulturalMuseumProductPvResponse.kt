package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 文创馆-重点推荐获取商品 PV
 */
@Serializable
data class CulturalMuseumProductPvResponse(var data: CulturalMuseumProductPv) :
    SuperResponse() {
    @Serializable
    data class CulturalMuseumProductPv(
        var pv: Long = 0L,
        var spuCode: String = "",
    )
}

