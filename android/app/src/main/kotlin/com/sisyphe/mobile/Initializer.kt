package com.sisyphe.mobile

import android.app.Application
import com.sisyphe.config.SisypheConfig
import com.tencent.bugly.crashreport.CrashReport

/**
 * 初始化器
 */
object Initializer {
    private const val BUGLY_APP_ID = "34c2b0e236"
    private const val BUGLY_TEST_APP_ID = "6a07866ec5"
    private const val BUGLY_PRO_APP_ID = ""
    private const val BUGLY_PRO_APP_KEY = ""

    fun init(application: Application) {
        initBugly(application)
    }

    private fun initBugly(application: Application) {
        var buglyId = if (SisypheConfig.DEBUG) {
            BUGLY_TEST_APP_ID
        } else {
            BUGLY_APP_ID
        }
        CrashReport.setIsDevelopmentDevice(application, SisypheConfig.DEBUG)
        CrashReport.initCrashReport(application, buglyId, SisypheConfig.DEBUG)
    }


}