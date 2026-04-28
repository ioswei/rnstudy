package com.sisyphe.mobile.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.jsBridge.JsBridgeAbsRequest
import com.sisyphe.framework.jsBridge.decodeParamStr
import com.sisyphe.framework.jsBridge.finish
import com.sisyphe.framework.jsBridge.toJsonString
import com.sisyphe.mobile.view.ActivityWebActivity
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

/**
 * 选择城市
 */
@JsRegister
class OpenSelectCityModal : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        CoroutineScope(Dispatchers.IO).launch {
            jsCallParam.decodeParamStr(webView)?.let { jsonObject ->
                webView.context.apply {
                    if (this is ActivityWebActivity) {
                        mirrorDialogGlue.glue(
                            dialogType = IMirrorDialogGlue.DialogType.SELECT_STORE,
                            fm = supportFragmentManager,
                            configBean = IMirrorDialogGlue.ConfigBean(comeFromInfo = 5, jsData = jsonObject),
                            blockBean = IMirrorDialogGlue.BlockBean(cityCallback = {
                                it.cityBean?.let { cityBean ->
                                    val data = CallBackData(
                                        code = 200,
                                        lat = cityBean.latitude,
                                        lng = cityBean.longitude,
                                        cityCode = cityBean.cityAddress,
                                        cityName = cityBean.cityAddressName,
                                    )
                                    jsCallParam.finish(webView, JsBridgeAbsRequest(data).toJsonString())
                                } ?: run {
                                    jsCallParam.finish(webView, JsBridgeAbsRequest(CallBackData(code = 500)).toJsonString())
                                }
                            })
                        )
                    }
                }
            }
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    @Serializable
    internal data class CallBackData(
        var code: Int = 200,
        var lat: Double = 0.0,
        var lng: Double = 0.0,
        var cityName: String = "",
        var cityCode: String = "",
    )
}