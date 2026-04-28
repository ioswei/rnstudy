package com.sisyphe.framework.jsBridge

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.View
import com.js.register.annotation.JsRegister
import com.poseidon.Poseidon
import com.sisyphe.framework.bean.AutoVideoConfig
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString

@JsRegister
class GetAppConfig : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val configInfo = Poseidon.getObject(CommonConstant.GeneralConfig.CONFIG_VIDEO, AutoVideoConfig::class.java) ?: AutoVideoConfig()
        val jsBridgeAbsRequest = JsBridgeAbsRequest(
            data = AppConfig(
                isMute = configInfo.isMute,
                videoAutoPlayType = configInfo.videoAutoPlayType,
                networkType = getGeneralConfig(webView.mActivity)
            )
        )

        jsCallParam.mCallback.callback(webView, jsonInit().encodeToString<JsBridgeAbsRequest<AppConfig>>(jsBridgeAbsRequest))
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    private fun getGeneralConfig(activity: Activity): String {
        val connectivityManager = activity.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network)

        val networkType = if (networkCapabilities == null) {
            "no"
        } else if (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            "cellular"
        } else if (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            "wifi"
        } else {
            "no"
        }

        return networkType
    }
}

@Serializable
internal data class AppConfig(
    val isMute: Boolean,
    val videoAutoPlayType: String,
    val networkType: String
)