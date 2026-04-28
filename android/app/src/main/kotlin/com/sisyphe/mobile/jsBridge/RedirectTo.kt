package com.sisyphe.mobile.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import org.json.JSONObject

@JsRegister
class RedirectTo : JsApi() {
    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val jsonObject = JSONObject(jsCallParam.paramStr.urlDecode())
        val url = jsonObject.getString("url")
        webView.mSisWebView.loadUrl(url)
        jsCallParam.mCallback.callback(webView, null)
    }
}