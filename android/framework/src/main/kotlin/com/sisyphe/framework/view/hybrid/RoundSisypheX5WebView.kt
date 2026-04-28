package com.sisyphe.framework.view.hybrid

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.util.AttributeSet
import com.sisyphe.toolkit.px

/**
 * 圆角 WebView（H5 内核）
 */
class RoundSisypheX5WebView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : SisypheX5WebView(context, attrs) {

    private val paint by lazy {
        Paint().apply {
            isAntiAlias = true
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
        }
    }

    private val path by lazy { Path() }

    private var mWidth = 0

    private var mHeight = 0

    override fun onSizeChanged(p0: Int, p1: Int, p2: Int, p3: Int) {
        super.onSizeChanged(p0, p1, p2, p3)
        mWidth = p0
        mHeight = p1
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val roundCorner = 4.px()
        val radii = floatArrayOf(roundCorner, roundCorner, roundCorner, roundCorner, roundCorner, roundCorner, roundCorner, roundCorner)

        canvas.drawPath(
            path.apply {
                fillType = Path.FillType.INVERSE_WINDING
                addRoundRect(0f, scrollY.toFloat(), mWidth.toFloat(), (scrollY + mHeight).toFloat(), radii, Path.Direction.CW)
            },
            paint.apply {
                color = Color.WHITE
                style = Paint.Style.FILL
            }
        )
    }

}