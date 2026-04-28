package com.sisyphe.order.activity.shopping.communal.holder

import android.view.View
import android.widget.CheckBox
import androidx.annotation.IdRes
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.order.activity.shopping.communal.bean.ICartItem

open class CartViewHolder(itemView: View, @IdRes checkboxId: Int = -1) : RecyclerView.ViewHolder(itemView) {

    var mCheckBox: CheckBox? = null

    private var mICartItem: ICartItem? = null

    init {
        if (checkboxId != -1) {
            mCheckBox = itemView.findViewById(checkboxId)
        }
    }

    fun bindData(iCartItem: ICartItem?) {
        mICartItem = iCartItem
    }

}