package com.sisyphe.read.view

import android.view.View

import androidx.viewpager2.widget.ViewPager2
import java.lang.Math.abs


/**
 * https://blog.csdn.net/wangxiaocheng16/article/details/95472436
 */
class PageTurningTransformer : ViewPager2.PageTransformer {

    private val MIN_SCALE = 0.85f
    override fun transformPage(page: View, position: Float) {
        page.apply {
            when {
                position < -1 -> {
                    alpha = 0f
                    scaleX = 1.0f
                    scaleY = 1.0f
                }

                position <= 0 -> {
                    alpha = 1f
                    scaleX = 1.0f
                    scaleY = 1.0f
                    translationZ = 0f
                    translationY = 0f
                }

                position <= 1 -> {
                    alpha = 1 - position
                    translationY = -position * page.height
                    val scale = MIN_SCALE + (1 - MIN_SCALE) * (1 - abs(position))
                    scaleX = scale
                    scaleY = scale
                    translationZ = -position
                }

                else -> {
                    alpha = 0f
                }
            }
        }
    }
}


