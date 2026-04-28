package com.sisyphe.user.activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.webkit.JavascriptInterface
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.hybrid.JsBridge

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.toolkit.webToLink
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityLogoutProtocolBinding
import com.sisyphe.user.event.CloseApplyLogoutEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject

@Route(path = Router.ActivityScope.logoutProtocol, name = "账号注销协议页面")
class LogoutProtocolActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.HYBRID_TITLE)
    @JvmField
    var title: String? = null

    @Autowired(name = CommonConstant.BundleKey.HYBRID_URL)
    lateinit var protocolUrl: String

    lateinit var binding: LibUserActivityLogoutProtocolBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityLogoutProtocolBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(R.color.lib_user_white)
        statusBarLightModeFullScreen()

        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        if (!this.networkAvailable()) {
            binding.layoutNetFailed.root.visibility = View.VISIBLE
        }

        binding.libUserActivityLogoutProtocolTitle.text = title ?: "注销账号"

        binding.libUserActivityLogoutProtocolNavBack.setOnClickListener { onBackPressed() }

        initWebView()
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: CloseApplyLogoutEvent) {
        onBackPressed()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun initWebView() {
        with(binding.libUserActivityLogoutProtocolWebView) {
            setJsInterface(JsIntegration())
            loadUrl(protocolUrl)
        }
    }

    inner class JsIntegration : JsBridge {

        @JavascriptInterface
        fun toLink(content: String?) {
            if (true == content?.isNotEmpty()) {
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        val jsonObject = JSONObject(content.urlDecode())
                        withContext(Dispatchers.Main) {
                            webToLink(jsonObject)
                        }
                    }
                }
            }
        }
    }


}