package com.sisyphe.framework.view.hybrid

import android.annotation.SuppressLint
import android.content.Context
import android.net.http.SslError
import android.util.AttributeSet
import android.view.View
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.sisyphe.toolkit.CommonConstant
import java.io.IOException

/**
 * 公共 WebView
 */
class SisypheWebView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : WebView(context, attrs) {

    private var block: ((WebView?, String?) -> Unit)? = null
    private var blockOne: ((View?, WebChromeClient.CustomViewCallback?) -> Unit)? = null
    private var blockTwo: (() -> Unit)? = null
    private var blockThree: ((WebView?, Int) -> Unit)? = null
    private var onReceivedTitle: ((WebView?, String?) -> Unit)? = null
    private var blockFour: (() -> View?)? = null
    private var myWebViewClient: SisypheWebViewClient? = null
    private var myWebChromeClient: SisypheWebChromeClient? = null

    fun setOnPageFinished(block: ((WebView?, String?) -> Unit)?) {
        this.block = block
    }

    fun setOnReceivedTitle(block: ((WebView?, String?) -> Unit)?) {
        this.onReceivedTitle = block
    }

    fun setOnShowCustomView(block: ((view: View?, callback: WebChromeClient.CustomViewCallback?) -> Unit)?) {
        this.blockOne = block
    }

    fun setOnHideCustomView(block: (() -> Unit)?) {
        this.blockTwo = block
    }

    fun setOnProgressChanged(block: ((view: WebView?, newProgress: Int) -> Unit)?) {
        this.blockThree = block
    }

    fun setVideoLoadingProgressView(block: (() -> View?)?) {
        this.blockFour = block
    }

    @SuppressLint("JavascriptInterface")
    fun setJsInterface(jsBridge: JsBridge) {
        addJavascriptInterface(jsBridge, "android")
    }

    init {
        setWebContentsDebuggingEnabled(true)

        initConfig()

        webViewClient = myWebViewClient ?: SisypheWebViewClient()
        webChromeClient = myWebChromeClient ?: SisypheWebChromeClient()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun initConfig() {
        with(settings) {
            textZoom = 100
            userAgentString += CommonConstant.APP_USER_AGENT
            cacheMode = WebSettings.LOAD_DEFAULT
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
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            layoutAlgorithm = WebSettings.LayoutAlgorithm.NARROW_COLUMNS
            pluginState = WebSettings.PluginState.ON_DEMAND
            mediaPlaybackRequiresUserGesture = false
        }
    }

    open inner class SisypheWebViewClient : WebViewClient() {

        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            if (true == request?.url?.path?.endsWith("/h5/404.html")) {
                view?.loadUrl("${request.url}?hidden404Header=1")
                return true
            } else {
                return when (request?.url?.scheme) {
                    "http", "https" -> {
                        false
                    }

                    else -> {
                        true
                    }
                }
            }
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
            view?.loadUrl(CommonConstant.FONT_INJECT_SCRIPT)
            block?.invoke(view, url)
        }

        override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
            var response = super.shouldInterceptRequest(view, request)
            val url = request?.url?.host
            if (true == url?.contains("**injection**/")) {
                val assetsPath = url.substring(url.indexOf("**injection**/") + "**injection**/".length)
                try {
                    response = WebResourceResponse("application/x-font-ttf", "UTF8", context.assets.open(assetsPath))
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
            return response
        }

        override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
            handler?.cancel()
        }
    }

    open inner class SisypheWebChromeClient : WebChromeClient() {

        override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
            super.onShowCustomView(view, callback)
            blockOne?.invoke(view, callback)
        }

        override fun onHideCustomView() {
            super.onHideCustomView()
            blockTwo?.invoke()
        }

        override fun onReceivedTitle(view: WebView?, title: String?) {
            super.onReceivedTitle(view, title)
            onReceivedTitle?.invoke(view, title)
        }

        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            super.onProgressChanged(view, newProgress)
            blockThree?.invoke(view, newProgress)
        }

        override fun getVideoLoadingProgressView(): View? {
            return blockFour?.invoke()
        }
    }

}