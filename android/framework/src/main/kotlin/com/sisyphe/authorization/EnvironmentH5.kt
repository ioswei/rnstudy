package com.sisyphe.authorization

enum class EnvironmentH5(val host: String) {
    DEV("https://mobile.dev.sisyphe.tech"),
    TEST("https://mobile.test.sisyphe.tech"),
    PRE_PRD("https://mobile.preprod.sisyphe.tech"),
    PRD("https://mobile.sisyphe.cn")
}