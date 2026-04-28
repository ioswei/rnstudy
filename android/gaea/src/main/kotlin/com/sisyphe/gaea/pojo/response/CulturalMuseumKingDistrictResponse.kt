package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse

@kotlinx.serialization.Serializable
data class CulturalMuseumKingDistrictResponse(var data: MutableList<KingDistrictEntity> = mutableListOf()) :
    SuperResponse() {

    @kotlinx.serialization.Serializable
    data class KingDistrictEntity(
        /**
         * 图片链接
         */
        var iconUrl: String = "",
        /**
         * 自增id
         */
        var id: Int = 0,
        /**
         * 跳转类型
         */
        var linkType: String = "",
        /**
         * 展示名称
         */
        var showName: String = "",
        /**
         * 跳转页面名称
         */
        var skipName: String = "",
        /**
         * 跳转值
         */
        var skipValue: String = "",
        /**
         * 序号
         */
        var sort: Int = 0,
        /**
         * 跳转子类型
         */
        var subSkipType: String = "",
        /**
         * 跳转值子参数
         */
        var subSkipValue: String = "",
    )
}