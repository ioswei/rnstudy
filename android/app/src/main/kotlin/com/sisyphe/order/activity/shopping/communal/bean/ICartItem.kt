package com.sisyphe.order.activity.shopping.communal.bean

interface ICartItem {
    var isChecked: Boolean
    var isManager: Boolean
    var itemId: Long
    var itemType: Int
    var isCollapsing: Boolean

    companion object {
        /**
         * 优惠活动头部
         */
        const val TYPE_GROUP = 1

        /**
         * 优惠活动商品内容
         */
        const val TYPE_CHILD = 2
        const val TYPE_INVALID_TITLE = 3
        const val TYPE_GRID_TITLE = 4
        const val TYPE_GRID = 5
        const val TYPE_CHILD_EMPTY = 6

        /**
         * 组合商品头部
         */
        const val TYPE_COMBINATION_HEAD = 7

        /**
         * 组合商品内容
         */
        const val TYPE_COMBINATION_BODY = 8

        /**
         * 组合商品尾部
         */
        const val TYPE_COMBINATION_FOOT = 9

        /**
         * 换购||赠品||激励
         */
        const val TYPE_GIFT = 10
    }
}