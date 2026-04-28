package com.sisyphe.order.activity.shopping.communal.bean

open class GroupItemBean : CartItemBean(), IGroupItem<ChildItemBean?> {
    override var childs: MutableList<ChildItemBean?>? = null
}