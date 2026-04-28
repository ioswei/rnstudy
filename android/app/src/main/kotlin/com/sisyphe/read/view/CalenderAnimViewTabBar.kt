package com.sisyphe.read.view

import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.TranslateAnimation
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.poseidon.Poseidon
import com.sisyphe.mobile.databinding.LibReadViewCalendarAnimTabbarViewBinding
import com.sisyphe.toolkit.CommonConstant


/**
 * 日历
 * 顶部选择器
 */
class CalenderAnimViewTabBar @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private var blockEvent: (Boolean) -> Unit = {}
    private var mIsChooseFirst = true
    private val mBinding: LibReadViewCalendarAnimTabbarViewBinding =
        LibReadViewCalendarAnimTabbarViewBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * 当前是否是首次显示生肖版，重置ui
     */
    private var mIsResetUi = false

    private var mUserIsClick = false


    init {
        initView()
    }


    private fun initView() {
        mBinding.libReadViewCalendarAnimTabbarViewTv0.setOnClickListener {
            if (!mIsChooseFirst) {
                mUserIsClick = true
                mIsChooseFirst = true
                executeViewAnim()
            }
        }

        mBinding.libReadViewCalendarAnimTabbarViewTv1.setOnClickListener {
            if (mIsChooseFirst) {
                mUserIsClick = true
                mIsChooseFirst = false
                executeViewAnim()
            }
        }
        mUserIsClick = false
    }


    /**
     * 执行动画
     */
    private fun executeViewAnim(isShowAnim: Boolean = true) {
        blockEvent.invoke(mIsChooseFirst)
        mBinding.libReadViewCalendarAnimTabbarViewBg.startAnimation(
            transferAnim(
                mIsChooseFirst,
                isShowAnim
            )
        )
        changeImgBg()
    }


    private fun changeImgBg() {
        if (mIsChooseFirst) {
            mBinding.libReadViewCalendarAnimTabbarViewTv0.setTextColor(Color.parseColor("#046626"))
            mBinding.libReadViewCalendarAnimTabbarViewTv1.setTextColor(Color.parseColor("#BFFFFFFF"))
        } else {
            mBinding.libReadViewCalendarAnimTabbarViewTv0.setTextColor(Color.parseColor("#BFFFFFFF"))
            mBinding.libReadViewCalendarAnimTabbarViewTv1.setTextColor(Color.parseColor("#000000"))
        }
        if (!Poseidon.getBoolean(
                CommonConstant.BundleKey.IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK,
                false
            )
        ) {
            Poseidon.putBoolean(CommonConstant.BundleKey.IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK, true)
        }
        saveTheme()
    }

    /**
     * 只有第一次初始化的时候会执行
     */
    fun chooseIndex(position: Int) {
        mIsChooseFirst = position == 0
        executeViewAnim()
    }


    fun chooseIndex(isFirst: Boolean) {
        val saveText: Int = if (isFirst) {
            0
        } else {
            1
        }
        chooseIndex(saveText)
    }


    /**
     * 从未显示并且已经切换到生肖版了，那么ui需要重置
     * mBinding.libReadViewCalendarAnimTabbarViewBg.visibility = View.VISIBLE 目的为了显示出来没这么突兀
     * 因为默认是bg是显示在普通版的
     */
    fun resetUi() {
        if (!mIsResetUi && !mIsChooseFirst) {
            //仅首次且为生肖版的时候会执行
            Handler(Looper.getMainLooper()).post {
                executeViewAnim(isShowAnim = false)
            }

            //延迟的原因是优化动态显示效果
            Handler(Looper.getMainLooper()).postDelayed({
                mBinding.libReadViewCalendarAnimTabbarViewBg.visibility = View.VISIBLE
            }, 200)

        } else {
            mBinding.libReadViewCalendarAnimTabbarViewBg.visibility = View.VISIBLE
        }
        mIsResetUi = true
    }

    private fun transferAnim(isChooseFirst: Boolean, isShowAnim: Boolean): TranslateAnimation {
        val translateAnimation = if (isChooseFirst) {
            TranslateAnimation(
                mBinding.libReadViewCalendarAnimTabbarViewBg.width.toFloat(),
                0f,
                0f,
                0f
            )
        } else {
            TranslateAnimation(
                0f,
                mBinding.libReadViewCalendarAnimTabbarViewBg.width.toFloat(),
                0f,
                0f
            )
        }
        if (isShowAnim) {
            translateAnimation.duration = 500
        } else {
            translateAnimation.duration = 0
        }
        translateAnimation.fillAfter = true
        return translateAnimation
    }

    private fun saveTheme() {
        //本地也保存
        Poseidon.putBoolean(CommonConstant.SpKey.IS_CALENDAR_ANIM_THEME_NORM, mIsChooseFirst)
    }


    fun setChangeListenerEvent(blockEvent: (Boolean) -> Unit) {
        this.blockEvent = blockEvent
    }

    /**
     * 用户是否主动点击切换顶部主题
     */
    fun userHasClick(): Boolean {
        return mUserIsClick
    }


}

