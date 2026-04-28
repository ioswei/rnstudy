package com.sisyphe.framework.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.toast
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@JsRegister
class ShowToast : JsApi(), CoroutineScope by MainScope() {

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val params = jsCallParam.paramStr

        if (params.isNotEmpty()) {
            val showToastMessage = jsonInit().decodeFromString<ShowToastMessage>(params)
            webView.context.toast(showToastMessage.message)
        }

        launch {
            delay(1500)
            withContext(Dispatchers.Main) {
                jsCallParam.mCallback.callback(webView, null)
            }
        }
    }

    @Serializable
    private data class ShowToastMessage(
        val message: String = ""
    )
}