package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class SendMessageRequest(
    var codeType: String = "",
    var phone: String = "",
    var phoneAreaCode: String = "",

    /**
     * 用于本地显示
     */
    @Transient
    var phoneAreaCodeForShow: String = "",
    var validateTwiceRequest: GeettestParams? = null
) : AuthorizationBaseRequest()