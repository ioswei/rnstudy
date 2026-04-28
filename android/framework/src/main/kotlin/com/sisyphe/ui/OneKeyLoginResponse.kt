package com.sisyphe.ui

data class OneKeyLoginResponse(
    var token: String,
    var authCode: String,
    var processId: String,
)