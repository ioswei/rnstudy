package com.sisyphe.config

import android.app.Application
import com.poseidon.Poseidon
import com.sisyphe.config.Config
import com.sisyphe.toolkit.CommonConstant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope

object SisypheConfig : CoroutineScope by MainScope() {

    const val DEBUG = true

    var ENV = Env.TEST
        internal set
        get() {
            return getConfig().env
        }

    internal fun getDomainUrl() = getConfig().apiUrl[ENV]

    val API_URL = getDomainUrl()?.get(Domain.HOME) ?: "https://mobile.api.test.sisyphe.tech"

    var H5_URL = "https://mobile.test.sisyphe.tech"
        internal set
        get() {
            return getConfig().h5Url
        }

    var USER_CENTER_TRAFFIC_ID = "101"
        internal set
        get() {
            return getConfig().userCenterTrafficId
        }

    var SAND_BOX = false
        internal set
        get() {
            return getConfig().sandBox
        }

    fun init(context: Application) {
        Poseidon.init(context)
    }

    private fun getConfig(): Config {
        return Poseidon.getObject(CommonConstant.SpKey.ENVIRONMENT_CONFIG, Config::class.java) ?: Config()
    }
}