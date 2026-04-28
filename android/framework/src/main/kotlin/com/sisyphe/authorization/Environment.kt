package com.sisyphe.authorization

enum class Environment(val host: String) {
    DEV("https://mobile.api.dev.sisyphe.tech"),
    TEST("https://mobile.api.test.sisyphe.tech"),
    PRE_PRD("https://mobile.api.preprod.sisyphe.tech"),
    PRD("https://mobile.api.sisyphe.cn")
}