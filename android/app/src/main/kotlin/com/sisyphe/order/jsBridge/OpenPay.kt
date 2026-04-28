package com.sisyphe.order.jsBridge

import android.view.View
import com.alibaba.android.arouter.launcher.ARouter
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.jsBridge.JsBridgeAbsRequest
import com.sisyphe.framework.jsBridge.decodeParam
import com.sisyphe.framework.jsBridge.fail
import com.sisyphe.framework.jsBridge.finish
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URLDecoder

@JsRegister
class OpenPay: JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        CoroutineScope(Dispatchers.IO).launch {
            jsCallParam.decodeParam(webView)?.let { jsonObject ->
                val payOrderCode = jsonObject.optString("orderCode")
                val payTime = jsonObject.optLong("payTime")
                val payMoney = jsonObject.optString("payMoney")
                val payIntegral = jsonObject.optString("payIntegral")
                val tradeModel = jsonObject.optString("tradeModel")
                val orderType = jsonObject.optString("orderType")
                withContext(Dispatchers.Main) {
                    ARouter.getInstance().build(Router.ActivityScope.orderPayCashierAct)
                        .withString(CommonConstant.BundleKey.PRE_PAY_CODE, payOrderCode)
                        .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, payTime)
                        .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, payMoney)
                        .withString(CommonConstant.BundleKey.ORDER_TRADE_MODEL, tradeModel)
                        .withString(CommonConstant.BundleKey.PRE_PAY_INTEGRAL, payIntegral)
                        .withString(CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE, orderType)
                        .navigation()
                    jsCallParam.finish(webView)
                }
            }
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase()}
    }
}