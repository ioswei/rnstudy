package com.sisyphe.order.activity.shopping.communal.bean

interface IGroupItem<CHILD : IChildItem?> : ICartItem {
    var childs: MutableList<CHILD>?
}