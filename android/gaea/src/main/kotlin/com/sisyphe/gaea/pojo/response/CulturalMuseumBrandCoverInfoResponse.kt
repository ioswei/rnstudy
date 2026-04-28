package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse

@kotlinx.serialization.Serializable
data class CulturalMuseumBrandCoverInfoResponse(var data: BrandCoverInfoEntity) :
    SuperResponse() {

    @kotlinx.serialization.Serializable
    data class BrandCoverInfoEntity(
        /**
         * 图片链接
         */
        var imgUrl: String = "",
    )
}