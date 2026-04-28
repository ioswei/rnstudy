@file:JvmName("ViewUtil")
@file:JvmMultifileClass

package com.sisyphe.toolkit

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.text.Layout
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.widget.TextView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 计算指定 View 在屏幕中的坐标
 */
suspend fun calculateAxis(view: View): IntArray {
    val intArrayOf = intArrayOf(0, 0)
    return withContext(Dispatchers.IO) {
        view.getLocationOnScreen(intArrayOf)
        withContext(Dispatchers.Main) {
            intArrayOf
        }
    }
}

/**
 * 过滤点击抖动
 * @param time 过滤抖动间隔
 * @param block 点击回调
 */
@JvmSynthetic
inline fun View.onFilterShakeClick(time: Long = 600L, crossinline block: (View) -> Unit) {
    var pressDownPoint = System.currentTimeMillis()
    setOnClickListener {
        var interval = time
        if (600L > interval) {
            interval = 600L
        }
        if (interval < System.currentTimeMillis() - pressDownPoint) {
            pressDownPoint = System.currentTimeMillis()
            block.invoke(it)
        }
    }
}

/**
 * 过滤点击抖动
 * @param time 过滤抖动间隔
 * @param onClickListener 点击回调
 */
@JvmOverloads
fun View.onFilterShakeClick(time: Long = 600L, onClickListener: View.OnClickListener) {
    var pressDownPoint = System.currentTimeMillis()
    setOnClickListener {
        var interval = time
        if (600L > interval) {
            interval = 600L
        }
        if (interval < System.currentTimeMillis() - pressDownPoint) {
            pressDownPoint = System.currentTimeMillis()
            onClickListener.onClick(it)
        }
    }
}

/**
 * 动态获取文字宽度
 * @param text 文字内容
 */
@JvmOverloads
fun TextView.computeTextLen(text: String? = ""): Float {
    this.text = text
    val tp = this.paint
    return Layout.getDesiredWidth(this.text.toString(), tp)
}

/**
 * 动画渐入
 * @param animationDuration 动画时长
 */
fun View.animateShow(animationDuration: Long = 400L) {
    if (!this.isShown) {
        startAnimation(AlphaAnimation(0f, 1f).apply {
            duration = animationDuration
            setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation?) {
                    visibility = View.VISIBLE
                }

                override fun onAnimationEnd(animation: Animation?) {
                }

                override fun onAnimationRepeat(animation: Animation?) {
                }
            })
        })
    }
}

/**
 * 动画渐出
 */
fun View.animateHide(animationDuration: Long = 500L) {
    if (this.isShown) {
        startAnimation(AlphaAnimation(1f, 0f).apply {
            duration = animationDuration
            setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation?) {
                }

                override fun onAnimationEnd(animation: Animation?) {
                    visibility = View.GONE
                }

                override fun onAnimationRepeat(animation: Animation?) {
                }
            })
        })
    }
}

fun view2Bitmap(view: View): Bitmap {
    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(Color.TRANSPARENT)
    view.draw(canvas)
    return bitmap
}

/**
 * 添加灰度滤镜
 */
fun View.grayscaleFilter() {
    this.setLayerType(View.LAYER_TYPE_HARDWARE, Paint().apply { colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) }) })
}

/**
 * 移除灰度滤镜
 */
fun View.removeGrayscaleFilter() {
    this.setLayerType(View.LAYER_TYPE_HARDWARE, Paint().apply { colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { reset() }) })
}