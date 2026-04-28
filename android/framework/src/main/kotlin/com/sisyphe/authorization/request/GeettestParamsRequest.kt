package com.sisyphe.authorization.request

/**
 * 产经验证-获取极验初始化信息
 */
internal data class GeettestParamsRequest(var app: String, var clientType: String, var scene: String)