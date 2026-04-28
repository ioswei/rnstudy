package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable

@Serializable
data class ModifyPhoneRequest(
    var phoneAreaCode: String = "",
    var phone: String = "",
    var verificationCode: String = "",
) : AuthorizationBaseRequest()