package com.sisyphe.framework.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.poseidon.Poseidon
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import com.sisyphe.webview.api.utils.GsonHelper

/**
 * 获取网络流量配置
 */
@JsRegister
class GetNetworkingTrafficConfig : JsApi() {

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        jsCallParam.mCallback.callback(
            webView,
            GsonHelper.getInstance().toJson(
                mapOf("data" to Poseidon.getLong(CommonConstant.SpKey.NETWORK_DELAY_TIME, 0).toFloat() / 1000f)
            )
        )
    }

}

