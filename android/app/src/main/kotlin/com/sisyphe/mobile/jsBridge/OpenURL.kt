package com.sisyphe.mobile.jsBridge

import android.content.Intent
import android.net.Uri
import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import org.json.JSONObject
import java.net.URLDecoder

@JsRegister
class OpenURL: JsApi() {

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val jsonObject = JSONObject(jsCallParam.paramStr.urlDecode())

        //从jsonObject读取url，在外部浏览器中打开
        val url = jsonObject.getString("url")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        webView.context.startActivity(intent)
        jsCallParam.mCallback.callback(webView, null)
    }

}