package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable

@Serializable
data class PasswordLoginRequest(
    var phoneAreaCode: String,
    var phone: String,
    var plainTextPassword: String,
    var imei: String,
    var validateTwiceRequest: GeettestParams? = null
) : AuthorizationBaseRequest()