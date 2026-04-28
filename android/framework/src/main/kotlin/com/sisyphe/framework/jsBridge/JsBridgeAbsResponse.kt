package com.sisyphe.framework.jsBridge

import kotlinx.serialization.Serializable

/**
 * JsBridge web 入参基类
 */
@Serializable
open class JsBridgeAbsResponse(val version: String = "")

/**
 * JsBridge web 出参基类
 */
@Serializable
open class JsBridgeAbsRequest<T>(val data: T? = null)
