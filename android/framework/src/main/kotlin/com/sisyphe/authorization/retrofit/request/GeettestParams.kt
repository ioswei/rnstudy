package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable

@Serializable
data class GeettestParams(
    var app: String = "ANDROID",
    var challenge: String = "",
    var clientType: String = "App",
    var scene: String = "",
    var seccode: String = "",
    var validate: String = ""
)