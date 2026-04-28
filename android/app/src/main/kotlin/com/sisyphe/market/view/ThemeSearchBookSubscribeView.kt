package com.sisyphe.market.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketViewThemeSearchBookSubscribeBinding

/**
 * 主题找书-订阅控件
 */

class ThemeSearchBookSubscribeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private var mBlockEvent: (Boolean) -> Unit = {}
    private var mIsSubscribe = false
    private val mBinding: LibMarketViewThemeSearchBookSubscribeBinding
    private lateinit var mContext: Context

    init {
        mBinding =
            LibMarketViewThemeSearchBookSubscribeBinding.inflate(LayoutInflater.from(context), this, true)
        initView()
    }


    private fun initView() {
        mBinding.root.setOnClickListener {
            if (LoginJumpUtils.isLoginJump(mContext, true)) {
                mBlockEvent.invoke(mIsSubscribe)
            }
        }
    }


    /**
     * 设置订阅状态
     */
    fun setIsSubscribe(isSubscribe: Boolean, context: Context) {
        mIsSubscribe = isSubscribe
        mContext = context
        //当前已订阅
        if (isSubscribe) {
            isSubscribe()
        } else {
            isUnSubscribe()
        }

    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun isSubscribe() {
        mBinding.libMarketActivityThemeBookSearchThemeListSubscriptionConstraintLayout.background = mContext.getDrawable(
            R.drawable.lib_market_activity_theme_book_search_theme_list_unsubscription_bg
        )
        mBinding.libMarketActivityThemeBookSearchThemeListSubscriptionText.text = "已订阅"
        mBinding.libMarketActivityThemeBookSearchThemeListSubscriptionText.setTextColor(Color.parseColor("#999999"))
        mBinding.libMarketActivityThemeBookSearchThemeListSubscriptionImgBg.setImageResource(R.mipmap.lib_market_activity_theme_book_search_theme_list_subscription_bg)
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun isUnSubscribe() {
        //当前未订阅
        mBinding.libMarketActivityThemeBookSearchThemeListSubscriptionConstraintLayout.background = mContext.getDrawable(
            R.drawable.lib_market_activity_theme_book_search_theme_list_subscription_bg
        )
        mBinding.libMarketActivityThemeBookSearchThemeListSubscriptionText.setTextColor(Color.parseColor("#FFFFFF"))
        mBinding.libMarketActivityThemeBookSearchThemeListSubscriptionText.text = "订阅"
        mBinding.libMarketActivityThemeBookSearchThemeListSubscriptionImgBg.setImageResource(R.mipmap.lib_market_activity_theme_book_search_theme_list_unsubscription_bg)
    }


    /**
     * 订阅状态回调
     */
    fun setChangeListenerEvent(blockEvent: (Boolean) -> Unit) {
        this.mBlockEvent = blockEvent
    }
}