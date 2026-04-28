package com.sisyphe.mobile.jsBridge
import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.iWXApi
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.callback.ErrorCode
import com.sisyphe.webview.api.param.JsCallParam
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram
import org.json.JSONObject
import java.net.URLDecoder


@JsRegister
class NavigateToMiniProgram: JsApi() {

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val jsonObject = JSONObject(jsCallParam.paramStr.urlDecode())

        val api = iWXApi

        if (api == null) {
            jsCallParam.mCallback.errMsg = "请先初始化微信"
            jsCallParam.mCallback.ret = ErrorCode.ERROR_BUSINESS
            jsCallParam.mCallback.callback(webView, null)
            return
        }

        val userName = jsonObject.optString("userName")

        if (userName.isEmpty()) {
            jsCallParam.mCallback.errMsg = "userName不能为空"
            jsCallParam.mCallback.ret = ErrorCode.ERROR_BUSINESS
            jsCallParam.mCallback.callback(webView, null)
            return
        }

        val req = WXLaunchMiniProgram.Req()
        req.userName = userName // 填小程序原始id
        req.path = jsonObject.optString("path") ?: "" ////拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
        req.miniprogramType = jsonObject.getInt("miniProgramType") // 可选打开 0-正式版，1-开发版，2-体验版
        api.sendReq(req)

        jsCallParam.mCallback.callback(webView, null)
    }


}