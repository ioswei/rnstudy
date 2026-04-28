package com.sisyphe.mobile.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.poseidon.Poseidon
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.callback.ErrorCode
import com.sisyphe.webview.api.param.JsCallParam
import org.json.JSONObject
import java.net.URLDecoder

@JsRegister
class SetStorage: JsApi() {
    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val jsonObject = JSONObject(jsCallParam.paramStr.urlDecode())
        val key = jsonObject.optString("key")

        if (key.isNullOrEmpty()) {
            jsCallParam.mCallback.ret = ErrorCode.ERROR_BUSINESS
            jsCallParam.mCallback.errMsg = "key is null or empty"
            jsCallParam.mCallback.callback(webView, null)
            return
        }

        when (val value = jsonObject.opt("value")) {
            null -> {
                jsCallParam.mCallback.ret = ErrorCode.ERROR_BUSINESS
                jsCallParam.mCallback.errMsg = "value is null"
                jsCallParam.mCallback.callback(webView, null)
                return
            }
            is String -> {
                Poseidon.putString(key+"_type", "String")
                Poseidon.putString(key, value)
            }
            is Int -> {
                Poseidon.putString(key+"_type", "Int")
                Poseidon.putInt(key, value)
            }
            is Boolean -> {
                Poseidon.putString(key+"_type", "Boolean")
                Poseidon.putBoolean(key, value)
            }
            is Long -> {
                Poseidon.putString(key+"_type", "Long")
                Poseidon.putLong(key, value)
            }
            is JSONObject -> {
                Poseidon.putString(key+"_type", "JSONObject")
                Poseidon.putString(key, value.toString())
            }
            else -> {
                jsCallParam.mCallback.ret = ErrorCode.ERROR_BUSINESS
                jsCallParam.mCallback.errMsg = "value type is not supported"
                jsCallParam.mCallback.callback(webView, null)
                return
            }
        }

        jsCallParam.mCallback.callback(webView, null)
    }
}
