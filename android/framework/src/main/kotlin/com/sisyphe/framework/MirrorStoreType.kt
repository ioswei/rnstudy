package com.sisyphe.framework

enum class MirrorStoreType(val type: Int, val alias: String) {
    /**
     * 问闻书店
     */
    WinWill(0, "问闻书店"),

    /**
     * 标准店
     */
    Standard(1, "标准店"),

    /**
     * 旅行店
     */
    Travel(2, "旅行店")
}