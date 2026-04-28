package com.sisyphe.authorization.core

import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.request.*
import org.json.JSONObject

/* 请求转换扩展 */

internal fun OneKeyLoginRequest.convert() = JSONObject().apply {
    put("authCode", authCode)
    put("processId", processId)
    put("token", token)
    put("xxfAppId", Authorization.appId)
}.toString()

internal fun BaseRequest.convert() = JSONObject().apply {
    put("xxfAppId", Authorization.appId)
}.toString()

internal fun UnBindThirdPartRequest.convert() = JSONObject().apply {
    put("thirdPartType", thirdPartType)
}.toString()

internal fun ThirdPartBindRequest.convert() = JSONObject().apply {
    put("code", thirdPartCode)
    put("state", thirdPartState)
    put("xxfAppId", Authorization.appId)
}.toString()

internal fun SmsBindRequest.convert() = JSONObject().apply {
    put("phone", phone)
    put("phoneAreaCode", phoneAreaCode)
    put("verificationCode", smsCode)
    put("relCode", thirdPartCode)
    put("xxfAppId", Authorization.appId)
}.toString()

internal fun GeettestParamsRequest.convert() = JSONObject().apply {
    put("app", app)
    put("clientType", clientType)
    put("scene", scene)
}.toString()