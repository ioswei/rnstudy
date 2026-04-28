package com.sisyphe.market.view.themebook.anim

import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AccelerateInterpolator

class AnimatorUtil {


    /**
     * 0-1  3000 插值器
     */
    fun startValueAnimator(callback: AnimCallback, parentId: String, duration: Long = 500, startF: Float = 0f, endF: Float = 1f) {
        val valueAnimator = ValueAnimator.ofFloat(startF, endF)
        valueAnimator.interpolator = AccelerateDecelerateInterpolator()
        valueAnimator.addUpdateListener {
            val value = valueAnimator.animatedValue as Float
            callback.animValue(value, parentId)
        }
        valueAnimator.addListener(object : AnimatorListenerAdapter() {})
        valueAnimator.duration = duration
        valueAnimator.start()
    }


    /**
     *复制按钮出来的线动画
     */
    fun startCopyLineViewValueAnimator(callback: AnimCallback, parentId: String, duration: Long = 500, startF: Float = 0f, endF: Float = 1f) {
        val valueAnimator = ValueAnimator.ofFloat(startF, endF)
        valueAnimator.interpolator = AccelerateInterpolator()
        valueAnimator.addUpdateListener {
            val value = valueAnimator.animatedValue as Float
            callback.animValue(value, parentId)
        }
        valueAnimator.addListener(object : AnimatorListenerAdapter() {})
        valueAnimator.duration = duration
        valueAnimator.start()
    }


    /**
     * 线展开动画
     */
    fun startSpreadLineViewValueAnimator(callback: AnimCallback, parentId: String, duration: Long = 500, startF: Float = 0f, endF: Float = 1f) {
        val valueAnimator = ValueAnimator.ofFloat(startF, endF)
        valueAnimator.interpolator = AccelerateInterpolator()
        valueAnimator.addUpdateListener {
            val value = valueAnimator.animatedValue as Float
            callback.animValue(value, parentId)
        }
        valueAnimator.addListener(object : AnimatorListenerAdapter() {})
        valueAnimator.duration = duration
        valueAnimator.start()
    }


    interface AnimCallback {
        fun animValue(value: Float, parentId: String)
    }


}