package com.sisyphe.mobile.jsBridge

import android.graphics.Color
import android.view.View
import com.js.register.annotation.JsRegister
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.jsBridge.JsBridgeAbsResponse
import com.sisyphe.framework.jsBridge.fail
import com.sisyphe.framework.jsBridge.finish
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.serialization.Serializable

@JsRegister
class ShowNavigation : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val params = jsCallParam.paramStr
        if (params.isNotEmpty()) {
            val showNavigationResponse = jsonInit().decodeFromString<ShowNavigationResponse>(params)

            if (webView.context is com.sisyphe.mobile.view.ActivityWebActivity) {
                webView.context.systemBarAppearance {
                    systemWindowFits(showNavigationResponse.show)
                    statusBarColor(Color.WHITE)
                    statusBarIconAppearance(SystemBarIconAppearance.BLACK)
                }
            }

            jsCallParam.finish(webView)
        } else {
            jsCallParam.fail(webView)
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

}

@Serializable
internal data class ShowNavigationResponse(
    val topCase: TopCase = TopCase.STATUS,
    val value: Float = 0f,
    val show: Boolean = false,
    val title: String = ""
) : JsBridgeAbsResponse() {

    enum class TopCase {
        TOP,
        STATUS,
        NAV,
        CUSTOM,
    }
}