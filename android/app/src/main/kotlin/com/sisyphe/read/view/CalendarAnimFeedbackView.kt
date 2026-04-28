package com.sisyphe.read.view

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet

import android.view.LayoutInflater
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.gaea.pojo.request.CalendarFeedbackRequest
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.mobile.R
import com.sisyphe.read.adapter.CalendarAnimGestureAdapter
import com.sisyphe.mobile.databinding.LibReadViewCalendarAnimFeedBackViewBinding
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope


/**
 * 特殊日期特效
 * 某些特殊日子进来要播放动画
 * 动画为配置的动画，主要去下载然后再配置
 * 当显示动画的时候，不能点击，不能翻页，直到动画完成
 */
@AndroidEntryPoint
class CalendarAnimFeedbackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope(),
    ViewModelAccessor by ViewModelInjector(context) {
    private lateinit var mAdapter: CalendarAnimGestureAdapter
    private var mBinding: LibReadViewCalendarAnimFeedBackViewBinding
    private var mNowViewPagerChoosePosition = 0
    private var mHideListener: HideListener? = null
    private var mHasClickBtn = false

    init {
        mBinding = LibReadViewCalendarAnimFeedBackViewBinding.inflate(LayoutInflater.from(context), this, true)

        //好评
        mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyViewYes.setOnClickListener {
            sendFeedback(true, mNowViewPagerChoosePosition)
        }

        //差评
        mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyViewNo.setOnClickListener {
            sendFeedback(false, mNowViewPagerChoosePosition)
        }
    }


    fun setCurrentPosition(position: Int) {
        mNowViewPagerChoosePosition = position
    }

    /**
     * 用户反馈
     * feedbackButtonType: 反馈按钮类型(1-按钮1, 2-按钮2)
     * 反馈了后，1天不能再显示
     */
    private fun sendFeedback(isGood: Boolean, position: Int) {
        mHasClickBtn = true
        if (LoginJumpUtils.isLoginJump(context = context, true)) {

            if (isGood) {
                mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyYes.setBackgroundResource(R.drawable.lib_read_calendar_anim_feedback_selected_bg)
                mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyYes.setTextColor(Color.parseColor("#FFFFFF"))
            } else {
                mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyNo.setTextColor(Color.parseColor("#FFFFFF"))
                mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyNo.setBackgroundResource(R.drawable.lib_read_calendar_anim_feedback_selected_bg)
            }

            val feedbackButtonType = if (isGood) {
                1
            } else {
                2
            }

            val calendarId = mAdapter.getArrayList()[mNowViewPagerChoosePosition].id
            focusCardViewViewModel.getCalendarFeedback(
                CalendarFeedbackRequest(
                    feedbackButtonType = feedbackButtonType,
                    calendarId = calendarId
                )
            ).observe(activity) {
                showFeedBackThanks(position)
            }
        }
    }

    /**
     * 击反馈后，出现“谢谢你的反馈”，
     * 3S后消失，明天再出现新一轮的反馈
     */
    private fun showFeedBackThanks(position: Int) {
        Handler(Looper.getMainLooper()).postDelayed({
            if (position == mNowViewPagerChoosePosition) {
                slideUpExit {
                    if (position == mNowViewPagerChoosePosition) {
                        mBinding.libReadViewCalendarAnimFeedBackViewSurveyParent.visibility = View.GONE
                    }
                }
                mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyThanks.visibility = View.VISIBLE
                hideThanks(position)
            } else {
                mAdapter.cleanFeedBack(position)
            }
        }, 700)
    }


    /**
     * 隐藏感谢图标
     */
    private fun hideThanks(position: Int) {
        Handler(Looper.getMainLooper()).postDelayed({
            if (position == mNowViewPagerChoosePosition && mHasClickBtn) {
                mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyThanks.visibility = View.GONE
                mHideListener?.hide()
            }

            mAdapter.cleanFeedBack(position)
        }, 1000)
    }


    fun updateData(calendarEntity: CalendarListResponse.CalendarEntity) {
        mHasClickBtn = false
        mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyTitle.text = calendarEntity.feedbackContent
        mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyYes.text = calendarEntity.feedbackButtonOne
        mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyNo.text = calendarEntity.feedbackButtonTwo
        resetFeedBackUi()
    }

    private fun resetFeedBackUi() {
        mBinding.libReadViewCalendarAnimFeedBackViewSurveyParent.clearAnimation()
        mBinding.libReadViewCalendarAnimFeedBackViewSurveyParent.animation?.cancel()
        mBinding.libReadViewCalendarAnimFeedBackViewSurveyParent.translationY = 0f
        mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyThanks.visibility = View.GONE
        mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyTitle.visibility = View.VISIBLE
        mBinding.libReadViewCalendarAnimFeedBackViewSurveyParent.visibility = View.VISIBLE
        mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyNo.setBackgroundResource(R.drawable.lib_read_calendar_anim_feedback_un_selected_bg)
        mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyYes.setBackgroundResource(R.drawable.lib_read_calendar_anim_feedback_un_selected_bg)
        mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyYes.setTextColor(Color.parseColor("#80FFFFFF"))
        mBinding.libReadViewCalendarAnimViewQuestionnaireSurveyNo.setTextColor(Color.parseColor("#80FFFFFF"))
    }


    /**
     * 退出动画
     */
    private fun slideUpExit(duration: Long = 300, endAction: (() -> Unit)? = null) {
        val distance = (-20).roundPx()
        val valueAnimator = ValueAnimator.ofFloat(0f, 1f)
        valueAnimator.interpolator = AccelerateDecelerateInterpolator()
        valueAnimator.addUpdateListener {
            if (mHasClickBtn) {
                val value = valueAnimator.animatedValue as Float
                mBinding.libReadViewCalendarAnimFeedBackViewSurveyParent.translationY = distance * value
            }
        }
        valueAnimator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                super.onAnimationEnd(animation)
                endAction?.invoke()
            }
        })
        valueAnimator.duration = duration
        valueAnimator.start()
    }


    fun setHideListener(hideListener: HideListener, adapter: CalendarAnimGestureAdapter) {
        mHideListener = hideListener
        mAdapter = adapter
    }

    interface HideListener {
        fun hide()

    }


}