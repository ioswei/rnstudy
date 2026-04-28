package com.sisyphe.mobile.activity.shop_around.view

import android.view.View
import androidx.viewpager2.widget.ViewPager2
import kotlin.math.abs


class AddYTransformer : ViewPager2.PageTransformer {
    private val maxRotation = 30f
    override fun transformPage(page: View, position: Float) {
        // 反向 Z 轴顺序,类似于reverseDrawingOrder 为true
        page.translationZ = -abs(position)
        if (position > 0) {
            page.rotation = 0f
        } else {
            page.rotation = -maxRotation * position // 0 -> 15度
        }

        //停留在中间和左边移动到中间
        if (position >= 0) {

            //最后一张卡片
            if (position >= 3) {
                page.scaleX = 0.85f - 0.05f * position
                page.scaleY = 0.85f
                page.alpha = 1f - 0.3f * position
                page.translationX = -page.width * position
                page.translationY = -30 * (position - 2)
            } else {
                page.scaleX = 0.85f - 0.05f * position
                page.scaleY = 0.85f
                page.alpha = 1f - 0.3f * position
                page.translationX = -page.width * position
                page.translationY = -30 * position
            }


        } else if (position < 0) {
            //移除效果
            page.alpha = 1 + 0.3f * position
            page.scaleX = 0.85f + 0.05f * position
            page.scaleY = 0.85f
            page.translationX = page.width * position
            page.translationY = 30 * position
        }
    }
}