package com.sisyphe.framework.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.toolkit.webToLink
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import org.json.JSONObject

/**
 * 跳转
 */
@JsRegister
class ToLink : JsApi() {

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val jsonObject = JSONObject(jsCallParam.paramStr.urlDecode())
        webToLink(jsonObject)
        jsCallParam.mCallback.callback(webView, null)
    }

}