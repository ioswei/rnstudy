package com.sisyphe.gaea.entity

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 获取明天见
 */
@Serializable
data class ContentTomorrowEntityResponse(var data: ContentTomorrowEntity = ContentTomorrowEntity()) : SuperResponse() {

    @Serializable
    data class ContentTomorrowEntity(
        /**
         *
         * 今年已过去的百分比
         */
        var yearPassedPercentage: String = "",
        /**
         * 类今天是今年的第几天
         */
        var dayOfYear: Int = 0,
    )
}