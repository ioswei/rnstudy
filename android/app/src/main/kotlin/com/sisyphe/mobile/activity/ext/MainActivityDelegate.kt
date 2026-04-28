package com.sisyphe.mobile.activity.ext

import android.app.ActivityManager
import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.FocusCardViewViewModel
import com.gaea.viewModel.PreferenceViewModel
import com.gaea.viewModel.WorkManagerViewModel
import com.igexin.sdk.PushManager
import com.js.register.JsContainer_app
import com.js.register.JsContainer_framework
import com.poseidon.Poseidon
import com.sensorsdata.analytics.android.sdk.SAConfigOptions
import com.sensorsdata.analytics.android.sdk.SensorsAnalyticsAutoTrackEventType
import com.sensorsdata.analytics.android.sdk.SensorsDataAPI
import com.sina.weibo.sdk.auth.AuthInfo
import com.sina.weibo.sdk.openapi.WBAPIFactory
import com.sisyphe.config.Env
import com.sisyphe.config.SisypheConfig
import com.sisyphe.framework.Cache
import com.sisyphe.framework.fonts.initTypeface
import com.sisyphe.gaea.pojo.response.DataAnalysisConfigResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.protocol.SplashSplashSdkInit
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.webview.api.SISWebManager
import com.sobot.chat.ZCSobotApi
import org.json.JSONObject
import java.util.Calendar

internal class MainActivityDelegate : IMainActivityDelegate {

    override fun Delegate.registerJsBridge(activity: AppCompatActivity) {
        SISWebManager.getInstance().apply {
            JsContainer_framework.register(this)
            JsContainer_app.register(this)
        }
    }

    override fun initSDK2MainActivity(activity: AppCompatActivity, preferenceViewModel: PreferenceViewModel, singleSensorsDataRequest: Boolean) {
        val activityManager = activity.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (info in activityManager.runningAppProcesses) {
            if (info.pid == android.os.Process.myPid() && activity.packageName == info.processName) {
                initTypeface(activity)
            }
            initSensorsData(context = activity, preferenceViewModel = preferenceViewModel)
            initSobotSDK(activity)
            initWeChat(activity)
            initSina(activity)
            initPush(activity)
        }
    }

    /**
     * 游客模式，之前的启动页初始化sdk修改到了主页
     */
    override fun initSplashSDK(activity: AppCompatActivity) {
        val sdkInit = SplashSplashSdkInit(activity)
        sdkInit.initAMap()
        sdkInit.initX5Core()
        sdkInit.initShortcut()
    }

    override fun getSystemTime(focusCardViewViewModel: FocusCardViewViewModel, activity: AppCompatActivity) {
        focusCardViewViewModel.getSystemTime().observe(activity) {
            if (null != it.response) {
                val systemTime = (it.response?.data ?: 0L) / 1000L
                val current = Calendar.getInstance().time.time / 1000L
                val timeDis = current - systemTime
                Poseidon.putLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, timeDis)
            }
        }
    }

    override fun updateDeviceId(workManagerViewModel: WorkManagerViewModel) {
        workManagerViewModel.updateDeviceId()
    }

    override fun initSensorsData(context: AppCompatActivity, preferenceViewModel: PreferenceViewModel) {//, singleRequest: Boolean) {
        preferenceViewModel.getDataAnalysisConfig().observe(context) { response ->
            when (response) {
                is RemoteWrapResponse.Success -> {
                    val config = response.response?.data ?: DataAnalysisConfigResponse.DataAnalysisConfig()
                    Poseidon.putObject(CommonConstant.SpKey.DATA_ANALYSIS_CONFIG, config)
                }

                is RemoteWrapResponse.Error -> {
                    val config = DataAnalysisConfigResponse.DataAnalysisConfig()
                    Poseidon.putObject(CommonConstant.SpKey.DATA_ANALYSIS_CONFIG, config)
                }
            }
            // 初始化配置
            val saServerUrl = when (SisypheConfig.ENV) {
                Env.DEV -> {
                    "https://collect.dev.sisyphe.tech:15443/app-sensorsdata-api/b9vx5tiv/sa"
                }

                Env.TEST -> {
                    "https://collect.test.sisyphe.tech:16443/app-sensorsdata-api/biiq6ipm/sa"
                }

                Env.PRE_PROD -> {
                    "https://collect.preprod.sisyphe.tech:17443/app-sensorsdata-api/4ka5np9r/sa"
                }

                Env.PRD -> {
                    "https://collect.sisyphe.top:18443/app-sensorsdata-api/ok9zim5q/sa"
                }

                else -> {
                    "https://collect.sisyphe.top:18443/app-sensorsdata-api/ok9zim5q/sa"
                }
            }

            val dataAnalysisConfig =
                Poseidon.getObject(CommonConstant.SpKey.DATA_ANALYSIS_CONFIG, DataAnalysisConfigResponse.DataAnalysisConfig::class.java) ?: DataAnalysisConfigResponse.DataAnalysisConfig()

            SensorsDataAPI.startWithConfigOptions(context.applicationContext, SAConfigOptions(saServerUrl).apply {
                enableTrackPageLeave(true, true)
                enableJavaScriptBridge(true)
                enableLog(SisypheConfig.DEBUG)
                setFlushInterval(dataAnalysisConfig.flushInterval)
                flushBulkSize = dataAnalysisConfig.flushBulkSize
                autoTrackEventType = SensorsAnalyticsAutoTrackEventType.APP_CLICK or
                        SensorsAnalyticsAutoTrackEventType.APP_START or
                        SensorsAnalyticsAutoTrackEventType.APP_END or
                        SensorsAnalyticsAutoTrackEventType.APP_VIEW_SCREEN
            })

            SensorsDataAPI.sharedInstance().trackAppInstall(JSONObject())
            trackUserId()
        }
    }

    override fun trackLocation(location: DoubleArray) {
        SensorsDataAPI.sharedInstance().setGPSLocation(location[0], location[1])
    }

    override fun trackUserProfile() {
        SensorsDataAPI.sharedInstance().profileSetOnce(JSONObject())
    }

    override fun trackUserId() {
        val userCode = Cache.userInfo?.userCode
        if (null != userCode) {
            SensorsDataAPI.sharedInstance().login(userCode)
        }
    }

    override fun clearUserId() {
        SensorsDataAPI.sharedInstance().logout()
    }

    /**
     * 初始化微信开放平台
     */
    private fun initWeChat(activity: AppCompatActivity) {
        com.sisyphe.framework.initWeChat(activity.application)
    }

    /**
     * 初始化Push
     */
    private fun initPush(activity: AppCompatActivity) {
        if (SisypheConfig.DEBUG) {
            PushManager.getInstance().setDebugLogger(activity.application) {}
        }
        PushManager.getInstance().initialize(activity.application)
    }

    /**
     * 初始化人工客服
     */
    private fun initSobotSDK(activity: AppCompatActivity) {
        ZCSobotApi.initSobotSDK(activity.application, activity.getString(R.string.lib_im_app_key), "")
    }

    /**
     * 初始化微博
     */
    private fun initSina(activity: AppCompatActivity) {
        val authInfo = AuthInfo(activity, CommonConstant.WEIBO_APP_ID, CommonConstant.REDIRECT_URL, CommonConstant.SCOPE)
        WBAPIFactory.createWBAPI(activity).apply {
            registerApp(activity.application, authInfo)
            setLoggerEnable(SisypheConfig.DEBUG)
        }
    }
}