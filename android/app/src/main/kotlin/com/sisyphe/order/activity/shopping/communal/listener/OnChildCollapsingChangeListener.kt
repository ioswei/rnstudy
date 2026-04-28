package com.sisyphe.order.activity.shopping.communal.listener

import com.sisyphe.order.activity.shopping.communal.bean.ICartItem

interface OnChildCollapsingChangeListener {
    fun onGroupItemClickCollapsibleChild(beans: List<ICartItem?>?, position: Int)
}