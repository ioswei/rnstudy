package com.sisyphe.framework.widget

import android.graphics.*
import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation
import com.sisyphe.toolkit.px
import java.security.MessageDigest

class RotateTransformation(rotateRotationAngle: Int, roundRato: Int) : BitmapTransformation() {
    private var rotationAngle = 0
    private var roundVal = 0

    /**
     * 处理圆角图片
     */
    private fun getRoundedCornerBitmap(bitmap: Bitmap, round: Int): Bitmap {
        val output = Bitmap.createBitmap(
            bitmap.width,
            bitmap.height, Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(output)
        val color = -0xbdbdbe
        val paint = Paint()
        val rect = Rect(0, 0, bitmap.width, bitmap.height)
        val rectF = RectF(rect)
        val roundPx = round.px()
        paint.isAntiAlias = true
        canvas.drawARGB(0, 0, 0, 0)
        paint.color = color
        canvas.drawRoundRect(rectF, roundPx, roundPx, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(bitmap, rect, rect, paint)
        return output
    }

    /**
     * 获取倾斜角度的矩阵实例
     */
    private fun getMatrix(rotate: Int): Matrix {
        val matrix = Matrix()
        val camera = Camera()
        camera.save()
        camera.rotateY(rotate.toFloat())
        camera.getMatrix(matrix)
        camera.restore()
        return matrix
    }

    override fun updateDiskCacheKey(messageDigest: MessageDigest) {
    }

    override fun transform(
        pool: BitmapPool,
        toTransform: Bitmap,
        outWidth: Int,
        outHeight: Int
    ): Bitmap {
        val matrix = getMatrix(rotationAngle)
        matrix.preTranslate(0f, -outHeight / 2f)
        matrix.postTranslate(0f, -outHeight / 2f)

        return Bitmap.createBitmap(getRoundedCornerBitmap(toTransform, roundVal), 0, 0, toTransform.width, toTransform.height, matrix, true)
    }

    init {
        this.rotationAngle = rotateRotationAngle
        this.roundVal = roundRato
    }
}