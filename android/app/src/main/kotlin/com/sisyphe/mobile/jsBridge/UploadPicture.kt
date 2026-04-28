package com.sisyphe.mobile.jsBridge

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.jsBridge.JsBridgeAbsRequest
import com.sisyphe.framework.jsBridge.decodeParam
import com.sisyphe.framework.jsBridge.fail
import com.sisyphe.framework.jsBridge.finish
import com.sisyphe.framework.jsBridge.toJsonString
import com.sisyphe.market.dialog.UploadImageDialog
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 上传图片
 */
@JsRegister
class UploadPicture : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        CoroutineScope(Dispatchers.IO).launch {
            jsCallParam.decodeParam(webView, true)?.let { jsonObject ->
                val maxCount = jsonObject.optInt("maxCount")
                webView.context.apply {
                    if (this is AppCompatActivity) {
                        //请求上传图片，相册或者相机
                        UploadImageDialog(
                            { content ->
                                try {
                                    val dataObj = jsonInit().decodeFromString<UploadImageDialog.UpLoadData>(content)
                                    jsCallParam.finish(webView, JsBridgeAbsRequest(data = dataObj).toJsonString())
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    jsCallParam.fail(webView)
                                }
                            }, maxCount
                        ).open(supportFragmentManager)
                    } else {
                        jsCallParam.fail(webView)
                    }
                }
            }
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

}