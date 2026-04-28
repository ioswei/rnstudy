package com.sisyphe.config

import android.app.Application
import android.content.Context
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope

object SisypheConfig : CoroutineScope by MainScope() {


    const val DEBUG = false

    const val API_URL = "https://mobile.api.sisyphe.cn"

    val ENV = Env.PRD

    const val H5_URL = "https://mobile.sisyphe.cn"

    const val USER_CENTER_TRAFFIC_ID = "101"

    fun init(context: Application) {
        MMKV.initialize(context)
        MMKV.defaultMMKV().clearMemoryCache()
    }

    fun switchEnvironment(context: Context) {

    }
}