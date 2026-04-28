package com.sisyphe.mirror.fragment.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatTextView

class StrokeTextView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : AppCompatTextView(context, attrs) {

    private val strokeTextView = AppCompatTextView(context, attrs)

    init {
        val textPaint = strokeTextView.paint
        textPaint.strokeWidth = 4f
        textPaint.style = Paint.Style.STROKE
        strokeTextView.setTextColor(Color.WHITE)
        strokeTextView.gravity = gravity
    }

    override fun setLayoutParams(params: ViewGroup.LayoutParams?) {
        super.setLayoutParams(params)
        strokeTextView.layoutParams = params
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val content = strokeTextView.text
        if (null == content || text != content) {
            strokeTextView.text = text
            postInvalidate()
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        strokeTextView.measure(widthMeasureSpec, heightMeasureSpec)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        strokeTextView.layout(left, top, right, bottom)
    }

    override fun onDraw(canvas: Canvas) {
        strokeTextView.draw(canvas)
        super.onDraw(canvas)
    }

}