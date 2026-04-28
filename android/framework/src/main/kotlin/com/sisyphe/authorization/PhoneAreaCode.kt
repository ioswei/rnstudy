package com.sisyphe.authorization

enum class PhoneAreaCode(var code: String, val alias: String) {
    MAINLAND("0086", "+86"),
    HK("0852", "+852"),
    MACAO("0853", "+853"),
    TAIWAN("0886", "+886"),
}