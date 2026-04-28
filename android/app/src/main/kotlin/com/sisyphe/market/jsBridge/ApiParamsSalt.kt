package com.sisyphe.market.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.poseidon.Poseidon
import com.shield.Shield
import com.shield.Shield.BodyType
import com.sisyphe.framework.jsBridge.JsBridgeAbsRequest
import com.sisyphe.framework.jsBridge.JsBridgeAbsResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.callback.ErrorCode
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import java.text.SimpleDateFormat
import java.util.Locale

@JsRegister
class ApiParamsSalt : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val params = jsCallParam.paramStr

        if (params.isNotEmpty()) {
            val apiParamsSaltResponse = jsonInit().decodeFromString<ApiParamsSaltResponse>(jsCallParam.paramStr)

            jsCallParam.mCallback.callback(
                webView, jsonInit().encodeToString<JsBridgeAbsRequest<ApiParamsSaltRequest>>(
                    JsBridgeAbsRequest(
                        data = addSalt(apiParamsSaltResponse)
                    )
                )
            )
        } else {
            jsCallParam.mCallback.ret = ErrorCode.ERROR_FAIL
            jsCallParam.mCallback.errMsg = "请求参数不能为空"
            jsCallParam.mCallback.callback(webView, null)
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    private fun addSalt(apiParamsSaltResponse: ApiParamsSaltResponse): ApiParamsSaltRequest {
        val systemTimestamp = System.currentTimeMillis() + Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)

        val signSalt = Shield.salt(
            timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(systemTimestamp),
            params = apiParamsSaltResponse.params,
            environment = apiParamsSaltResponse.environment,
            bodyType = apiParamsSaltResponse.bodyType,
            uppercase = true
        )

        return ApiParamsSaltRequest(
            salt = signSalt.salt,
            appId = signSalt.appId,
            nonce = signSalt.nonce,
            timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(systemTimestamp),
        )
    }
}

@Serializable
internal data class ApiParamsSaltResponse(
    val params: String = "",
    val environment: Shield.Environment = Shield.Environment.DEBUG,
    val bodyType: BodyType = BodyType.REQUEST_BODY
) : JsBridgeAbsResponse()

@Serializable
internal data class ApiParamsSaltRequest(
    val salt: String,
    val appId: String,
    val nonce: String,
    val timestamp: String
)