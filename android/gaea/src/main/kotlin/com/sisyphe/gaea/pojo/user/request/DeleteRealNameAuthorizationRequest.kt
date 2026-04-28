package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

@Serializable
data class RealNameAuthorizationRequest(
    /**
     * 证件号码
     */
    var authCode: String,
    /**
     * 认证类型
     */
    var method: RealNameAuthorizationType = RealNameAuthorizationType.DEFAULT,
    /**
     * 认证姓名
     */
    var realName: String,
    /**
     * 二次验证信息
     */
    var validateTwiceRequest: ValidateTwiceRequest? = null,
) : RealNameAuthorizationSuperRequest()

@Serializable
data class ValidateTwiceRequest(
    var app: String = "ANDROID",
    var challenge: String,


    /**
     * 可用值:WEB,H5,APP,UNKNOWN
     */
    var clientType: String = "APP",
    var scene: String,
    var seccode: String,
    var validate: String,
)

enum class RealNameAuthorizationType(var alias: String) {


    DEFAULT(""),

    /**
     * 身份证
     */
    IDENTITY_CARD("身份证"),

    /**
     * 港澳通行证
     */
    INLAND_PASS_CARD("港澳居民来往内地通行证"),

    /**
     * 台胞证
     */
    TAIWAN_CARD("台胞证"),

    /**
     * 护照
     */
    PASSPORT("护照"),
}