package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 查询活动对应换购-满赠商品
 */
@Serializable
data class SpuInActivitySessionResponse(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 跳转类型
         */
        var linkType: String? = "",
        /**
         * 跳转页面值
         */
        var skipValue: String? = "",
        /**
         * 商品是否在秒杀活动场次中
         */
        var hasInActivitySession: Boolean? = null,
        /**
         * 展示内容
         */
        var showContent: String? = "",
    )
}