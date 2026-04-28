package com.sisyphe.login

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibLoginActivityAgreementWebsiteBinding
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.toolkit.CommonConstant

/**
 * 用户协议/隐私
 */
@Route(path = LoginRouter.agreement, name = "用户协议/隐私")
internal class AgreementWebsiteActivity : AppCompatActivity(), View.OnClickListener {
    private var mainBinding: LibLoginActivityAgreementWebsiteBinding? = null

    private var mBack: ImageView? = null
    private var mTitle: TextView? = null
    private var mWebview: WebView? = null

    @Autowired(name = CommonConstant.BundleKey.TURN_URL)
    @JvmField
    var loadUrl: String = "https://m.sisyphe.cn"

    @Autowired(name = CommonConstant.BundleKey.TITLE)
    @JvmField
    var webTitle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibLoginActivityAgreementWebsiteBinding.inflate(layoutInflater)
        setContentView(mainBinding?.root)
        ARouter.getInstance().inject(this)

        initView()
    }

    private fun initView() {
        mBack = mainBinding?.libLoginAgreementWebsiteBack
        mTitle = mainBinding?.libLoginAgreementWebsiteTitle
        mWebview = mainBinding?.libLoginAgreementWebsiteWebview

        mWebview?.let { initWebView(it) }
        mWebview?.loadUrl(loadUrl)

        setOnclickListener()
    }

    private fun setOnclickListener() {
        mBack?.setRepeatClickListener(this)
    }

    override fun onClick(view: View) {
        if (view.id == R.id.lib_login_agreement_website_back) {
            finish()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun initWebView(webView: WebView) {
        webView.settings.domStorageEnabled = true
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                webView.loadUrl(url)
                return true
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                if ("" == webTitle) {
                    mTitle?.text = view.title
                } else {
                    mTitle?.text = webTitle
                }
            }
        }
    }

    override fun onDestroy() {
        mainBinding = null
        super.onDestroy()
        mWebview?.destroy()
    }
}