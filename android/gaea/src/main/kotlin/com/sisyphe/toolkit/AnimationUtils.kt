package com.sisyphe.toolkit

import android.view.animation.Animation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation


/**
 * 商品详情、文章详情等顶部购物车数量改变时动画
 */
fun numberTipsChange(): AnimationSet {
    val animationSet = AnimationSet(true)
    // 尺寸变化动画，设置尺寸从1倍变化到0.5倍
    val scaleAni = ScaleAnimation(
        1f,
        0.5f,
        1f,
        0.5f,
        Animation.RELATIVE_TO_SELF,
        0.5f,
        Animation.RELATIVE_TO_SELF,
        0.5f
    )
    // 设置动画效果持续时间1秒
    scaleAni.duration = 300
    animationSet.addAnimation(scaleAni)
    return animationSet
}