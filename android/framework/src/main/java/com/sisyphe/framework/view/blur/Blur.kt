package com.sisyphe.framework.view.blur

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.HardwareRenderer
import android.graphics.PixelFormat
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.Shader
import android.hardware.HardwareBuffer
import android.media.ImageReader
import android.os.Build
import android.renderscript.RSRuntimeException
import androidx.annotation.RequiresApi

@Suppress("DEPRECATION")
object Blur {

    /**
     * bitmap高斯模糊处理
     */
    @JvmOverloads
    fun Bitmap.blur(radius: Int = 1, sampling: Int = 1, context: Context): Bitmap {
        require(radius in 1..25) {
            "参数radius传值应该是1到25.当前参数值为$radius."
        }
        require(sampling in 1..10) {
            "参数sampling传值应该是1到10.当前参数值为$sampling."
        }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            renderEffectBlur(radius = radius, sampling = sampling, bitmap = this@blur)
        } else {
            try {
                RSBlur.blur(
                    context = context,
                    sourceBitmap = this@blur,
                    radius = radius,
                    sampling = sampling
                )
            } catch (e: RSRuntimeException) {
                FastBlur.doBlur(
                    sentBitmap = this@blur,
                    radius = radius,
                    sampling = sampling,
                    canReuseInBitmap = true
                )
            }
        }
    }

    /**
     * 高版本（API=31）高斯模糊函数
     */
    @SuppressLint("WrongConstant")
    @RequiresApi(Build.VERSION_CODES.S)
    private fun renderEffectBlur(radius: Int = 10, sampling: Int = 1, bitmap: Bitmap): Bitmap {
        val imageReader = ImageReader.newInstance(
            bitmap.width, bitmap.height,
            PixelFormat.RGBA_8888, 1,
            HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE or HardwareBuffer.USAGE_GPU_COLOR_OUTPUT
        )
        val renderNode = RenderNode("blur")
        val hardwareRenderer = HardwareRenderer()
        hardwareRenderer.setSurface(imageReader.surface)
        hardwareRenderer.setContentRoot(renderNode)
        renderNode.setPosition(0, 0, bitmap.width, bitmap.height)
        renderNode.setRenderEffect(
            RenderEffect.createBlurEffect(
                (radius * sampling).toFloat(),
                (radius * sampling).toFloat(),
                Shader.TileMode.MIRROR
            )
        )
        val canvas = renderNode.beginRecording(bitmap.width, bitmap.height)
        canvas.drawBitmap(bitmap, 0f, 0f, null)
        renderNode.endRecording()
        hardwareRenderer.createRenderRequest()
            .setWaitForPresent(true)
            .syncAndDraw()
        val image = imageReader.acquireNextImage() ?: throw RuntimeException("没有图片")
        val hardwareBuffer =
            image.hardwareBuffer ?: throw RuntimeException("没有硬件缓冲器（HardwareBuffer）")
        val bitmap = Bitmap.wrapHardwareBuffer(hardwareBuffer, null) ?: throw RuntimeException("创建图片（Bitmap）失败")
        hardwareBuffer.close()
        image.close()
        return bitmap
    }
}