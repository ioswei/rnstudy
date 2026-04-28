package com.sisyphe.authorization.core

import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.GenderCode
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.authorization.ThirdPartCode
import com.sisyphe.authorization.response.*
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

/* 响应转换扩展 */

internal fun String?.baseConvert(): BaseResponse {
    return if (null != this) {
        BaseResponse(JSONObject(this).optString("code"), JSONObject(this).optString("message"))
    } else {
        BaseResponse("null", "null")
    }
}

private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

internal fun String.convert(): UserInfoResponse {
    val userInfo = UserInfoResponse()
    JSONObject(this).optJSONObject("data")?.apply {
        userInfo.id = optString("id")
        userInfo.userCode = optString("userCode")
        userInfo.cardCode = optString("cardCode")
        userInfo.avatarUrl = optString("avatarUrl")
        userInfo.nickName = optString("nickName")
        optJSONObject("accountResponse")?.apply {
            userInfo.cityCode = optString("cityCode")
            userInfo.cityName = optString("cityName")
            userInfo.phone = optString("phone")
            userInfo.name = optString("name")
            userInfo.gender = optString("gender").let {
                when (it) {
                    GenderCode.MALE.name -> GenderCode.MALE
                    GenderCode.FEMALE.name -> GenderCode.FEMALE
                    GenderCode.UNKNOWN.name -> GenderCode.UNKNOWN
                    else -> GenderCode.UNKNOWN
                }
            }
            userInfo.phoneAreaCode = optString("phoneAreaCode").let {
                when (it) {
                    PhoneAreaCode.MAINLAND.code -> PhoneAreaCode.MAINLAND
                    PhoneAreaCode.HK.code -> PhoneAreaCode.HK
                    PhoneAreaCode.MACAO.code -> PhoneAreaCode.MACAO
                    PhoneAreaCode.TAIWAN.code -> PhoneAreaCode.TAIWAN
                    else -> PhoneAreaCode.MAINLAND
                }
            }
            userInfo.realNameAuth = optString("realNameAuth").let {
                when (it) {
                    "YES" -> true
                    "NO" -> false
                    else -> false
                }
            }
            val birthday = optString("birthDate")
            try {
                userInfo.birthDate = sdf.parse(birthday)
            } catch (e: Exception) {
                userInfo.birthDate = null
            }
            userInfo.hasPassword = optString("passwordState").let {
                when (it) {
                    "UNSET" -> false
                    else -> true
                }
            }
            userInfo.hasThirdPart = false
        }

        val thirdPartList = try {
            getJSONArray("accountThirdPartRelResponses")
        } catch (e: Exception) {
            null
        }
        thirdPartList?.apply {
            for (i in 0 until this.length()) {
                userInfo.thirdPartList.add(UserInfoResponse.ThirdPartInfo(ThirdPartCode.getType(this.getJSONObject(i).optString("thirdPartType"))))
            }
        }
    }
    Authorization.userInfo = userInfo
    return userInfo
}

internal fun String.userLoginInfoConvert(): UserLoginInfoResponse {
    val userInfo = UserLoginInfoResponse()
    JSONObject(this).getJSONObject("data").apply {
        val data = UserLoginInfoResponse.Data()
        data.isFirstLogin = this.optBoolean("isFirstLogin")
        data.lastTime = this.optString("lastTime")
        userInfo.data = data
    }
//    Authorization.userLoginInfo = userInfo
    return userInfo
}

internal fun String.thirdPartInfoConvert(): ThirdPartInfoResponse {
    val thirdPartInfo = ThirdPartInfoResponse()
    JSONObject(this).getJSONObject("data").apply {
        thirdPartInfo.appId = optString("appId")
        thirdPartInfo.state = optString("state")
        thirdPartInfo.scope = optString("scope")
    }
    return thirdPartInfo
}

internal fun String.oneKeyInfoConvert(): OneKeyInfoResponse {
    val oneKeyInfo = OneKeyInfoResponse()
    JSONObject(this).getJSONObject("data").apply {
        oneKeyInfo.appId = optString("appId")
        oneKeyInfo.enabled = optBoolean("enabled")
    }
    return oneKeyInfo
}


internal fun String.geettestParamsInfoConvert(): GeettestParamsResponse {
    val paramsInfo = GeettestParamsResponse()
    JSONObject(this).getJSONObject("data").apply {
        paramsInfo.challenge = optString("challenge")
        paramsInfo.gt = optString("gt")
        paramsInfo.new_captcha = optBoolean("new_captcha")
        paramsInfo.riskType = optString("riskType")
        paramsInfo.success = optInt("success")
    }
    return paramsInfo
}