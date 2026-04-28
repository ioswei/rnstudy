package com.sisyphe.framework.jsBridge

import android.view.View
import android.view.WindowManager
import com.js.register.annotation.JsRegister
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * 开启关闭禁止截屏
 */
@JsRegister
class UserCaptureScreen : JsApi() {
    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        if (!jsCallParam.paramStr.isNullOrEmpty()) {
            try {
                val jsonObject = JSONObject(jsCallParam.paramStr.urlDecode())
                val data = jsonObject.optString("data")
                CoroutineScope(Dispatchers.IO).launch {
                    withContext(Dispatchers.Main) {
                        if (data == "on") {
                            webView.mActivity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        } else {
                            webView.mActivity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        }
                        jsCallParam.finish(webView, funcName = "onUserCaptureScreen")
                    }
                }
            } catch (e: Exception) {
                jsCallParam.fail(webView)
            }
        } else {
            jsCallParam.fail(webView)
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}