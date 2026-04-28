package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable

@Serializable
data class MessageLoginRequest(
    var phoneAreaCode: String,
    var phone: String,
    var verificationCode: String,
) : AuthorizationBaseRequest()