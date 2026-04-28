package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable

@Serializable
data class CheckPhoneFormatRequest(var phoneAreaCode: String, var phone: String) : AuthorizationBaseRequest()