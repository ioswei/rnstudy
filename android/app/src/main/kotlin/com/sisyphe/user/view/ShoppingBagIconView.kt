package com.sisyphe.user.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.constraintlayout.widget.ConstraintLayout
import com.lego.LegoBadge
import com.sisyphe.mobile.databinding.LibUserViewShoppingBagViewBinding


/**
 * 购物袋图标
 */
class ShoppingBagIconView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibUserViewShoppingBagViewBinding.inflate(LayoutInflater.from(context), this, true)


    init {
        binding.libUserViewShoppingBagViewCount.visibility = View.GONE
    }

    fun setCount(count: Int) {
        if (count > 0) {
            binding.libUserViewShoppingBagViewCount.setContent {
                Box(modifier = Modifier) {
                    LegoBadge(count.toString())
                }
            }
            binding.libUserViewShoppingBagViewCount.visibility = View.VISIBLE
        } else {
            binding.libUserViewShoppingBagViewCount.visibility = View.GONE
        }
    }
}