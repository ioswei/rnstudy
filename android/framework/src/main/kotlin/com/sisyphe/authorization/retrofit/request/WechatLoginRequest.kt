package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable

@Serializable
data class WechatLoginRequest(
    var code: String,
    var state: String,
) : AuthorizationBaseRequest()