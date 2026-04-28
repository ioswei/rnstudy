package com.sisyphe.mobile.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.poseidon.Poseidon
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.callback.ErrorCode
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.json.JSONObject
import java.net.URLDecoder
import kotlin.reflect.typeOf


@JsRegister
class GetStorage: JsApi() {
    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val jsonObject = JSONObject(jsCallParam.paramStr.urlDecode())
        val key = jsonObject.optString("key")
        val type = Poseidon.getString(key+"_type", "")

        if (key.isNullOrEmpty() || type.isNullOrEmpty()) {
            jsCallParam.mCallback.ret = ErrorCode.ERROR_BUSINESS
            jsCallParam.mCallback.errMsg = "key is null or empty"
            jsCallParam.mCallback.callback(webView, null)
            return
        }

        when (type) {
            "String" -> {
                val value = Poseidon.getString(key, "")
                jsCallParam.mCallback.callback(webView, Json.encodeToString(mapOf("data" to value)))
            }
            "Int" -> {
                val value = Poseidon.getInt(key, 0)
                jsCallParam.mCallback.callback(webView, Json.encodeToString(mapOf("data" to value)))
            }
            "Boolean" -> {
                val value = Poseidon.getBoolean(key, false)
                jsCallParam.mCallback.callback(webView, Json.encodeToString(mapOf("data" to value)))
            }
            "Long" -> {
                val value = Poseidon.getLong(key, 0)
                jsCallParam.mCallback.callback(webView, Json.encodeToString(mapOf("data" to value)))
            }
//            "Double" -> {
//                val value = Poseidon.getDouble(key, 0.0)
//                jsCallParam.mCallback.callback(webView, Json.encodeToString(mapOf("data" to value)))
//            }
            "JSONObject" -> {
                val value = Poseidon.getString(key, "")
                jsCallParam.mCallback.callback(webView, Json.encodeToString(mapOf("data" to value)))
            }
            else -> {
                jsCallParam.mCallback.ret = ErrorCode.ERROR_BUSINESS
                jsCallParam.mCallback.errMsg = "value type is not supported"
                jsCallParam.mCallback.callback(webView, null)
                return
            }
        }

    }
}