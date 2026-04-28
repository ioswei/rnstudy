package com.sisyphe.mobile.jsBridge

import android.content.Intent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.gaea.ext.exec.entity.ErrorResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.js.register.annotation.JsRegister
import com.poseidon.Poseidon
import com.sisyphe.framework.jsBridge.fail
import com.sisyphe.framework.jsBridge.finish
import com.sisyphe.gaea.pojo.response.ProtocolUpdateResponseX
import com.sisyphe.mobile.activity.IndexActivity
import com.sisyphe.mobile.view.ActivityWebActivity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam

/**
 * 弹出用户协议弹窗
 */
@JsRegister
class ShowPrivacyAgreementModal : JsApi() {

    private var mClickMillis = 0L

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        if (invalidToClick() && webView.context is AppCompatActivity) {
            openProtocol(webView) {
                if (it) {
                    intoMainActivity(webView)
                    jsCallParam.finish(webView)
                } else {
                    jsCallParam.fail(webView)
                }
            }
        } else {
            jsCallParam.fail(webView)
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    private fun invalidToClick(): Boolean {
        val currentClickMillis = System.currentTimeMillis()
        if (currentClickMillis - mClickMillis < 500) {
            return false
        }
        mClickMillis = currentClickMillis
        return true
    }

    /**
     * 打开协议
     */
    private fun <T : View, S> openProtocol(webView: BaseSISWeb<T, S>, block: (isAgree: Boolean) -> Unit) {
        webView.context.apply {
            if (this is ActivityWebActivity) {
                val protocolUpdateResponseX = Poseidon.getObject(CommonConstant.SpKey.RECENT_PROTOCOL_DATA, ProtocolUpdateResponseX::class.java)
                if (null != protocolUpdateResponseX?.data) {
                    mPreferenceInterface.extractProtocolUpdate(this, false, RemoteWrapResponse.Success(response = protocolUpdateResponseX), block)
                } else {
                    mPreferenceInterface.extractProtocolUpdate(this, false, RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = 0, errorMessage = "")), block)
                }
            }
        }
    }

    /**
     * 进入主页
     */
    private fun <T : View, S> intoMainActivity(webView: BaseSISWeb<T, S>) {
        webView.context.apply {
            if (this is AppCompatActivity) {
                val intent = Intent(this, IndexActivity::class.java).apply {
                    putExtra(CommonConstant.BundleKey.IS_FROM_TOURIST, true)
                }
                startActivity(intent)
                this.finish()
            }
        }
    }
}