package com.shield

import kotlinx.serialization.Serializable

@Serializable
data class Salt(
    val appId: String,
    val appSecret: String,
    val timestamp: String,
    val nonce: String,
    var params: String,
    var salt: String,
)