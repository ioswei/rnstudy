package com.sisyphe.authorization.request

/**
 * 一键登录
 */
internal data class OneKeyLoginRequest(var authCode: String, var processId: String, var token: String)