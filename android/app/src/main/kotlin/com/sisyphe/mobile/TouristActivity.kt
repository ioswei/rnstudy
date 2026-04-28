package com.sisyphe.mobile

import android.content.Intent
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import androidx.appcompat.app.AppCompatActivity
import com.gaea.ext.exec.entity.ErrorResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gyf.immersionbar.ImmersionBar
import com.poseidon.Poseidon
import com.sisyphe.config.Env
import com.sisyphe.config.SisypheConfig
import com.sisyphe.framework.IPreferenceInterface
import com.sisyphe.framework.view.hybrid.JsBridge
import com.sisyphe.gaea.pojo.response.ProtocolUpdateResponseX
import com.sisyphe.mobile.activity.IndexActivity
import com.sisyphe.mobile.databinding.ActivityTouristBinding
import com.sisyphe.toolkit.CommonConstant
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 游客模式
 * 如果用户拒绝用户隐私协议，那么直接进入此页面
 * h5提供方法触发android方法，同意隐私协议功能
 * 同意后，直接进入主页，然后把未初始化的均初始化
 */
@AndroidEntryPoint
class TouristActivity : AppCompatActivity() {

    private lateinit var mBinding: ActivityTouristBinding

    @Inject
    lateinit var mPreferenceInterface: IPreferenceInterface

    private var mClickMillis = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //沉浸式
        ImmersionBar.with(this@TouristActivity)
            .statusBarDarkFont(true)
            .init()
        mBinding = ActivityTouristBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        mBinding.activityTouristWebView.addJavascriptInterface(JsIntegration(), "android")
        initWebView()
        val url = "${SisypheConfig.H5_URL}/h5/custom.html?id=${getUrlId()}"
        mBinding.activityTouristWebView.loadUrl(url)
    }


    /**
     * 李大豪的意思是写死
     * 分为是个不同环境。开发，测试，预发布,生成
     */
    private fun getUrlId(): Int {
        return when (SisypheConfig.ENV) {
            Env.DEV -> {
                9
            }

            Env.TEST -> {
                89
            }

            Env.PRE_PROD -> {
                89
            }

            else -> {
                168
            }
        }
    }


    private fun initWebView() {
        with(mBinding.activityTouristWebView.settings) {
            textZoom = 100
            userAgentString += CommonConstant.APP_USER_AGENT
            cacheMode = WebSettings.LOAD_NO_CACHE
            javaScriptEnabled = true
            domStorageEnabled = true
            allowContentAccess = true
            allowFileAccess = true
            builtInZoomControls = true
            useWideViewPort = true
            javaScriptCanOpenWindowsAutomatically = true
            setSupportZoom(true)
            setSupportMultipleWindows(true)
            setGeolocationEnabled(true)
            savePassword = false
            mixedContentMode = com.tencent.smtt.sdk.WebSettings.LOAD_CACHE_ELSE_NETWORK
            mediaPlaybackRequiresUserGesture = false
        }
    }


    inner class JsIntegration : JsBridge {
        @JavascriptInterface
        fun showPrivacyAgreementModal(params: String?) {
            if (invalidToClick()) {
                openProtocol {
                    if (it) {
                        intoMainActivity()
                    }
                }
            }
        }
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
    private fun openProtocol(block: (isAgree: Boolean) -> Unit) {
        val protocolUpdateResponseX = Poseidon.getObject(CommonConstant.SpKey.RECENT_PROTOCOL_DATA, ProtocolUpdateResponseX::class.java)
        if (null != protocolUpdateResponseX?.data) {
            mPreferenceInterface.extractProtocolUpdate(this, false, RemoteWrapResponse.Success(response = protocolUpdateResponseX), block)
        } else {
            mPreferenceInterface.extractProtocolUpdate(this, false, RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = 0, errorMessage = "")), block)
        }
    }


    /**
     * 进入主页
     */
    private fun intoMainActivity() {
        val intent = Intent(this, IndexActivity::class.java).apply {
            putExtra(CommonConstant.BundleKey.IS_FROM_TOURIST, true)
        }
        startActivity(intent)
        this.finish()
    }
}