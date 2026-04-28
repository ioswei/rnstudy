package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.animation.TranslateAnimation
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketViewThemeSearchBookSwitchBinding
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon

/**
 * 开关 主题找书-主题-按钮选择开关
 */

class ThemeSearchBookSwitchView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private var blockEvent: (Boolean) -> Unit = {}
    private var mIsChooseFirst = true
    private val binding: LibMarketViewThemeSearchBookSwitchBinding


    init {
        binding =
            LibMarketViewThemeSearchBookSwitchBinding.inflate(LayoutInflater.from(context), this, true)
        initView()
    }


    private fun initView() {
        binding.root.setOnClickListener {
            mIsChooseFirst = !mIsChooseFirst
            executeViewAnim()
        }
    }


    /**
     * 执行动画
     */
    private fun executeViewAnim() {
        blockEvent.invoke(mIsChooseFirst)
        binding.libMarketViewThemeSearchBookSwitchThemeTvBg.startAnimation(transferAnim(mIsChooseFirst))
        changeImgBg()
    }


    private fun changeImgBg() {
        if (mIsChooseFirst) {
            binding.libMarketViewThemeSearchBookSwitchThemeImgBg.setImageResource(R.mipmap.lib_market_view_theme_search_book_switch_theme_select_bg)
            binding.libMarketViewThemeSearchBookSwitchMarketImgBg.setImageResource(R.mipmap.lib_market_view_theme_search_book_switch_market_bg)
        } else {
            binding.libMarketViewThemeSearchBookSwitchThemeImgBg.setImageResource(R.mipmap.lib_market_view_theme_search_book_switch_theme_bg)
            binding.libMarketViewThemeSearchBookSwitchMarketImgBg.setImageResource(R.mipmap.lib_market_view_theme_search_book_switch_market_select_bg)
        }
        if (!Poseidon.getBoolean(CommonConstant.BundleKey.IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK, false)) {
            Poseidon.putBoolean(CommonConstant.BundleKey.IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK, true)
        }
    }


    fun chooseIndex(position: Int) {
        mIsChooseFirst = position == 0
        executeViewAnim()
    }


    private fun transferAnim(isChooseFirst: Boolean): TranslateAnimation {
        val translateAnimation = if (isChooseFirst) {
            TranslateAnimation(binding.libMarketViewThemeSearchBookSwitchThemeTvBg.width.toFloat(), 0f, 0f, 0f)
        } else {
            TranslateAnimation(0f, binding.libMarketViewThemeSearchBookSwitchThemeTvBg.width.toFloat(), 0f, 0f)
        }
        translateAnimation.duration = 500
        translateAnimation.fillAfter = true
        return translateAnimation
    }


    fun setChangeListenerEvent(blockEvent: (Boolean) -> Unit) {
        this.blockEvent = blockEvent
    }
}