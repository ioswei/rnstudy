package com.sisyphe.framework

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.util.AttributeSet

import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.annotation.FloatRange
import com.troy.Trojan

class BezierView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : SurfaceView(context, attrs, defStyleAttr), SurfaceHolder.Callback, Runnable {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val renderThread by lazy { Thread(this) }

    private val paint by lazy {
        Paint().apply {
            isAntiAlias = true
            style = Paint.Style.FILL_AND_STROKE
            color = Color.RED
        }
    }

    private val clearPaint by lazy {
        Paint().apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        }
    }

    private var rendering = false

    private var widgetWidth = 0f

    private var widgetHeight = 0f

    private var fps = 1000 / 60

    init {
        holder.addCallback(this)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        rendering = true
        renderThread.start()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        try {
            rendering = false
            renderThread.join()
            holder.removeCallback(this)
        } catch (ignore: InterruptedException) {

        }
    }

    private val startPoint = PointF(0F, widgetHeight)

    private val controlPoint = PointF(startPoint.x, startPoint.y)

    private val endPoint = PointF(widgetWidth, widgetHeight)

    /**
     * 更新曲率
     */
    fun updateCurvature(@FloatRange(from = 0.0, to = 1.0) offset: Float) {
        val offsetHeight = widgetHeight * offset
        val offsetWidth = (widgetWidth / 2 * offsetHeight) / widgetHeight

//        controlPoint[widgetWidth - offsetWidth * 2F] = widgetHeight - offsetHeight
        controlPoint[widgetWidth * offset] = widgetHeight - offsetHeight

        startPoint[0F] = widgetHeight - 100 * offset
        endPoint[widgetWidth] = widgetHeight - 100 * offset

        trojan.debug("offsetWidth: $offsetWidth - offsetHeight: $offsetHeight")
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        widgetWidth = (right - left).toFloat()
        widgetHeight = (bottom - top).toFloat()
    }

    override fun run() {
        while (rendering) {
            fpsAction {
                val canvas = holder.lockCanvas()
                if (null != canvas) {
                    drawBezier(canvas)
                    holder.unlockCanvasAndPost(canvas)
                }
            }
        }
    }

    private fun drawBezier(canvas: Canvas) {
        canvas.drawPaint(clearPaint)
        canvas.drawPath(Path().apply {
            moveTo(0F, widgetHeight)
            moveTo(startPoint.x, startPoint.y)
            quadTo(controlPoint.x, controlPoint.y, endPoint.x, endPoint.y)
            moveTo(widgetWidth, widgetHeight)
            moveTo(0F, widgetHeight)
            close()
        }, paint)
    }

    private fun fpsAction(action: () -> Unit) {
        val start = System.currentTimeMillis()
        action()
        val spendTime = System.currentTimeMillis() - start
        if (fps - spendTime > 0) {
            Thread.sleep(fps - spendTime)
        }
    }

}