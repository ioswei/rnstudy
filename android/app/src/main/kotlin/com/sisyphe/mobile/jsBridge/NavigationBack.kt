package com.sisyphe.mobile.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.jsBridge.decodeParam
import com.sisyphe.framework.jsBridge.fail
import com.sisyphe.framework.jsBridge.finish
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@JsRegister
class NavigationBack : JsApi() {
    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        CoroutineScope(Dispatchers.IO).launch {
            jsCallParam.decodeParam(webView)?.let { jsonObject ->
                val status = jsonObject.optString("status")
                if (webView.mActivity is com.sisyphe.mobile.view.ActivityWebActivity) {
                    (webView.mActivity as com.sisyphe.mobile.view.ActivityWebActivity).canBack = status == "on"
                    jsCallParam.finish(webView)
                } else {
                    jsCallParam.fail(webView)
                }
            }
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}