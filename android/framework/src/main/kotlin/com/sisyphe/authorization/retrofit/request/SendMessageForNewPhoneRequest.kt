package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class SendMessageForNewPhoneRequest(
    var phoneAreaCode: String = "",
    var phone: String = "",
    var sign: String = "",

    @Transient
    var phoneAreaCodeForShow: String = ""
)