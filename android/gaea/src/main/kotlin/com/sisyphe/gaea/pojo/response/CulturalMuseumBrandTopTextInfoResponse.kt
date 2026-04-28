package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse

@kotlinx.serialization.Serializable
data class CulturalMuseumBrandTopTextInfoResponse(var data: TextInfoEntity) :
    SuperResponse() {

    @kotlinx.serialization.Serializable
    data class TextInfoEntity(
        /**
         * 统计说明
         */
        var description: String = "",
        /**
         * 榜单名称
         */
        var name: String = "",
        /**
         * 数量
         */
        var top: Int = 0,
    )
}