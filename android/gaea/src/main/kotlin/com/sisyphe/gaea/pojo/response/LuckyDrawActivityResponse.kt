package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 积分活动
 */
@Serializable
data class LuckyDrawActivityResponse(var data: MutableList<DataBean> = mutableListOf()) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         *id
         */
        var id: String = "",

        /**
         * 图片地址
         */
        var imgUrl: String = "",
        /**
         * 活动名称
         */
        var name: String = ""
    )
}