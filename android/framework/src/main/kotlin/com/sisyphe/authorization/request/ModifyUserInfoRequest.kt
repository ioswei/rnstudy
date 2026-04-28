package com.sisyphe.authorization.request

/**
 * 修改用户信息
 */
data class ModifyUserInfoRequest(
    val xxfAppId: String,
    val avatar: String? = null,
    val nickname: String? = null,
    val birthDate: String? = null,
    val gender: String? = null,
    val name: String? = null,
    val cityCode: String? = null,
    val cityName: String? = null
)