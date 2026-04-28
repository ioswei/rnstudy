package com.sisyphe.framework

@Deprecated("废弃，使用新枚举")
class StoreTypeEnum {

    /**
     * 店铺类型
     */
    enum class SourceType(val code: String) {
        /**
         * GREEN 绿标店
         */
        Green("GREEN"),

        /**
         * RED 红标店
         */
        Red("RED"),

        /**
         * BLACK 黑标店
         */
        Black("BLACK"),
    }
}