package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable

@Serializable
data class ModifyUserInfoRequest(
    var avatarUrl: String? = null,
    var nickName: String = "",
    var birthDate: String? = null,
    var gender: String? = null,
    var name: String? = null,
    var cityCode: String? = null,
    var cityName: String? = null,
) : AuthorizationBaseRequest()