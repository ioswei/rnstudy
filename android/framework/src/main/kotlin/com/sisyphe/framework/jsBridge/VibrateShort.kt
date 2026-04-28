package com.sisyphe.framework.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.utils.VibratorUtils
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.serialization.Serializable

@JsRegister
class VibrateShort : JsApi() {

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val params = jsCallParam.paramStr
        if (params.isNotEmpty()) {
            val vibratorShort = jsonInit().decodeFromString<VibratorShort>(params)
            val config = when (vibratorShort.type) {
                VibratorShort.VibratorType.heavy -> {
                    500L to 255
                }

                VibratorShort.VibratorType.medium -> {
                    300L to 150
                }

                VibratorShort.VibratorType.light -> {
                    100L to 100
                }
            }
            VibratorUtils.vibrator(context = webView.context, duration = config.first, amplitude = config.second)
        }
        jsCallParam.mCallback?.callback(webView, null)
    }

}

@Serializable
private data class VibratorShort(
    val type: VibratorType = VibratorType.medium
) : JsBridgeAbsResponse() {

    enum class VibratorType {
        heavy,
        medium,
        light
    }
}