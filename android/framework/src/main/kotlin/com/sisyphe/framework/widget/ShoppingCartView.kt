package com.sisyphe.framework.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.poseidon.Poseidon
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkViewShoppingCartBinding
import com.sisyphe.framework.view.ShoppingCartImageView
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope

/**
 * 购物车互动按钮
 */
@AndroidEntryPoint
class ShoppingCartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context), CoroutineScope by MainScope() {

    private var binding: LibFrameworkViewShoppingCartBinding? = null

    init {
        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT)
        binding = LibFrameworkViewShoppingCartBinding.inflate(LayoutInflater.from(context), this, true)

        setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.shoppingCart)
                .navigation()
        }
    }

    /**
     * 设置购物车颜色
     */
    fun setShoppingCartColor(color: Int) {
        binding?.libFrameworkViewShoppingCartContentIco?.apply {
            setColor(ShoppingCartImageView.ParamsType.CUSTOM)
            setColorFilter(color)
        }
    }

    /**
     * 设置数据
     */
    fun setData(count: Int = 0) {
        binding?.libFrameworkViewShoppingCartContentNum?.setBadgeText(count)
    }

    /**
     * 刷新购物车数据
     */
    fun refreshData() {
        requestShoppingCartCount()
    }

    /**
     * 获取购物车商品数量
     */
    private fun requestShoppingCartCount() {
        // 获取购物车数量，因为购物车数量需要在界面现实是刷新，所以写在这里
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isNotEmpty()) {
            shoppingCartViewModel.getShoppingCartNumber().observeForever { wrapResponse ->
                val response = wrapResponse.response
                if (null != response) {
                    setData(count = response.data)
                } else {
                    setData(count = 0)
                }
            }
        } else {
            setData(count = 0)
        }
    }

}