package com.sisyphe.framework.view.blur

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import eightbitlab.com.blurview.BlurAlgorithm

/**
 * 解决RS崩溃问题
 */
class BlurAlgorithm2FastBlur : BlurAlgorithm, com.sisyphe.blur.algorithm.BlurAlgorithm {
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)


    override fun blur(bitmap: Bitmap, blurRadius: Float): Bitmap {
        return FastBlur.doBlur(sentBitmap = bitmap, radius = blurRadius.toInt(), sampling = 1, canReuseInBitmap = true)
    }

    override fun destroy() {
    }

    override fun canModifyBitmap(): Boolean {
        return true
    }

    override fun getSupportedBitmapConfig(): Bitmap.Config {
        return Bitmap.Config.ARGB_8888
    }

    override fun scaleFactor(): Float {
        return 6.0f
    }

    override fun render(canvas: Canvas, bitmap: Bitmap) {
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
    }

}