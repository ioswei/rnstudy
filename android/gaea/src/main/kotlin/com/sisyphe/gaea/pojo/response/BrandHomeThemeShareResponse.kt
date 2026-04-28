package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse

@kotlinx.serialization.Serializable
data class BrandHomeThemeShareResponse(var data: BrandHomeShareEntity) :
    SuperResponse() {

    @kotlinx.serialization.Serializable
    data class BrandHomeShareEntity(
        /**
         * 主标题
         */
        var title: String = "",
        /**
         * 	副标题
         */
        var subtitle: String = "",
        /**
         * 分享链接
         */
        var shareUrl: String = "",
        /**
         * 方形图（私信分享确认页）
         */
        var squareImgUrl:String = "",
        /**
         * 长图（私信聊天页）
         */
        var rectangleImgUrl:String = ""
    )
}