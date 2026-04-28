package com.sisyphe.mobile.jsBridge

import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.event.BookDetailWebViewHeightChangeEvent
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.serialization.Serializable
import org.greenrobot.eventbus.EventBus

@JsRegister
class SetPageHeight : JsApi() {

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val params = jsCallParam.paramStr

        if (params.isNotEmpty()) {
            val setPageHeight = jsonInit().decodeFromString<SetPageHeight>(params)

            webView.mSisWebView.webView.apply {
                layoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, setPageHeight.height)

                EventBus.getDefault().post(BookDetailWebViewHeightChangeEvent(height = setPageHeight.height.toFloat(), webView = this))
            }
        }

        jsCallParam.mCallback?.callback(webView, null)
    }

    @Serializable
    private data class SetPageHeight(
        val height: Int = 0
    )
}