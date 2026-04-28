package com.sisyphe.authorization

enum class ThirdPartCode(var code: String, var alias: String) {

    WE_CHAT("WEIXIN", "微信");

    companion object {
        fun getType(code: String): ThirdPartCode? {
            for (that in values()) {
                return if (that.code == code) {
                    that
                } else {
                    null
                }
            }
            return null
        }
    }

}