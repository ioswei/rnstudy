package com.sisyphe.mobile

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.sisyphe.framework.IOneKeyAddCartDialogGlue
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.FailedView.OnRefreshClickListener
import com.sisyphe.mobile.databinding.ActivityWebsiteBinding
import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast

@Route(path = Router.ActivityScope.websiteAct, name = "隐私协议通用 WebViewActivity")
class WebsiteActivity : AppCompatActivity() {

    @Autowired(name = Glue.oneKeyAddCartDialog)
    lateinit var oneClickAddCartDialogGlue: IOneKeyAddCartDialogGlue

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    @Autowired(name = CommonConstant.BundleKey.TITLE)
    @JvmField
    var title: String? = ""

    @Autowired(name = CommonConstant.BundleKey.TURN_URL)
    @JvmField
    var loadUrl: String? = null

    private val productViewModel: ProductViewModel by viewModels()

    private lateinit var binding: ActivityWebsiteBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWebsiteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        ARouter.getInstance().inject(this)

        binding.rlBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.tvTitle.text = title

        initWebView()

        binding.webview.loadUrl(loadUrl ?: "https://m.sisyphe.cn")

        dealFail()
    }

    private fun dealFail() {
        if (!networkAvailable()) {
            binding.libAppWebsiteFaile.apply {
                setRefreshShow(true)
                setFailedType(FailedView.FAILED_FAIL)
                setOnRefreshClickListener(object : OnRefreshClickListener {
                    override fun onRefresh() {
                        if (this@WebsiteActivity.networkAvailable()) {
                            binding.libAppWebsiteFaile.setFailedType(FailedView.FAILED_NORMAL)
                            binding.webview.reload()
                        } else {
                            toast("网络不可用，请稍后再试")
                        }
                    }
                })
            }
        }
    }

    private fun requestUuid() {
        binding.webview.evaluateJavascript("javascript:getH5Uuid()") {}
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun initWebView() {
        with(binding.webview) {
            setJsInterface(
                MarketingJsBridgeImpl(
                    activity = this@WebsiteActivity,
                    currentUrl = loadUrl ?: "https://m.sisyphe.cn",
                    scene = CommonConstant.Scene.PRINCE,
                    oneClickAddCartDialogGlue = oneClickAddCartDialogGlue,
                    skuBottomSheetGlue = skuBottomSheetGlue,
                    mFragmentManager = supportFragmentManager,
                    productViewModel = productViewModel,
                    onBackPressedCallbackListener = {
                        onBackPressedDispatcher.onBackPressed()
                    },
                )
            )

            webViewClient = object : WebViewClient() {

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                }

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    requestUuid()
                }

                override fun shouldOverrideUrlLoading(view: WebView, url: String?): Boolean {
                    super.shouldOverrideUrlLoading(view, url)
                    if (true == url?.endsWith("/h5/404.html")) {
                        view.loadUrl("${url}?hidden404Header=1")
                        return true
                    } else {
                        try {
                            if (true == url?.startsWith("weixin://") || true == url?.startsWith("alipays://") || true == url?.startsWith("tel://")) {
                                //类型我目前用到的是微信、支付宝、拨号 三种跳转方式，其他类型自加
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                startActivity(intent)
                                binding.webview.loadUrl(url)
                                return true
                            }
                            return false
                        } catch (e: Exception) {
                            view.loadUrl(url ?: "")
                            return false
                        }
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {

                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    if (this@WebsiteActivity.title.isNullOrEmpty()) {
                        if (!title.isNullOrEmpty()) {
                            binding.tvTitle.text = title
                        } else {
                            binding.tvTitle.text = view.title
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        binding.webview.onResume()
        super.onResume()
    }

    override fun onPause() {
        binding.webview.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        binding.webview.destroy()
        super.onDestroy()
    }
}