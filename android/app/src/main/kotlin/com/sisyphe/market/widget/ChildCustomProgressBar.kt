package com.sisyphe.market.widget

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.graphics.Paint.Cap
import android.util.AttributeSet
import android.view.View
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.px
import kotlin.math.min

/**
 * 自定义条形进度条（目前用于少儿馆详情）
 */
class ChildCustomProgressBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) :
    View(context, attrs, defStyle) {
    private var mColors = intArrayOf(Color.RED, Color.MAGENTA) //进度条颜色（渐变色的2个点）
    private var backgroundColor: Int? = Color.GRAY //进度条默认颜色
    private var textColor = Color.GRAY //文本颜色
    private val mPaint //画笔
            : Paint
    private var progressValue = 0 //进度值

    // 获得我自定义的样式属性
    init {
        // 获得我们所定义的自定义样式属性
        val a = context.theme.obtainStyledAttributes(
            attrs,
            R.styleable.ChildBookLockProgressBarStyle,
            defStyle,
            0
        )
        val n = a.indexCount
        for (i in 0 until n) {
            when (val attr = a.getIndex(i)) {
                R.styleable.ChildBookLockProgressBarStyle_startColor -> { // 渐变色之起始颜色，默认设置为红色
                    mColors[0] = a.getColor(attr, Color.RED)
                }
                R.styleable.ChildBookLockProgressBarStyle_endColor -> { // 渐变色之结束颜色，默认设置为品红
                    mColors[1] = a.getColor(attr, Color.MAGENTA)
                }
                R.styleable.ChildBookLockProgressBarStyle_backgroundColor -> { // 进度条默认颜色，默认设置为灰色
                    backgroundColor = a.getColor(attr, Color.GRAY)
                }
                R.styleable.ChildBookLockProgressBarStyle_textColor -> { // 文字颜色，默认设置为灰色
                    textColor = a.getColor(attr, Color.GRAY)
                }
            }
        }
        a.recycle()
        mPaint = Paint()
        progressValue = 0
    }

    fun setProgressValue(progressValue: Int) {
        this.progressValue = if (progressValue > 100) {
            100
        } else {
            progressValue
        }
    }

    fun setColors(colors: IntArray) {
        mColors = colors
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        var width = 0
        var height = 0

        /**
         * 设置宽度
         */
        var specMode = MeasureSpec.getMode(widthMeasureSpec)
        var specSize = MeasureSpec.getSize(widthMeasureSpec)
        if (specMode == MeasureSpec.EXACTLY) {
            width = specSize
        } else if (specMode == MeasureSpec.AT_MOST) {
            width = paddingLeft + paddingRight
        }
        /**
         * 设置高度
         */
        specMode = MeasureSpec.getMode(heightMeasureSpec)
        specSize = MeasureSpec.getSize(heightMeasureSpec)
        if (specMode == MeasureSpec.EXACTLY) {
            height = specSize
        } else if (specMode == MeasureSpec.AT_MOST) {
            height = width / 10
        }
        setMeasuredDimension(width, height)
    }

    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val mWidth = measuredWidth.toFloat()
        val mHeight = measuredHeight.toFloat()

        //按比例计算进度条各部分的值
        val unit = min(mWidth / 300f, mHeight / 30f)
        val lineWidth = 12f * unit//5 * unit //线粗
        val offsetLength = 2.5f * unit //5f * unit留空
        //val height = 24f * unit //绘画区域的高度
        val progressWidth = 258f * unit //绘画区域的长度
        mPaint.isAntiAlias = true
        mPaint.strokeWidth = lineWidth
        mPaint.style = Paint.Style.STROKE
        mPaint.strokeCap = Cap.ROUND
        mPaint.color = Color.TRANSPARENT
        val offsetHeight = mHeight - (lineWidth / 2)
        var section = progressValue.toFloat() / 100f
        if (section > 1f) {
            section = 1f
        }
        val sectionThresholdVal = 0.03f
        val count = mColors.size
        val colors = IntArray(2)
        System.arraycopy(mColors, 0, colors, 0, count)

        //底部灰色背景，指示进度条总长度
        mPaint.shader = null
        mPaint.color = backgroundColor ?: Color.GRAY
        canvas.drawLine(
            offsetLength + section * progressWidth + 4.px(),
            offsetHeight,
            offsetLength + progressWidth,
            offsetHeight,
            mPaint
        )

        if (progressValue == 0) {
            return
        }

        if (section >= sectionThresholdVal) {
            //画出当前进度非透明进度背景，进度条
            mPaint.shader = null
            mPaint.color = Color.parseColor("#CCCCCC")
            canvas.drawLine(
                offsetLength + 4.px(), //+ section * progressWidth + 4.px(),
                offsetHeight,
                offsetLength + section * progressWidth + 4.px(),
                offsetHeight,
                mPaint
            )

            //设置渐变色区域,线性渐变
            val shader = LinearGradient(
                0f, 0f, offsetLength * 2 + progressWidth, 0f,
                mColors[0], mColors[1], Shader.TileMode.CLAMP
            )
            mPaint.shader = shader

            //画出渐变色进度条（两头圆角）
            canvas.drawLine(
                offsetLength+ 4.px(),// + section * progressWidth + 4.px(),
                offsetHeight,
                offsetLength + section * progressWidth + 4.px(),
                offsetHeight,
                mPaint
            )

            //画出渐变色进度条（方形）
            mPaint.strokeCap = Cap.SQUARE
            canvas.drawLine(
                offsetLength + section * progressWidth + 10.px(),
                offsetHeight,
                offsetLength + section * progressWidth + 10.px(),
                offsetHeight,
                mPaint
            )
        }

        //绘制旗帜图片
        val left = if (section < sectionThresholdVal) {
            0f
        } else {
            offsetLength + section * progressWidth + 10.px()//16.px()
        }
        mPaint.shader = null
        mPaint.color = Color.parseColor("#CCCCCC")
        mPaint.style = Paint.Style.FILL
        mPaint.strokeCap = Cap.BUTT
        val bitmap = BitmapFactory.decodeResource(resources, R.drawable.lib_market_canvas_flag)
        val diffHeight = mHeight - bitmap.height + 1.px()
        canvas.drawBitmap(
            bitmap,
            left,
            diffHeight,
            mPaint
        )
    }

    /***
     * 获取某一个百分比间的颜色,radio取值[0,1]
     */
    fun getColor(radio: Float): Int {
        val mStartColor = mColors[0]
        val mEndColor = mColors[1]
        val redStart = Color.red(mStartColor)
        val blueStart = Color.blue(mStartColor)
        val greenStart = Color.green(mStartColor)
        val redEnd = Color.red(mEndColor)
        val blueEnd = Color.blue(mEndColor)
        val greenEnd = Color.green(mEndColor)
        val red = (redStart + ((redEnd - redStart) * radio + 0.5)).toInt()
        val greed = (greenStart + ((greenEnd - greenStart) * radio + 0.5)).toInt()
        val blue = (blueStart + ((blueEnd - blueStart) * radio + 0.5)).toInt()
        return Color.argb(255, red, greed, blue)
    }
}