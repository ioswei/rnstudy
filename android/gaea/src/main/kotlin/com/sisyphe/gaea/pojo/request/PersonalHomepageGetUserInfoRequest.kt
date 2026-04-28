package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class PersonalHomepageGetUserInfoRequest(var userCode: String? = null)