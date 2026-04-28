package com.sisyphe.toolkit

import android.content.Context
import android.util.AttributeSet
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import android.view.animation.RotateAnimation
import androidx.annotation.FloatRange

class RotateAnimationImageView(context: Context, attrs: AttributeSet? = null) : AnimationImageView(context, attrs) {

    private var degree = 0F

    /**
     * 设置初始角度
     */
    fun initAngle(@FloatRange(from = 0.0, to = 360.0) degree: Float): RotateAnimationImageView {
        this.degree = degree
        this.startAnimation(RotateAnimation(0F, degree, Animation.RELATIVE_TO_SELF, .5F, Animation.RELATIVE_TO_SELF, .5F).apply {
            duration = 1
            interpolator = LinearInterpolator()
            fillBefore = false
            fillAfter = true
        })
        return this
    }

    fun playAnimate() {
        this.startAnimation(RotateAnimation(degree, degree + 180F, Animation.RELATIVE_TO_SELF, .5F, Animation.RELATIVE_TO_SELF, .5F).apply {
            degree += 180F
            duration = 300
            interpolator = LinearInterpolator()
            fillBefore = false
            fillAfter = true
        })
    }

}