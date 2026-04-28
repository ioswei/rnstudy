package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 *Created by chm
 *on 2021/1/20
 */
@Serializable
data class IMSdkAppConfigResponse(val data: AppConfigBean = AppConfigBean()) : SuperResponse() {

    @Serializable
    data class AppConfigBean(var sdkAppId: Int = 0, var userSign: String = "")
}