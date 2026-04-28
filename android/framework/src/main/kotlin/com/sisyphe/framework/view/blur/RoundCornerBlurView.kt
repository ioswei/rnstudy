package com.sisyphe.framework.view.blur

import android.content.Context
import android.graphics.*
import android.util.AttributeSet

/**
 * 圆角模糊控件，实时高斯模糊
 * */
class RoundCornerBlurView(context: Context, attrs: AttributeSet?) : RealtimeBlurView(context, attrs) {
    private var mRectF: RectF = RectF()
    private var mPaint: Paint = Paint()

    override fun drawBlurredBitmap(canvas: Canvas, blurredBitmap: Bitmap?, overlayColor: Int, roundCornerRadius: Float) {
        mRectF.right = measuredWidth.toFloat()
        mRectF.bottom = measuredHeight.toFloat()
        mPaint.reset()
        mPaint.isAntiAlias = true
        val shader = blurredBitmap?.let { BitmapShader(it, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP) }
        val matrix = Matrix()
        matrix.postScale(
            mRectF.width() / (blurredBitmap?.width ?: 0), mRectF.height() / (blurredBitmap?.height
                ?: 0)
        )
        shader?.setLocalMatrix(matrix)
        mPaint.shader = shader
        canvas.drawRoundRect(mRectF, roundCornerRadius, roundCornerRadius, mPaint)
        mPaint.reset()
        mPaint.isAntiAlias = true
        mPaint.color = overlayColor
        canvas.drawRoundRect(mRectF, roundCornerRadius, roundCornerRadius, mPaint)
    }
}