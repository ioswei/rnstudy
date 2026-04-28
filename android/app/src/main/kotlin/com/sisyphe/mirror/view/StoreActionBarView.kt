package com.sisyphe.mirror.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.mobile.R
import com.sisyphe.mirror.fragment.sealed.StoreType
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreActionBarBinding
import com.sisyphe.toolkit.roundPx

/**
 * 镜像店顶部 ActionBar
 */
class StoreActionBarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding by lazy { LibMirrorLayoutStoreActionBarBinding.inflate(LayoutInflater.from(context), this) }

    private val lightSearchDrawable by lazy { ResourcesCompat.getDrawable(resources, R.drawable.lib_mirror_ic_search_light, null) }

    private val darkSearchDrawable by lazy { ResourcesCompat.getDrawable(resources, R.drawable.lib_mirror_ic_search_dark, null) }

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, statusBarHeight() + 44.roundPx())
        setThemeLight()
    }

    /**
     * 设置标头样式
     */
    fun setStoreType(storeType: StoreType) {
        when (storeType) {
            StoreType.RedLabel -> {
                binding.root.setBackgroundColor(Color.parseColor("#710C00"))
                setThemeDark()
            }

            StoreType.GreenLabel -> {
                binding.root.setBackgroundColor(Color.parseColor("#055621"))
                setThemeDark()
            }

            StoreType.BlackLabel -> {
                binding.root.setBackgroundColor(Color.parseColor("#1E1E1E"))
                setThemeDark()
            }
        }
    }

    private fun setThemeDark() {
        binding.libMirrorLayoutStoreDetailActionBarNavBack.setImageResource(R.drawable.lib_mirror_ic_icon_navbar_back)
        binding.libMirrorLayoutStoreDetailActionBarSearchBar.apply {
            setTextColor(Color.WHITE)
            lightSearchDrawable?.apply { setBounds(0, 0, minimumWidth, minimumHeight) }
            setCompoundDrawables(lightSearchDrawable, null, null, null)
            setBackgroundResource(R.drawable.lib_mirror_store_shape_search_dark)
        }
        binding.libMirrorLayoutStoreDetailActionBarShoppingCart.setImageResource(R.drawable.lib_mirror_ic_shopping_cart_light)
    }

    private fun setThemeLight() {
        binding.root.setBackgroundColor(Color.WHITE)
        binding.libMirrorLayoutStoreDetailActionBarNavBack.setImageResource(R.drawable.lib_mirror_ic_nav_back_dark)
        binding.libMirrorLayoutStoreDetailActionBarSearchBar.apply {
            setTextColor(Color.parseColor("#999999"))
            darkSearchDrawable?.apply { setBounds(0, 0, minimumWidth, minimumHeight) }
            setCompoundDrawables(darkSearchDrawable, null, null, null)
            setBackgroundResource(R.drawable.lib_mirror_store_shape_search_light)
        }
        binding.libMirrorLayoutStoreDetailActionBarShoppingCart.setImageResource(R.drawable.lib_mirror_ic_shopping_cart_dark)
    }

    fun setOnActionListener(onActionListener: OnActionListener) {
        binding.libMirrorLayoutStoreDetailActionBarNavBack.setOnClickListener { onActionListener.onNavBackClick() }
        binding.libMirrorLayoutStoreDetailActionBarSearchBar.setOnClickListener { onActionListener.onSearchBarClick() }
        binding.libMirrorLayoutStoreDetailActionBarShoppingCart.setOnClickListener { onActionListener.onShoppingCartClick() }
    }

    interface OnActionListener {
        fun onNavBackClick()
        fun onSearchBarClick()
        fun onShoppingCartClick()
    }

}