package com.sisyphe.comments.view

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Paint.FontMetricsInt
import android.graphics.drawable.Drawable
import android.text.style.ImageSpan

/**
 * 解决原生ImageSpan图片不居中的问题
 * 可设置图片左右间距
 */
class CenterSpaceImageSpan @JvmOverloads constructor(
    drawable: Drawable?,
    private val mMarginLeft: Int = 0, private val mMarginRight: Int = 0
) : ImageSpan(drawable!!) {
    override fun draw(
        canvas: Canvas, text: CharSequence, start: Int, end: Int, x: Float,
        top: Int, y: Int, bottom: Int,
        paint: Paint
    ) {
        val b = drawable
        val fm = paint.fontMetricsInt
        val transY = (y + fm.descent + y + fm.ascent) / 2 - b.bounds.bottom / 2
        canvas.save()
        canvas.translate(x + mMarginLeft, transY.toFloat())
        b.draw(canvas)
        canvas.restore()
    }

    override fun getSize(paint: Paint, text: CharSequence, start: Int, end: Int, fm: FontMetricsInt?): Int {
        return mMarginLeft + super.getSize(paint, text, start, end, fm) + mMarginRight
    }
}