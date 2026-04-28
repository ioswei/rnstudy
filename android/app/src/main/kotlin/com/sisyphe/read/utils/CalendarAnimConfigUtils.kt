package com.sisyphe.read.utils

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.text.TextUtils
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.RotateAnimation
import android.view.animation.ScaleAnimation
import android.view.animation.TranslateAnimation
import com.sisyphe.gaea.pojo.response.CalendarAnimActivityAllConfigResponse
import java.io.File

/**
 * 动画配置
 */
object CalendarAnimConfigUtils {

    /**
     * 动画配置
     */
    private var mCalendarAnimEntity: CalendarAnimActivityAllConfigResponse.CalendarActivityAllEntity? = null

    private var mIsShowSpecialAnim = false

    fun setAnimConfig(data: CalendarAnimActivityAllConfigResponse.CalendarActivityAllEntity) {
        mCalendarAnimEntity = data
    }


    fun getCalendarAnimEntity(): CalendarAnimActivityAllConfigResponse.CalendarActivityAllEntity? {
        return mCalendarAnimEntity
    }


    private fun createBreatheAnimation(totalDuration: Long, singleBreathDuration: Long): ScaleAnimation {
        val scaleAnim = ScaleAnimation(
            1f, 0.9f, // 开始时 X 轴的缩放比例
            1f, 0.9f, // 开始时 Y 轴的缩放比例
            Animation.RELATIVE_TO_SELF, 0.5f, // 缩放中心的 X 坐标
            Animation.RELATIVE_TO_SELF, 0.5f  // 缩放中心的 Y 坐标
        ).apply {
            this.repeatMode = Animation.REVERSE
            val numOfBreaths = (totalDuration / singleBreathDuration).toInt()
            this.repeatCount = numOfBreaths
            this.duration = singleBreathDuration
        }
        return scaleAnim
    }


    /**
     * 正常抖动动画
     */
    private fun createShakeAnimation(totalDuration: Long, singleBreathDuration: Long): RotateAnimation {
        val shakeAnimation = RotateAnimation(
            -2f, 2f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            this.repeatMode = Animation.REVERSE
            val numOfBreaths = (totalDuration / singleBreathDuration).toInt()
            this.repeatCount = numOfBreaths
            this.duration = singleBreathDuration
        }
        return shakeAnimation
    }


    /**
     * 上下抖动动画
     */
    private fun createShakeUpAndDownAnimation(totalDuration: Long, singleBreathDuration: Long): TranslateAnimation {
        val shakeAnimation = TranslateAnimation(
            1f, 1f, -4f, 4f
        ).apply {
            this.repeatMode = Animation.REVERSE
            val numOfBreaths = (totalDuration / singleBreathDuration).toInt()
            this.repeatCount = numOfBreaths
            this.duration = singleBreathDuration
        }
        return shakeAnimation
    }


    fun createShakeLeftAndRightAnimation(totalDuration: Long, singleBreathDuration: Long): TranslateAnimation {
        val shakeAnimation = TranslateAnimation(
            -5f, 5f, 1f, 1f
        ).apply {
            this.repeatMode = Animation.REVERSE
            val numOfBreaths = (totalDuration / singleBreathDuration).toInt()
            this.repeatCount = numOfBreaths
            this.duration = singleBreathDuration
        }
        return shakeAnimation
    }


    /**
     * 透明度动画
     */
    private fun createShakeAlphaAnimation(totalDuration: Long, singleBreathDuration: Long): AlphaAnimation {
        val shakeAnimation = AlphaAnimation(
            0f, 1f
        ).apply {
            this.repeatMode = Animation.REVERSE
            val numOfBreaths = (totalDuration / singleBreathDuration).toInt()
            this.repeatCount = numOfBreaths
            this.duration = singleBreathDuration
        }
        return shakeAnimation
    }


    /**
     * 获取点击动画
     * 配置点击动画，
     */
    fun getCalendarAnimClickEffect(type: Int, totalDuration: Long): Animation {
        return when (type) {
            1 -> {
                //呼吸
                createBreatheAnimation(totalDuration, 200)
            }

            2 -> {
                //上下抖动，弹跳
                createShakeUpAndDownAnimation(totalDuration, 200)
            }

            3 -> {
                //抖动
                createShakeAnimation(totalDuration, 200)
            }

            4 -> {
                //透明度抖动，闪烁
                createShakeAlphaAnimation(totalDuration, 400)
            }

            5 -> {
                //快速呼吸
                createBreatheAnimation(totalDuration, 50)
            }

            6 -> {
                //快速上下抖动，弹跳
                createShakeUpAndDownAnimation(totalDuration, 50)
            }

            7 -> {
                //快速抖动
                createShakeAnimation(totalDuration, 50)
            }

            8 -> {
                //快速透明度抖动，闪烁
                createShakeAlphaAnimation(totalDuration, 100)
            }

            9 -> {
                //左右抖动出错动画
                createShakeLeftAndRightAnimation(totalDuration, 50)
            }

            else -> {
                //正常旋转抖动
                createShakeAnimation(totalDuration, 200)
            }

        }
    }

    /**
     * 0-1  3000 插值器
     */
    fun startValueAnimator(valueAnimatorListener: ValueAnimatorListener, duration: Long = 300) {
        val valueAnimator = ValueAnimator.ofFloat(0f, 1f)
        valueAnimator.interpolator = AccelerateDecelerateInterpolator()
        valueAnimator.addUpdateListener {
            val value = valueAnimator.animatedValue as Float
            valueAnimatorListener.value(value)
        }
        valueAnimator.duration = duration
        valueAnimator.start()
    }


    /**
     * 评论首页动画
     * 用来显示评论的显示与隐藏
     */
    fun setCommentShowOrHideAnim(view: View, view2: View, isShow: Boolean) {
        val valueAnimator = ValueAnimator.ofFloat(0f, 1f)
        valueAnimator.interpolator = AccelerateDecelerateInterpolator()
        valueAnimator.addUpdateListener {
            val value = valueAnimator.animatedValue as Float
            if (isShow) {
                view.visibility = View.VISIBLE
                view.alpha = value

                view2.visibility = View.VISIBLE
                view2.alpha = value

            } else {
                view.alpha = 1f - value
                view2.alpha = 1f - value
            }
        }

        valueAnimator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                super.onAnimationEnd(animation)
                if (isShow) {
                    view.visibility = View.VISIBLE
                    view2.visibility = View.VISIBLE
                } else {
                    view.visibility = View.GONE
                    view2.visibility = View.GONE
                }
            }
        })
        valueAnimator.duration = 300
        valueAnimator.start()
    }


    interface ValueAnimatorListener {
        fun value(value: Float)
    }


    /**
     * 获取特殊动画状态
     */
    fun getSpecificViewAnimState(): Boolean {
        return mIsShowSpecialAnim
    }

    /**
     * 当天特殊动画播放状态
     */
    fun setSpecificViewAnimState(isShowAnim: Boolean) {
        mIsShowSpecialAnim = isShowAnim
    }


    fun isGif(filePath: String): Boolean {
        val file = File(filePath)
        val extension: String = file.name.substring(file.name.lastIndexOf(".") + 1)
        return TextUtils.equals(extension, "gif")
    }
}