package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CheckUpdateResponseX(var data: DataBean = DataBean()) : SuperResponse() {

    @Serializable
    data class DataBean(
        var versionNo: String = "",
        var title: String = "",
        var versionExplain: String = "",
        /**
         * 更新平台（1 iOS； 2 Android； 3 All）
         */
        var platform: Int = 3,
        var downloadUrl: String = "",
        /**
         * 更新类型（1 提醒更新； 2 不提醒更新； 3 强制更新）
         */
        var updateStrategy: Int = 2,
        var innerVersionNo: Int = 0,
    )
}
