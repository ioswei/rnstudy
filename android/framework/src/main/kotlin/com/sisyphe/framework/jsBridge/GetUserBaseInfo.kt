package com.sisyphe.framework.jsBridge

import android.view.View
import com.poseidon.Poseidon
import com.sisyphe.authorization.response.UserInfoResponse
import com.sisyphe.framework.Cache
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.serialization.json.Json


/**
 * 获取用户个人信息
 */
class GetUserBaseInfo : JsApi() {
    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val userInfo = Cache.userInfo
        val intactUserInfo = Poseidon.getString(CommonConstant.APP_LOGIN_USER_INFO)
        if (null != userInfo) {
            if (intactUserInfo.isNotEmpty()) {
                jsCallParam.mCallback?.callback(webView, intactUserInfo)
            } else {
                jsCallParam.mCallback?.callback(webView, Json.encodeToString(UserInfoResponse.serializer(), userInfo))
            }
        } else {
            jsCallParam.mCallback?.callback(webView, null)
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}