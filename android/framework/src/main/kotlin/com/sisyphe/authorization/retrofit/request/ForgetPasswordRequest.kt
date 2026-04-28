package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable

@Serializable
data class ForgetPasswordRequest(
    var password: String,
    var token: String,
    ) : AuthorizationBaseRequest()