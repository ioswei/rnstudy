package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse

@kotlinx.serialization.Serializable
data class BrandHomeHotConfigResponse(var data: MutableList<BrandHomeHotConfigEntity> = mutableListOf()) :
    SuperResponse() {

    @kotlinx.serialization.Serializable
    data class BrandHomeHotConfigEntity(
        /**
         * REAL、WEEK
         */
        var code: BookDetailBrandResponse.BookDetailBrandEntity.RankType = BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL,
        /**
         * 实时趋势、一周趋势
         */
        var label: String = "",
    )
}