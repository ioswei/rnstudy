package com.sisyphe.mobile.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.jsBridge.JsBridgeAbsRequest
import com.sisyphe.framework.jsBridge.decodeParamStr
import com.sisyphe.framework.jsBridge.fail
import com.sisyphe.framework.jsBridge.finish
import com.sisyphe.framework.jsBridge.toJsonString
import com.sisyphe.mobile.view.ActivityWebActivity
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

/**
 * 选择门店
 */
@JsRegister
class OpenSelectStoreModal : JsApi(), CoroutineScope by MainScope() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        CoroutineScope(Dispatchers.IO).launch {
            jsCallParam.decodeParamStr(webView)?.let { jsonStr ->
                openSelectStoreDialog(jsonStr, webView, jsCallParam)
            }
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    @Serializable
    internal data class CallBackData(
        val code: Int = 200,
        val stationCode: String = "",
    )

    /**
     * 打开选择门店弹窗
     */
    private fun <T : View, S> openSelectStoreDialog(jsData: String?, webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        webView.context.apply {
            if (this is ActivityWebActivity) {
                mirrorDialogGlue.glue(
                    dialogType = IMirrorDialogGlue.DialogType.SELECT_STORE,
                    fm = supportFragmentManager,
                    configBean = IMirrorDialogGlue.ConfigBean(comeFromInfo = 6, jsData = jsData),
                    blockBean = IMirrorDialogGlue.BlockBean(storeCallback = {
                        if (it.storeInfoEntity != null) {
                            val stationCode = it.storeInfoEntity?.stationCode
                            launch(Dispatchers.IO) {
                                withContext(Dispatchers.Main) {
                                    jsCallParam.finish(webView, JsBridgeAbsRequest(CallBackData(stationCode = stationCode ?: "")).toJsonString())
                                }
                            }
                        } else {
                            jsCallParam.fail(webView)
                        }
                    })
                )
            }
        }
    }
}