package com.sisyphe.config

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class Config(
    val apiUrl: Map<Env, Map<Domain, String>> = mapOf(
        Env.DEV to mapOf(
            Domain.HOME to "https://mobile.api.dev.sisyphe.tech",
            Domain.CDN to "https://oss-common.dev.sisyphe.tech",
        ),
        Env.TEST to mapOf(
            Domain.HOME to "https://mobile.api.test.sisyphe.tech",
            Domain.CDN to "https://oss-common.test.sisyphe.tech",
        ),
        Env.PRE_PROD to mapOf(
            Domain.HOME to "https://mobile.api.preprod.sisyphe.tech",
            Domain.CDN to "https://oss-app.preprod.sisyphe.tech",
        ),
        Env.PRD to mapOf(
            Domain.HOME to "https://mobile.api.sisyphe.cn",
            Domain.CDN to "https://oss-app.sisyphe.cn",
        ),
    ),
    var h5Url: String = "https://mobile.test.sisyphe.tech",
    var userCenterTrafficId: String = "101",
    var env: Env = Env.TEST,
    var sandBox: Boolean = false,
) : Parcelable

enum class Env {
    DEV,
    TEST,
    PRE_PROD,
    PRD
}

enum class Domain {
    HOME,
    CDN
}