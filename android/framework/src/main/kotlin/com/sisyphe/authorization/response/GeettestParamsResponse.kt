package com.sisyphe.authorization.response

import kotlinx.serialization.Serializable

@Serializable
data class GeettestParamsResponse(
    var challenge: String = "",
    var gt: String = "",
    var new_captcha: Boolean = false,
    var riskType: String = "",
    var success: Int = 0
)