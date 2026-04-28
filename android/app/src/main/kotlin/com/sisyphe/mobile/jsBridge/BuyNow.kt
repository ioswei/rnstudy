package com.sisyphe.mobile.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.jsBridge.decodeParam
import com.sisyphe.framework.jsBridge.fail
import com.sisyphe.framework.jsBridge.finish
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@JsRegister
class BuyNow : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        CoroutineScope(Dispatchers.IO).launch {
            jsCallParam.decodeParam(webView, true)?.let { jsonObject ->
                val spuCode = jsonObject.optString("spuCode")
//                    val skuCode = jsonObject.optString("skuCode")
                // 入口渠道
                val sourcePage = jsonObject.optString("sourcePage")
                val bigDataParams = jsonObject.optJSONObject("bigDataParams")
                val id: String? = bigDataParams?.optString("id")
                withContext(Dispatchers.Main) {
                    if (webView.context is com.sisyphe.mobile.view.ActivityWebActivity) {
                        val mActivity = webView.context as com.sisyphe.mobile.view.ActivityWebActivity
//                        mActivity.skuBottomSheetGlue.glue(
//                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
//                            spuCode = spuCode,
//                            sourceName = if (sourcePage == "sale-calendar") "重磅发售商品页" else "Web自定义页面",
//                            fm = mActivity.supportFragmentManager
//                        ) {
//                            setProductViewModel(mActivity.productViewModel)
//                            setShoppingCartViewModel(mActivity.shoppingCartViewModel)
//                            id?.let { setMajorReleaseId(it) }
//                        }

                        GaugeSelectorDialog().open(
                            mActivity.supportFragmentManager,
                            spuCode = spuCode,
                            usageChannel = "BUY_NOW",
                        )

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