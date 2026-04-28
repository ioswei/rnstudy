package com.sisyphe.framework.view.hybrid

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat.startActivity
import com.poseidon.Poseidon
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.webview.x5.webclient.DefaultSISX5WebChromeClient
import com.sisyphe.webview.x5.webclient.DefaultSISX5WebViewClient
import com.tencent.smtt.export.external.interfaces.IX5WebChromeClient
import com.tencent.smtt.export.external.interfaces.SslErrorHandler
import com.tencent.smtt.export.external.interfaces.WebResourceError
import com.tencent.smtt.export.external.interfaces.WebResourceRequest
import com.tencent.smtt.export.external.interfaces.WebResourceResponse
import com.tencent.smtt.sdk.WebSettings
import com.tencent.smtt.sdk.WebView
import java.io.IOException

/**
 * 公共 WebView (X5内核)
 */
open class SisypheX5WebView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : WebView(context, attrs, defStyleAttr) {

    private var block: ((WebView?, String?) -> Unit)? = null
    private var blockOne: ((View?, IX5WebChromeClient.CustomViewCallback?) -> Unit)? = null
    private var blockTwo: (() -> Unit)? = null
    private var blockThree: ((WebView?, Int) -> Unit)? = null
    private var blockLoadError: ((WebView?, String) -> Unit)? = null
    private var onReceivedTitle: ((WebView?, String?) -> Unit)? = null
    private var blockFour: (() -> View?)? = null
    private var myWebViewClient: SisypheWebViewClient? = null
    private var myWebChromeClient: SisypheWebChromeClient? = null
    private var mSetWebViewCallback: SetWebViewCallback? = null

    fun setOnPageFinished(block: ((WebView?, String?) -> Unit)?) {
        this.block = block
    }

    fun setOnReceivedTitle(block: ((WebView?, String?) -> Unit)?) {
        this.onReceivedTitle = block
    }

    open fun setOnShowCustomView(block: ((view: View?, callback: IX5WebChromeClient.CustomViewCallback?) -> Unit)?) {
        this.blockOne = block
    }

    fun setOnHideCustomView(block: (() -> Unit)?) {
        this.blockTwo = block
    }

    fun setOnProgressChanged(block: ((view: WebView?, newProgress: Int) -> Unit)?) {
        this.blockThree = block
    }

    fun setLoadErrorBlock(block: ((view: WebView?, errorName: String) -> Unit)? = null) {
        this.blockLoadError = block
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
        setHorizontalScrollbarOverlay(false)
        setVerticalScrollbarOverlay(false)
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false

        scrollBarStyle = SCROLLBARS_INSIDE_OVERLAY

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
            setAppCacheEnabled(true)
            setAppCacheMaxSize(Long.MAX_VALUE)
            setSupportZoom(true)
            setSupportMultipleWindows(true)
            setGeolocationEnabled(true)
            savePassword = false
            mixedContentMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
            layoutAlgorithm = WebSettings.LayoutAlgorithm.NARROW_COLUMNS
            pluginState = WebSettings.PluginState.ON_DEMAND
            mediaPlaybackRequiresUserGesture = false
        }
    }

    open inner class SisypheWebViewClient : DefaultSISX5WebViewClient() {

        override fun onLoadResource(p0: WebView?, p1: String?) {
            super.onLoadResource(p0, p1)
            try {
                val pkgNameList = Uri.parse(p1).getQueryParameters("pkgname")
                if (pkgNameList.isNotEmpty()) {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${pkgNameList[0]}")))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        override fun shouldOverrideUrlLoading(p0: WebView?, request: WebResourceRequest?): Boolean {
            if (true == request?.url?.path?.endsWith("/h5/404.html")) {
                p0?.loadUrl("${request.url}?hidden404Header=1")
                return true
            } else {
                return when (request?.url?.scheme ?: "") {
                    "http", "https" -> {
                        false
                    }

                    "weixin", "alipays", "tel" -> {
                        startActivity(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)), null)
                        return true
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
            mSetWebViewCallback?.webViewFinish()
        }

//        @SuppressLint("ResourceType")
//        override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
//            val url = request?.url?.path
//            return if (true == url?.endsWith("/font/SourceHanSerifCN-Bold.otf", true)) {
//                try {
////                    WebResourceResponse("application/x-font-ttf", "UTF8", context.resources.openRawResource(R.font.lego_internal_source_han_serif_cn_bold))
////                    WebResourceResponse("application/x-font-ttf", "UTF8", Typeface.createFromFile(Poseidon.getString(CommonConstant.SpKey.NotoSerifSC_Bold, "")))
//                } catch (e: IOException) {
//                    super.shouldInterceptRequest(view, request)
//                }
//            } else {
//                super.shouldInterceptRequest(view, request)
//            }
//        }

        override fun onReceivedHttpError(p0: WebView?, p1: WebResourceRequest?, p2: WebResourceResponse?) {
            super.onReceivedHttpError(p0, p1, p2)
            blockLoadError?.invoke(p0, "onReceivedHttpError")
        }

        override fun onReceivedError(p0: WebView?, p1: Int, p2: String?, p3: String?) {
            super.onReceivedError(p0, p1, p2, p3)
            blockLoadError?.invoke(p0, "onReceivedError")
        }

        override fun onReceivedError(p0: WebView?, p1: WebResourceRequest?, p2: WebResourceError?) {
            super.onReceivedError(p0, p1, p2)
            blockLoadError?.invoke(p0, "onReceivedError")
        }

        override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: com.tencent.smtt.export.external.interfaces.SslError?) {
            super.onReceivedSslError(view, handler, error)
            blockLoadError?.invoke(view, "onReceivedSslError")
            handler?.cancel()
        }
    }

    open inner class SisypheWebChromeClient : DefaultSISX5WebChromeClient() {

        override fun onShowCustomView(view: View?, callback: IX5WebChromeClient.CustomViewCallback?) {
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

    fun setWebViewLoadListener(setWebViewCallback: SetWebViewCallback) {
        mSetWebViewCallback = setWebViewCallback
    }

    interface SetWebViewCallback {
        fun webViewFinish()

    }

}