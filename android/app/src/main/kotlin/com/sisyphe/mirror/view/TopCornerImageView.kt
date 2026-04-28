package com.sisyphe.mirror.view

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView
import com.sisyphe.mobile.R

/**
 * 顶部圆角图片控件
 */
class TopCornerImageView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : AppCompatImageView(context, attrs, defStyleAttr) {
    private val roundRect = RectF()
    private val rectF = RectF()
    private var rectRadius: Float
    private val maskPaint = Paint()
    private val zonePaint = Paint()

    init {
        // 获取资源文件
        val ta = context.obtainStyledAttributes(attrs, R.styleable.TopCornerImageView)
        rectRadius = ta.getDimension(R.styleable.TopCornerImageView_top_radius, 0f)
        // 回收资源
        ta.recycle()
        maskPaint.isAntiAlias = true
        maskPaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        zonePaint.isAntiAlias = true
        zonePaint.color = Color.WHITE
    }

    fun setCorner(radius: Float) {
        rectRadius = radius
        invalidate()
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        val w = width
        val h = height
        roundRect[0f, 0f, w.toFloat()] = h.toFloat()
        rectF[0f, rectRadius, w.toFloat()] = h.toFloat()
    }

    override fun draw(canvas: Canvas) {
        canvas.saveLayer(roundRect, zonePaint)
        canvas.drawRoundRect(roundRect, rectRadius, rectRadius, zonePaint)
        canvas.drawRect(rectF, zonePaint)
        canvas.saveLayer(roundRect, maskPaint)
        super.draw(canvas)
        canvas.restore()
    }
}