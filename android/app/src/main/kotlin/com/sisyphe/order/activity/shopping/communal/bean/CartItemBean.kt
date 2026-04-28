package com.sisyphe.order.activity.shopping.communal.bean

open class CartItemBean : ICartItem {
    override var isChecked = false
    override var isManager = false
    override var itemType = 0
    override var itemId: Long = 0
    override var isCollapsing = false
}