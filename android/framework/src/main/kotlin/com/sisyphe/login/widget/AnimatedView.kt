package com.sisyphe.login.widget

import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.util.AttributeSet
import android.view.View


class AnimatedView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    fun setColor(color: Int, animated: Boolean = true) {
        if (animated) {
            setBackgroundColor(color)
        } else {
            super.setBackgroundColor(color)
        }
    }

    override fun setBackgroundColor(color: Int) {
        animateBackgroundColor(color)
    }

    private fun animateBackgroundColor(newColor: Int) {
        val currentColor = (background as ColorDrawable).color
        val translationX = width.toFloat()
        if (newColor != currentColor) {
            val translationAnimator = ObjectAnimator.ofFloat(this, "translationX", -translationX, 0f)
            translationAnimator.setDuration(300)
            translationAnimator.start()
        }

        background = ColorDrawable(newColor)
    }

}