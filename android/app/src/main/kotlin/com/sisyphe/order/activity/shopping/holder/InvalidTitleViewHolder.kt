package com.sisyphe.order.activity.shopping.holder

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemOtherBinding
import com.sisyphe.order.activity.shopping.communal.holder.CartViewHolder
import com.sisyphe.order.activity.shopping.listener.SimpleToShoppingCartItemListener
import com.sisyphe.order.fragment.shopping.adapter.ShoppingCartAdapter

class InvalidTitleViewHolder(val binding: LibOrderShoppingCartFragmentItemOtherBinding) : CartViewHolder(binding.root, -1) {

    private var itemListener: SimpleToShoppingCartItemListener? = null

    fun refreshData(listener: SimpleToShoppingCartItemListener?) {
        this.itemListener = listener
        binding.libOrderFragmentShoppingCartGroupOtherCollect.setRepeatClickListener {
            itemListener?.onCollectionToInvalid(
                (bindingAdapter as ShoppingCartAdapter).getAllInvalidProducts()
            )
        }
        binding.libOrderFragmentShoppingCartGroupOtherDel.setRepeatClickListener {
            itemListener?.onDelToToInvalid(
                (bindingAdapter as ShoppingCartAdapter).getAllInvalidProducts()
            )
        }
    }
}