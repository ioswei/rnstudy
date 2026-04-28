package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable

@Serializable
data class CheckMessageForOriginRequest(var verificationCode: String = "") : AuthorizationBaseRequest()