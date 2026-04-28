package com.sisyphe.mobile

import android.content.Intent
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.launcher.ARouter
import com.js.register.JsContainer_app
import com.js.register.JsContainer_framework
import com.poseidon.Poseidon
import com.sisyphe.authorization.Authorization
import com.sisyphe.config.SisypheConfig
import com.sisyphe.framework.inject.IExternalInject
import com.sisyphe.login.LoginUtils
import com.sisyphe.mobile.component.SplashComponent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getMacAddress
import com.sisyphe.ui.OneKeyLoginUtils
import com.sisyphe.ui.ThirdPartUtils
import com.sisyphe.webview.api.SISWebManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


/**
 * 这个类主要是js换起app
 * 通过使用Scheme协议打开App
 * 目前网页换起APP基本通过SchemeActivity打开
 */
@AndroidEntryPoint
class SchemeActivity : AppCompatActivity() {

    @Inject
    lateinit var externalInject: IExternalInject

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT,
                detectDarkMode = { true }),
        )
        setContent {
            SplashComponent()
        }

        initAuthorization()
        registerJsBridge()

        // OPPO渠道推送会通过Scheme进入，所以此处将信息重新发送到首页处理
        val payload = intent?.getStringExtra("payload")
        if (!payload.isNullOrEmpty()) {
            ARouter.getInstance()
                .build(Router.ActivityScope.MAIN_ACTIVITY)
                .withString("payload", payload)
                .navigation()
        } else if (intent?.data?.scheme == "sisyphe") {
            //大前端通用路由。格式为sisyphe://v1/culturalActivity/detail
            val query = intent.data?.query
            // convert query to Bundle: activityId=1440844884925165569
            val bundle = query?.split("&")?.associate {
                val pair = it.split("=")
                pair[0] to pair[1]
            }?.let {
                Bundle().apply {
                    it.forEach { (key, value) ->
                        putString(key, value)
                    }
                }
            }
            intent.data?.path.apply {
                ARouter.getInstance()
                    .build(Router.ActivityScope.MAIN_ACTIVITY)
                    .withString("path", this)
                    .withBundle("query", bundle)
                    .navigation()
            }
        } else if (intent?.data?.host == "m.sisyphe.cn") {//Deep Link，暂不支持，先写着
            val query = intent.data?.query
            val bundle = query?.split("&")?.map {
                val pair = it.split("=")
                pair[0] to pair[1]
            }?.toMap()?.let {
                Bundle().apply {
                    it.forEach { (key, value) ->
                        putString(key, value)
                    }
                }
            }
            intent.data?.path.apply {
                // remove the first path component. for example /v1/culturalActivity/detail => /culturalActivity/detail
                val path = this?.substring(this.indexOf("/"))
                ARouter.getInstance()
                    .build(Router.ActivityScope.MAIN_ACTIVITY)
                    .withString("path", path)
                    .withBundle("query", bundle)
                    .navigation()
            }
        } else {
            externalInject.inject(intent)
        }
        lifecycleScope.launch {
            delay(1000)
            withContext(Dispatchers.Main) {
                finish()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        initAuthorization()
        registerJsBridge()
        externalInject.inject(intent)

        lifecycleScope.launch {
            delay(1000)
            withContext(Dispatchers.Main) {
                finish()
            }
        }
    }

    private fun registerJsBridge() {
        SISWebManager.getInstance().apply {
            JsContainer_framework.register(this)
            JsContainer_app.register(this)
        }
    }

    /**
     * 初始化登录组件
     */
    private fun initAuthorization() {
        Authorization.init(
            appId = SisypheConfig.USER_CENTER_TRAFFIC_ID,
            environment = SisypheConfig.ENV,
            thirdPartBlock = {},
            oneKeyBlock = {}
        )
        Poseidon.putString(CommonConstant.SpKey.PRINCE_GIO_FROM_KEY, "")
        Poseidon.putString(CommonConstant.ANDROID_ID, getMacAddress(this))
        try {
            LoginUtils.init(this.application, SisypheConfig.DEBUG)
            ThirdPartUtils.init(this, SisypheConfig.DEBUG)
            OneKeyLoginUtils.init(this, SisypheConfig.DEBUG)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}