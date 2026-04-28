package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse

@kotlinx.serialization.Serializable
data class BrandHomeThemeConfigResponse(var data: MutableList<BrandHomeThemeConfigEntity> = mutableListOf()) :
    SuperResponse() {

    @kotlinx.serialization.Serializable
    data class BrandHomeThemeConfigEntity(
        /**
         * 主题code
         */
        var subjectCode: String = "",
        /**
         * 	主题名称
         */
        var subjectName: String = "",
    )
}