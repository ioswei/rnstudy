package com.sisyphe.order.activity.shopping.holder

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.shopping.bean.CombinationHeadStyle
import com.sisyphe.order.activity.shopping.bean.ShopBean
import com.sisyphe.order.activity.shopping.communal.holder.CartViewHolder
import com.sisyphe.order.activity.shopping.listener.SimpleToShoppingCartItemListener
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemCombinationHeadBinding
import com.sisyphe.toolkit.roundPx

/**
 * 组合商品头部
 */
class CombinationHeadViewHolder(val binding: LibOrderShoppingCartFragmentItemCombinationHeadBinding) :
    CartViewHolder(binding.root, binding.libOrderFragmentShoppingCartCombinationHeadCheckbox.id) {

    private var itemListener: SimpleToShoppingCartItemListener? = null
    private var shopBean: ShopBean? = null

    init {
        binding.libOrderFragmentShoppingCartCombinationHeadCheckbox.visibility = View.VISIBLE
        binding.libOrderFragmentShoppingCartCombinationHeadSwitch.visibility = View.GONE
        binding.libOrderFragmentShoppingCartCombinationHeadSwitch.apply {
            setRepeatClickListener {
                shopBean?.product?.let { itemListener?.onActionSwitch(it) }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    fun refreshData(shopBean: ShopBean, listener: SimpleToShoppingCartItemListener?) {
        this.itemListener = listener
        this.shopBean = shopBean
        shopBean.product?.let { productBean ->
            binding.libOrderFragmentShoppingCartCombinationHeadType.text = "组合商品"
            binding.libOrderFragmentShoppingCartCombinationHeadName.text = productBean.skuName
            setBgStyle(shopBean.combinationHeadStyle)
            if (productBean.isInvalid) {
                /* 失效区商品 */
                mCheckBox?.isEnabled = false
            } else {
                mCheckBox?.isEnabled = true
                //显示选中状态(0否 1是)
                mCheckBox?.isChecked = productBean.chooseStatus != 0
                /**
                 * 商品勾选状态设置
                 */
                mCheckBox?.setRepeatClickListener {
                    shopBean.product?.let { itemListener?.onCheckStatus(mCheckBox?.isChecked == true, it) }
                }
                if (productBean.goodsActivityCount > 1) {
                    binding.libOrderFragmentShoppingCartCombinationHeadSwitch.visibility = View.VISIBLE
                } else {
                    binding.libOrderFragmentShoppingCartCombinationHeadSwitch.visibility = View.GONE
                }
            }
        }
    }

    private fun setBgStyle(combinationHeadStyle: CombinationHeadStyle) {
        binding.root.apply {
            (layoutParams as GridLayoutManager.LayoutParams).apply {
                setMargins(8f.roundPx(), 0, 8f.roundPx(), 0)
            }
            setBackgroundColor(Color.parseColor("#FFFFFF"))
            when (combinationHeadStyle) {
                CombinationHeadStyle.HAS_NOT_ACTIVITY -> {
                    setPadding(12f.roundPx(), 12f.roundPx(), 12f.roundPx(), 12f.roundPx())
                }

                CombinationHeadStyle.HAS_ACTIVITY_FIRST -> {
                    setPadding(12f.roundPx(), 16f.roundPx(), 12f.roundPx(), 12f.roundPx())
                }

                CombinationHeadStyle.HAS_ACTIVITY_OTHER -> {
                    setPadding(12f.roundPx(), 12f.roundPx(), 12f.roundPx(), 12f.roundPx())
                }

                CombinationHeadStyle.FAILURE_ZONE -> {
                    setBackgroundResource(R.drawable.lib_order_shopping_cart_item_ic_corner_shape_white_top)
                    (layoutParams as GridLayoutManager.LayoutParams).apply {
                        setMargins(8f.roundPx(), 12f.roundPx(), 8f.roundPx(), 0)
                    }
                    setPadding(12f.roundPx(), 16f.roundPx(), 12f.roundPx(), 12f.roundPx())
                }
            }
        }
    }

}
