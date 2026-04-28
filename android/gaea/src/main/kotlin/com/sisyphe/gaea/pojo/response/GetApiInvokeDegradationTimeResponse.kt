package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.toolkit.TimeUtil
import kotlinx.serialization.Serializable

/**
 * 获取API调用降级时间
 */
@Serializable
data class GetApiInvokeDegradationTimeResponse(var data: DataBean? = null) : SuperResponse() {
    @Serializable
    data class DataBean(
        var maxDelay: String = "0",
        var minDelay: String = "0",
        var startTime: String? = null,
        var endTime: String? = null,
    ) {
        fun startTimeMillis(): Long {
            return if (startTime.isNullOrEmpty()) {
                0L
            } else {
                TimeUtil.formatDataToData(startTime, "yyyy-MM-dd HH:mm:ss")
            }
        }
        fun endTimeMillis(): Long {
            return if (endTime.isNullOrEmpty()) {
                0L
            } else {
                TimeUtil.formatDataToData(endTime, "yyyy-MM-dd HH:mm:ss")
            }
        }
    }
}