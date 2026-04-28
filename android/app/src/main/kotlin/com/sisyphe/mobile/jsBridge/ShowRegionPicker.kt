package com.sisyphe.mobile.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam

/**
 * 弹起地区选择器，选择后返回选择值
 */
@JsRegister
class ShowRegionPicker : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        TODO("Not yet implemented")
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}