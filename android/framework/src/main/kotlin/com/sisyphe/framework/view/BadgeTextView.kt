package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewTreeObserver
import androidx.appcompat.widget.AppCompatTextView
import com.sisyphe.framework.R
import com.sisyphe.toolkit.roundPx

/**
 * 全局消息气泡
 */
class BadgeTextView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : AppCompatTextView(context, attrs), ViewTreeObserver.OnGlobalLayoutListener {

    fun setBadgeText(count: Int) {
        var text = ""
        when {
            count < 1 -> {
                visibility = View.GONE
            }
            count > 99 -> {
                // 大于两位数宽度为28PX
                text = "99+"
                visibility = View.VISIBLE
            }
            else -> {
                text = count.toString()
                visibility = View.VISIBLE
            }
        }
        setText(text)
        setPadding(4f.roundPx(), 0, 4f.roundPx(), 1f.roundPx())
        setBackgroundResource(R.drawable.lib_framework_shape_badge_bg)
        viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                viewTreeObserver.removeOnGlobalLayoutListener(this)
                minWidth = measuredHeight
            }
        })
    }

    fun setBadgeText(count: Int, visibility: Int) {
        setBadgeText(count)
        this.visibility = visibility
    }

    override fun onGlobalLayout() {
    }
}