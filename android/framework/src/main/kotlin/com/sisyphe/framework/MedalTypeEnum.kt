package com.sisyphe.framework

class MedalTypeEnum {

    /**
     * 勋章类型
     * 目前仅有2种 30周年或者其他
     */
    enum class SourceType(val code: String, val nick: String) {

        THIRTY_YEAR("30th", "30周年"),

        OTHER("other", "423或者其他"),
    }
}