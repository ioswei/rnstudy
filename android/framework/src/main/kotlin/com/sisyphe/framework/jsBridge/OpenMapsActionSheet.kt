package com.sisyphe.framework.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.utils.MapUtils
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
 * 打开地图选择面板
 */
@JsRegister
class OpenMapsActionSheet : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        if (!jsCallParam.paramStr.isNullOrEmpty()) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val jsonObject = JSONObject(jsCallParam.paramStr.urlDecode())
                    val showName = jsonObject.optString("showName")
                    val latitude = jsonObject.optDouble("latitude")
                    val longitude = jsonObject.optDouble("longitude")
                    val blatitude = jsonObject.optDouble("blatitude")
                    val blongitude = jsonObject.optDouble("blongitude")
                    withContext(Dispatchers.Main) {
                        MapUtils.showMaps2Jump(
                            webView.mActivity, showName, latitude.toString(), longitude.toString(), blatitude.toString(), blongitude.toString()
                        )
                        jsCallParam.finish(webView)
                    }
                } catch (e: Exception) {
                    jsCallParam.fail(webView)
                }
            }
        } else {
            jsCallParam.fail(webView)
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}