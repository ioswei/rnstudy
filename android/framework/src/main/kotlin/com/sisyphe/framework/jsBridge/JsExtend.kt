package com.sisyphe.framework.jsBridge

import android.view.View
import com.google.gson.Gson
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.callback.ErrorCode
import com.sisyphe.webview.api.param.JsCallParam
import org.json.JSONObject

/**
 * 新Js相关扩展代码
 */


/**
 * js交互完成回调
 *
 * @param callBackData：回调参数 建议调用以下方法转换参数JsBridgeAbsRequest<T>.toJsonString()
 */
fun <T : View, S> JsCallParam.finish(
    webView: BaseSISWeb<T, S>,
    callBackData: String? = null,
    funcName: String? = null
) {
    funcName?.let { this.mCallback.funcName = it }
    this.mCallback.ret = ErrorCode.ERROR_NONE
    this.mCallback.callback(webView, callBackData)
}

/**
 * js交互失败回调
 *
 * @param callBackData：回调参数 建议调用以下方法转换参数JsBridgeAbsRequest<T>.toJsonString()
 */
fun <T : View, S> JsCallParam.fail(
    webView: BaseSISWeb<T, S>,
    callBackData: String? = null,
    errorMessage: String = "",
    funcName: String? = null
) {
    funcName?.let { this.mCallback.funcName = it }
    this.mCallback.ret = ErrorCode.ERROR_BUSINESS
    this.mCallback.errMsg = errorMessage
    this.mCallback.callback(webView, callBackData)
}

/**
 * js交互回调对象转换扩展
 */
fun <T> JsBridgeAbsRequest<T>.toJsonString(): String {
    return Gson().toJson(this)
}

/**
 * 解码参数
 */
fun <T : View, S> JsCallParam.decodeParam(webView: BaseSISWeb<T, S>, isJudgementLogin: Boolean = false): JSONObject? {
    val isLogin = if (isJudgementLogin) {
        LoginJumpUtils.isLoginJump(context = webView.context, true)
    } else true
    if (!this.paramStr.isNullOrEmpty() && isLogin) {
        try {
            val jsonObject = JSONObject(this.paramStr.urlDecode())
            return jsonObject
        } catch (e: Exception) {
            e.printStackTrace()
            this.fail(webView)
        }
    } else {
        this.fail(webView)
    }
    return null
}

/**
 * 解码参数
 */
inline fun <T : View, S, reified N> JsCallParam.decodeParamObj(webView: BaseSISWeb<T, S>, isJudgementLogin: Boolean = false): N? {
    val isLogin = if (isJudgementLogin) {
        LoginJumpUtils.isLoginJump(context = webView.context, true)
    } else true
    if (!this.paramStr.isNullOrEmpty() && isLogin) {
        try {
            return jsonInit().decodeFromString<N>(this.paramStr.urlDecode())
        } catch (e: Exception) {
            e.printStackTrace()
            this.fail(webView)
        }
    } else {
        this.fail(webView)
    }
    return null
}

/**
 * 解码参数
 */
fun <T : View, S> JsCallParam.decodeParamStr(webView: BaseSISWeb<T, S>, isJudgementLogin: Boolean = false): String? {
    val isLogin = if (isJudgementLogin) {
        LoginJumpUtils.isLoginJump(context = webView.context, true)
    } else true
    if (!this.paramStr.isNullOrEmpty() && isLogin) {
        try {
            return this.paramStr.urlDecode()
        } catch (e: Exception) {
            e.printStackTrace()
            this.fail(webView)
        }
    } else {
        this.fail(webView)
    }
    return null
}