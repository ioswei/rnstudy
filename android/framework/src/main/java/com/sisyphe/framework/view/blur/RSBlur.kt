package com.sisyphe.framework.view.blur

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Build
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RSRuntimeException
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur

/**
 * 快速模糊化工具
 * 使用RS的方式，对View进行高斯模糊处理
 */
@Deprecated("该方法适用于android 12以下,高版本请使用RenderEffect")
object RSBlur {
    @Throws(RSRuntimeException::class)
    fun blur(context: Context, sourceBitmap: Bitmap, radius: Int = 1, sampling: Int = 1): Bitmap {
        //限制radius与sampling值
        require(radius in 1..25) {
            "参数radius传值应该是1到25.当前参数值为$radius."
        }
        require(sampling in 1..10) {
            "参数sampling传值应该是1到10.当前参数值为$sampling."
        }
        //做缩放处理，增加采样率，默认1正常，最大为10
        val width: Int = sourceBitmap.width
        val height: Int = sourceBitmap.height
        val scaledWidth = width / sampling
        val scaledHeight = height / sampling

        val bitmap = Bitmap.createBitmap(scaledWidth, scaledHeight, Bitmap.Config.ARGB_8888)

        val canvas = Canvas(bitmap)
        canvas.scale(1 / sampling.toFloat(), 1 / sampling.toFloat())
        val paint = Paint()
        paint.flags = Paint.FILTER_BITMAP_FLAG
        canvas.drawBitmap(sourceBitmap, 0f, 0f, paint)

        //进行RS高斯模糊处理
        var rs: RenderScript? = null
        var input: Allocation? = null
        var output: Allocation? = null
        var blur: ScriptIntrinsicBlur? = null
        try {
            rs = RenderScript.create(context)
            rs.messageHandler = RenderScript.RSMessageHandler()
            input = Allocation.createFromBitmap(
                rs, bitmap, Allocation.MipmapControl.MIPMAP_NONE,
                Allocation.USAGE_SCRIPT
            )
            output = Allocation.createTyped(rs, input.type)
            blur = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs))
            blur.setInput(input)
            blur.setRadius(radius.toFloat())
            blur.forEach(output)
            output.copyTo(bitmap)
        } finally {
            if (rs != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    RenderScript.releaseAllContexts()
                } else {
                    rs.destroy()
                }
            }
            input?.destroy()
            output?.destroy()
            blur?.destroy()
        }
        return bitmap
    }
}

