package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable

@Serializable
data class ModifyPasswordRequest(
    var password: String = "",
    var verificationCode: String = "",
) : AuthorizationBaseRequest()