package com.sisyphe.framework.jsBridge

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.utils.PermissionUtil
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam

@JsRegister
class OpenSystemSettings : JsApi() {
    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        if (webView.context is AppCompatActivity) {
            PermissionUtil.gotoPermissionSettings(
                webView.context, true, PermissionUtil.PermissionType.PERMISSION
            )
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}