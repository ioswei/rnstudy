package com.sisyphe.order.activity.shopping

/**
 * 活动类型
 */
enum class ActionType(val type: String) {

    /**
     * 满减满折
     */
    TYPE_DISCOUNT("REACH_MINUS_REACH_DISCOUNT"),

    /**
     * 每满
     */
    TYPE_EACH("EACH_REACH"),

    /**
     * 换购
     */
    TYPE_SWAP("EXCHANGE_PURCHASE"),

    /**
     * 满赠
     */
    TYPE_GIFT("REACH_GIFT"),

    /**
     * 每满赠
     */
    TYPE_EACH_GIFT("EACH_REACH_GIFT"),
}