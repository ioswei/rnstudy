package com.sisyphe.framework.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.graphics.drawable.toBitmap
import com.sisyphe.framework.R

/**
 * 顶部圆角&背景重复图
 */
@SuppressLint("CustomViewStyleable")
class TextureShaderView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : AppCompatImageView(context, attrs, defStyleAttr) {
    private val roundRect = RectF()

    //    private val rectF = RectF()
    private var rectRadius: Float
    private val maskPaint = Paint()
    private val zonePaint = Paint()

    init {
        // 获取资源文件
        val ta = context.obtainStyledAttributes(attrs, R.styleable.TextureShaderView)
        val repeatDrawable = ta.getDrawable(R.styleable.TextureShaderView_textureDrawable)
        rectRadius = ta.getDimension(R.styleable.TextureShaderView_textureRadius, 0f)
        // 回收资源
        ta.recycle()
        maskPaint.isAntiAlias = true
        maskPaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
        zonePaint.isAntiAlias = true
        zonePaint.color = Color.WHITE

        if (repeatDrawable != null) {
            // 设置着色器的图形混合模式
            val bitmapShader = BitmapShader(repeatDrawable.toBitmap(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
            zonePaint.shader = bitmapShader
        }
    }

    fun setCorner(radius: Float) {
        rectRadius = radius
        invalidate()
    }

    fun setRepeatDrawable(drawable: Drawable?) {
        if (drawable != null) {
            // 设置着色器的图形混合模式
            val bitmapShader = BitmapShader(drawable.toBitmap(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
            zonePaint.shader = bitmapShader
            invalidate()
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        val w = width
        val h = height
        roundRect[0f, 0f, w.toFloat()] = h.toFloat()
//        rectF[0f, rectRadius, w.toFloat()] = h.toFloat()
    }

    override fun draw(canvas: Canvas) {
        canvas.saveLayer(roundRect, zonePaint)
        canvas.drawRoundRect(roundRect, rectRadius, rectRadius, zonePaint)
//        canvas.drawRect(rectF, zonePaint)
        canvas.saveLayer(roundRect, maskPaint)
        super.draw(canvas)
        canvas.restore()
    }
}