package com.sisyphe.framework

import com.sisyphe.authorization.PhoneAreaCode

/**
 * 手机号脱敏（支持港澳台）
 * @param phoneAreaCode 手机区号 [com.sisyphe.authorization.PhoneAreaCode]
 */
fun String.desensitization(phoneAreaCode: PhoneAreaCode): String {
    return when (phoneAreaCode) {
        PhoneAreaCode.MAINLAND -> {
            this.replaceRange(3..6, "****")
        }
        PhoneAreaCode.HK -> {
            this.replaceRange(2..5, "****")
        }
        PhoneAreaCode.MACAO -> {
            this.replaceRange(2..4, "***")
        }
        PhoneAreaCode.TAIWAN -> {
            this.replaceRange(2..5, "****")
        }
    }
}

fun String.trimPhoneNum(): String {
    return this.replace(" ", "")
}