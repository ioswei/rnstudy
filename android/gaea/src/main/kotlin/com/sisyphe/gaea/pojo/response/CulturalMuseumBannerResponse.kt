package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse

@kotlinx.serialization.Serializable
data class CulturalMuseumBannerResponse(var data: MutableList<BannerEntity> = mutableListOf()) :
    SuperResponse() {

    @kotlinx.serialization.Serializable
    data class BannerEntity(
        /**
         * 图片url
         */
        var imgUrl: String = "",
        /**
         * 自增id
         */
        var id: Int = 0,
        /**
         * 跳转类型
         */
        var linkType: String = "",
        /**
         * 跳转页面名称
         */
        var skipName: String = "",
        /**
         * 跳转值
         */
        var skipValue: String = "",
        /**
         * 跳转子类型
         */
        var subSkipType: String = "",
        /**
         * 跳转值子参数
         */
        var subSkipValue: String = "",
        /**
         * 标题
         */
        var title: String = "",
        /**
         * banner类型,可用值:A,B
         */
        var type: String = "",
        /**
         * 上架时间
         */
        var upTime: String = "",
    )
}