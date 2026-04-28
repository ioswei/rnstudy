package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

/**
 * 申请注销账号撤销申请
 */
@Serializable
data class LogoutAccount2RevokeRequest(
    /**
     *注销原因
     */
    var reason: String,
    /**
     *操作终端
     */
    var xxfAppId: String
)