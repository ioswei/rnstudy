package com.sisyphe.gaea.pojo.order.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class OrderLimitResponse(var data: Data = Data()) : SuperResponse() {

    @Serializable
    data class Data(
        /**
         * 下单区域限制文案
         */
        var content: String = "",
        /**
         * 是否限制下单 true 限制； false 不限制
         */
        var isExist: Boolean = false
    )
}