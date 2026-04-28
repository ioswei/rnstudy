package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class DataAnalysisConfigResponse(var data: DataAnalysisConfig = DataAnalysisConfig()) : SuperResponse() {

    @Serializable
    @Parcelize
    data class DataAnalysisConfig(
        /**
         * 总开关
         */
//        var enable: Boolean = true,
        /**
         * 两次数据发送的最小时间间隔,单位毫秒
         */
        var flushInterval: Int = 20000,
        /**
         * 本地缓存日志的最大条目数
         */
        var flushBulkSize: Int = 100,
    ) : Parcelable
}