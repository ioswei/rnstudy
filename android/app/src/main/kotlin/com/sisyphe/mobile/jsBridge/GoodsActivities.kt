package com.sisyphe.mobile.jsBridge

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.jsBridge.decodeParamStr
import com.sisyphe.framework.jsBridge.fail
import com.sisyphe.framework.jsBridge.finish
import com.sisyphe.market.dialog.GoodsPreferentialDialog
import com.sisyphe.mobile.MarketingJsBridgeImpl.GoodsActivitiesBase
import com.sisyphe.toolkit.convert
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@JsRegister
class GoodsActivities : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        CoroutineScope(Dispatchers.IO).launch {
            jsCallParam.decodeParamStr(webView, true)?.let { jsonStr ->
                val goodsActivitiesBase = jsonInit().decodeFromString<GoodsActivitiesBase>(jsonStr)
                withContext(Dispatchers.Main) {
                    if (webView.mActivity is AppCompatActivity) {
                        val dialog = GoodsPreferentialDialog()
                        val data = Bundle()
                        data.putParcelableArrayList("entities", goodsActivitiesBase.goodsActivityDTOS.convert())
                        data.putParcelableArrayList("skuList", goodsActivitiesBase.skus.convert())
                        data.putString("comeFrom", "Heavy")
                        dialog.arguments = data
                        dialog.show((webView.mActivity as AppCompatActivity).supportFragmentManager, "GoodsPreferentialDialog")
                        jsCallParam.finish(webView)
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