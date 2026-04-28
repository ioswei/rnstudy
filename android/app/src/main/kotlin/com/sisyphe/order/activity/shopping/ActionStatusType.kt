package com.sisyphe.order.activity.shopping

/**
 * 活动状态类型
 */
enum class ActionStatusType(val type: String) {
    /**
     * 去凑单
     */
    TYPE_SELECTABLE("SELECTABLE"),

    /**
     * 满足条件-可用
     * 再逛逛/重新换购/选满赠商品
     */
    TYPE_USABLE("USABLE"),

    /**
     * 满足条件-已选（可以换购）
     * 再逛逛/重新换购/选满赠商品
     */
    TYPE_SELECTED("SELECTED"),

    /**
     * 满足条件-再逛逛
     * 再逛逛
     */
    TYPE_USABLE_OTHER("SELECTABLE_OTHER"),

    /**
     * 满足条件-去换购
     * 去换购
     */
    TYPE_USABLE_SWAP_DO("SELECTABLE_SWAP_DO"),

    /**
     * 满足条件-重新换购
     * 重新换购
     */
    TYPE_USABLE_SWAP_AGAIN("SELECTABLE_SWAP_AGAIN"),

    /**
     * 满足条件-选满赠商品
     * 选满赠商品
     */
    TYPE_USABLE_GIFT("SELECTABLE_GIFT")

}