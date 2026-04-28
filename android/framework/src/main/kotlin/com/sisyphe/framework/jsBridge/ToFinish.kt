package com.sisyphe.framework.jsBridge

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam

class ToFinish : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        if (webView.context is AppCompatActivity) {
            webView.context.finish()
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}