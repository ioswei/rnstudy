package com.sisyphe.framework.view.blur

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import android.view.ViewTreeObserver
import com.sisyphe.framework.R
import com.sisyphe.framework.view.blur.realtimeimpl.*
import kotlin.math.max

/**
 * 实时高斯模糊处理控件
 */
open class RealtimeBlurView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private var mDownsampleFactor: Float
    private var mOverlayColor: Int = 0
    private var mBlurRadius: Float
    private val mBlurImpl: BlurIf
    private var mDirty = false
    private var mBitmapToBlur: Bitmap? = null
    private var mBlurredBitmap: Bitmap? = null
    private var mBlurringCanvas: Canvas? = null
    private var mIsRendering = false
    private val mPaint: Paint
    private val mRectSrc = Rect()
    private val mRectDst = Rect()
    private var mDecorView: View? = null
    private var mDifferentRoot = false
    private var mRoundCornerRadius = 0f

    private fun getBlurImpl(): BlurIf {
        if (BLUR_IMPL == 0) {
            try {
                val impl = BlurNormalImpl()
                val bmp = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
                impl.prepare(context, bmp, 4f)
                impl.release()
                bmp.recycle()
                BLUR_IMPL = 3
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
        if (BLUR_IMPL == 0) {
            try {
                javaClass.classLoader?.loadClass("androidx.renderscript.RenderScript")
                val impl = BlurXImpl()
                val bmp = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
                impl.prepare(context, bmp, 4f)
                impl.release()
                bmp.recycle()
                BLUR_IMPL = 1
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
        if (BLUR_IMPL == 0) {
            try {
                javaClass.classLoader?.loadClass("android.support.v8.renderscript.RenderScript")
                val impl = BlurV8Impl()
                val bmp = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
                impl.prepare(context, bmp, 4f)
                impl.release()
                bmp.recycle()
                BLUR_IMPL = 2
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
        if (BLUR_IMPL == 0) {
            BLUR_IMPL = -1
        }
        return when (BLUR_IMPL) {
            1 -> BlurXImpl()
            2 -> BlurV8Impl()
            3 -> BlurNormalImpl()
            else -> BlurEmpty()
        }
    }

    fun setBlurRadius(radius: Float) {
        if (mBlurRadius != radius) {
            mBlurRadius = radius
            mDirty = true
            invalidate()
        }
    }

    fun setDownsampleFactor(factor: Float) {
        require(factor > 0) { "Downsample factor must be greater than 0." }
        if (mDownsampleFactor != factor) {
            mDownsampleFactor = factor
            mDirty = true // may also change blur radius
            releaseBitmap()
            invalidate()
        }
    }

    fun setOverlayColor(color: Int) {
        if (mOverlayColor != color) {
            mOverlayColor = color
            invalidate()
        }
    }

    private fun releaseBitmap() {
        if (mBitmapToBlur != null) {
            mBitmapToBlur?.recycle()
            mBitmapToBlur = null
        }
        if (mBlurredBitmap != null) {
            mBlurredBitmap?.recycle()
            mBlurredBitmap = null
        }
    }

    protected fun release() {
        releaseBitmap()
        mBlurImpl.release()
    }

    private fun prepare(): Boolean {
        if (mBlurRadius == 0f) {
            release()
            return false
        }
        var downsampleFactor = mDownsampleFactor
        var radius = mBlurRadius / downsampleFactor
        if (radius > 25) {
            downsampleFactor = downsampleFactor * radius / 25
            radius = 25f
        }
        val width = width
        val height = height
        val scaledWidth = max(1, (width / downsampleFactor).toInt())
        val scaledHeight = max(1, (height / downsampleFactor).toInt())
        var dirty = mDirty
        if (mBlurringCanvas == null || mBlurredBitmap == null || mBlurredBitmap?.width != scaledWidth || mBlurredBitmap?.height != scaledHeight) {
            dirty = true
            releaseBitmap()
            var r = false
            try {
                mBitmapToBlur = Bitmap.createBitmap(scaledWidth, scaledHeight, Bitmap.Config.ARGB_8888)
                if (mBitmapToBlur == null) {
                    return false
                }
                mBitmapToBlur.let { mBlurringCanvas = it?.let { it1 -> Canvas(it1) } }
                //mBlurringCanvas = Canvas(mBitmapToBlur)
                mBlurredBitmap = Bitmap.createBitmap(scaledWidth, scaledHeight, Bitmap.Config.ARGB_8888)
                if (mBlurredBitmap == null) {
                    return false
                }
                r = true
            } catch (e: OutOfMemoryError) {
                // Bitmap.createBitmap() may cause OOM error
                // Simply ignore and fallback
            } finally {
                if (!r) {
                    release()
                    return false
                }
            }
        }
        if (dirty) {
            mDirty = if (mBlurImpl.prepare(context, mBitmapToBlur, radius)) {
                false
            } else {
                return false
            }
        }
        return true
    }

    private var isBlur = false

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        isBlur = false
    }

    protected fun blur(bitmapToBlur: Bitmap?, blurredBitmap: Bitmap?) {
        if (!isBlur) {
            mBlurImpl.blur(bitmapToBlur, blurredBitmap)
            isBlur = true
        }
    }

    private val preDrawListener = ViewTreeObserver.OnPreDrawListener {
        val locations = IntArray(2)
        val oldBmp = mBlurredBitmap
        val decor = mDecorView
        if (decor != null && isShown && prepare()) {
            val redrawBitmap = mBlurredBitmap != oldBmp
            decor.getLocationOnScreen(locations)
            var x = -locations[0]
            var y = -locations[1]
            getLocationOnScreen(locations)
            x += locations[0]
            y += locations[1]

            // just erase transparent
            mBitmapToBlur?.eraseColor(mOverlayColor and 0xffffff)
            val rc = mBlurringCanvas?.save()
            mIsRendering = true
            RENDERING_COUNT++
            try {
                val bmpWidth = mBitmapToBlur?.width ?: 0
                val bmpHeight = mBitmapToBlur?.height ?: 0
                mBlurringCanvas?.scale(1f * bmpWidth / width, 1f * bmpHeight / height)
                mBlurringCanvas?.translate(-x.toFloat(), -y.toFloat())
                if (decor.background != null) {
                    mBlurringCanvas?.let { decor.background.draw(it) }
                }
                mBlurringCanvas?.let { decor.draw(it) }
            } catch (e: StopException) {
                e.printStackTrace()
            } finally {
                mIsRendering = false
                RENDERING_COUNT--
                rc?.let { mBlurringCanvas?.restoreToCount(it) }
            }
            blur(mBitmapToBlur, mBlurredBitmap)
            if (redrawBitmap || mDifferentRoot) {
                invalidate()
            }
        }
        true
    }
    private val activityDecorView: View?
        get() {
            var ctx = context
            var i = 0
            while (i < 4 && ctx != null && ctx !is Activity && ctx is ContextWrapper) {
                ctx = ctx.baseContext
                i++
            }
            return if (ctx is Activity) {
                ctx.window.decorView
            } else {
                null
            }
        }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        mDecorView = activityDecorView
        if (mDecorView != null) {
            mDecorView?.viewTreeObserver?.addOnPreDrawListener(preDrawListener)
            mDifferentRoot = mDecorView?.rootView !== rootView
            if (mDifferentRoot) {
                mDecorView?.postInvalidate()
            }
        } else {
            mDifferentRoot = false
        }
    }

    override fun onDetachedFromWindow() {
        if (mDecorView != null) {
            mDecorView?.viewTreeObserver?.removeOnPreDrawListener(preDrawListener)
        }
        release()
        super.onDetachedFromWindow()
    }

    override fun draw(canvas: Canvas) {
        if (mIsRendering) {
            // Quit here, don't draw views above me
            throw STOP_EXCEPTION
        } else if (RENDERING_COUNT > 0) {
            // Doesn't support blurview overlap on another blurview
        } else {
            super.draw(canvas)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawBlurredBitmap(canvas, mBlurredBitmap, mOverlayColor, mRoundCornerRadius)
    }

    /**
     * @param canvas
     * @param blurredBitmap
     * @param overlayColor
     */
    protected open fun drawBlurredBitmap(canvas: Canvas, blurredBitmap: Bitmap?, overlayColor: Int, roundCornerRadius: Float) {
        if (blurredBitmap != null) {
            mRectSrc.right = blurredBitmap.width
            mRectSrc.bottom = blurredBitmap.height
            mRectDst.right = width
            mRectDst.bottom = height
            canvas.drawBitmap(blurredBitmap, mRectSrc, mRectDst, null)
        }
        mPaint.color = overlayColor
        canvas.drawRect(mRectDst, mPaint)
    }

    private class StopException : RuntimeException()
    companion object {
        private var RENDERING_COUNT = 0
        private var BLUR_IMPL = 0
        private val STOP_EXCEPTION = StopException()
    }

    init {
        mBlurImpl = getBlurImpl()
        val a = context.obtainStyledAttributes(attrs, R.styleable.RealtimeBlurView)
        mBlurRadius = a.getFloat(
            R.styleable.RealtimeBlurView_realtimeBlurRadius,
            TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 10f, context.resources.displayMetrics)
        )
        mDownsampleFactor = a.getFloat(R.styleable.RealtimeBlurView_realtimeDownsampleFactor, 4f)
        mOverlayColor = a.getColor(R.styleable.RealtimeBlurView_realtimeOverlayColor, -0x55000001)
        mRoundCornerRadius = a.getDimension(
            R.styleable.RealtimeBlurView_realtimeBlurRoundCornerRadius,
            TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 0f, context.resources.displayMetrics)
        )
        a.recycle()
        mPaint = Paint()
    }
}
