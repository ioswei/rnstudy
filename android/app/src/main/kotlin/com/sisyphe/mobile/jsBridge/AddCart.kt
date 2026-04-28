package com.sisyphe.mobile.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.event.AddShoppingCartEvent
import com.sisyphe.framework.event.ShoppingCartOfNewAddEvent
import com.sisyphe.framework.jsBridge.JsBridgeAbsRequest
import com.sisyphe.framework.jsBridge.decodeParam
import com.sisyphe.framework.jsBridge.fail
import com.sisyphe.framework.jsBridge.finish
import com.sisyphe.framework.jsBridge.toJsonString
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.toolkit.toast
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import org.greenrobot.eventbus.EventBus

@JsRegister
class AddCart : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        CoroutineScope(Dispatchers.IO).launch {
            jsCallParam.decodeParam(webView, true)?.let { jsonObject ->
                val spuCode = jsonObject.optString("spuCode")
//                    val skuCode = jsonObject.optString("skuCode")
                withContext(Dispatchers.Main) {
                    if (webView.context is com.sisyphe.mobile.view.ActivityWebActivity) {
                        val mActivity =
                            webView.context as com.sisyphe.mobile.view.ActivityWebActivity
                        GaugeSelectorDialog().open(
                            mActivity.supportFragmentManager,
                            spuCode = spuCode,
                            usageChannel = "CART",
                            onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                                override fun onAddShoppingCartListener(
                                    isSuccess: Boolean,
                                    count: Int
                                ) {
                                    if (isSuccess) {
                                        EventBus.getDefault().post(AddShoppingCartEvent())
                                        EventBus.getDefault().post(ShoppingCartOfNewAddEvent(true))
                                        mActivity.toast("已加入购物车")
                                        jsCallParam.finish(
                                            webView,
                                            JsBridgeAbsRequest(CallBackData(true)).toJsonString()
                                        )
                                    } else {
                                        mActivity.toast("加入购物车失败")
                                        jsCallParam.finish(
                                            webView,
                                            JsBridgeAbsRequest(CallBackData(false)).toJsonString()
                                        )
                                    }
                                }
                            }
                        )

//                        mActivity.skuBottomSheetGlue.glue(
//                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
//                            spuCode = spuCode,
//                            sourceName = "Web自定义页面",
//                            fm = mActivity.supportFragmentManager
//                        ) {
//                            setProductViewModel(mActivity.productViewModel)
//                            setShoppingCartViewModel(mActivity.shoppingCartViewModel)
//                            setOnAddShoppingCartListener { aBoolean, count ->
//                                if (aBoolean) {
//                                    EventBus.getDefault().post(AddShoppingCartEvent())
//                                    EventBus.getDefault().post(ShoppingCartOfNewAddEvent(true))
//                                    mActivity.toast("已加入购物车")
//                                    jsCallParam.finish(webView, JsBridgeAbsRequest(CallBackData(true)).toJsonString())
//                                } else {
//                                    mActivity.toast("加入购物车失败")
//                                    jsCallParam.finish(webView, JsBridgeAbsRequest(CallBackData(false)).toJsonString())
//                                }
//                            }
//                        }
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

    @Serializable
    internal data class CallBackData(
        val result: Boolean = true,
    )
}