package com.sisyphe.im.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Paint.Align.CENTER
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.sisyphe.toolkit.px

/**
 *Created by chm
 *on 2020/11/13
 */
class SlideBar @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {


    private var mIndexItems = mutableListOf<String>()
    var listener: OnSlideTouchListener? = null

    /**
     * the index in [.mIndexItems] of the current selected index item,
     * it's reset to -1 when the finger up
     */
    private var mCurrentIndex = -1
    private var selectIndex = -1

    /**
     * Y coordinate of the point where finger is touching,
     * the baseline is top of [.mStartTouchingArea]
     * it's reset to -1 when the finger up
     */
    private var mCurrentY = -1f

    private var mPaint: Paint = Paint()
    private var mTextColor = 0
    private var mTextSize = 0f

    /**
     * the height of each index item
     */
    private var mIndexItemHeight = 0f

    /**
     * height and width of [.mStartTouchingArea]
     */
    private var mBarHeight = 0f
    private var mBarWidth = 0f

    /**
     * the baseline of the first index item text to draw
     */
    private var mFirstItemBaseLineY = 0f

    init {
        mTextColor = Color.BLACK
        mTextSize = 12f.px()
        initPaint()
    }

    private fun initPaint() {
        mPaint.apply {
            isAntiAlias = true
            textSize = mTextSize
            color = mTextColor
            textAlign = CENTER
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val height = MeasureSpec.getSize(heightMeasureSpec)
        val fontMetrics = mPaint.fontMetrics
        mIndexItemHeight = fontMetrics.bottom - fontMetrics.top + 10
        mBarHeight = mIndexItems.size * mIndexItemHeight

        for (indexItem in mIndexItems) {
            mBarWidth = Math.max(mBarWidth, mPaint.measureText(indexItem))
        }
        mFirstItemBaseLineY = (height / 2 - mIndexItems.size * mIndexItemHeight / 2
                + (mIndexItemHeight / 2 - (fontMetrics.descent - fontMetrics.ascent) / 2)
                - fontMetrics.ascent)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        for (position in mIndexItems.indices) {
            val baseLineY = mFirstItemBaseLineY + mIndexItemHeight * position

            val scale = getItemScale(position)
            val alphaScale = if (position == mCurrentIndex) 255 else (255 * (1 - scale)).toInt()
            mPaint.alpha = alphaScale
            mPaint.textSize = mTextSize + mTextSize * scale
            var baseLineX: Float
            baseLineX = width - paddingRight - mBarWidth / 2

            mPaint.color = Color.BLACK

//            if (position == selectIndex) {
//                mPaint.color = ContextCompat.getColor(context, R.color.lib_im_slider_click_color)
//            } else {
//                mPaint.color = Color.BLACK
//            }

            if (mIndexItems.size > position) {
                canvas.drawText(
                    mIndexItems[position],
                    baseLineX,
                    baseLineY,
                    mPaint
                )
            }
        }

        mPaint.textSize = mTextSize
    }

    private fun getItemScale(index: Int): Float {
        var scale = 0f
        if (mCurrentIndex != -1) {
            val distance = Math.abs(mCurrentY - (mIndexItemHeight * index + mIndexItemHeight / 2)) / mIndexItemHeight
            scale = 1 - distance * distance / 16
            scale = Math.max(scale, 0f)
        }
        return scale
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val currentY = event.y.toInt()
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                refreshLetterIndex(currentY)
            }

            MotionEvent.ACTION_MOVE -> {
                refreshLetterIndex(currentY)
            }

        }

        return true
    }

    private fun refreshLetterIndex(y: Int) {
        mCurrentY = y - (height / 2 - mBarHeight / 2)
        if (mCurrentY <= 0) {
            selectIndex = 0
        } else {
            selectIndex = (mCurrentY / mIndexItemHeight).toInt()
            if (selectIndex >= mIndexItems.size) {
                selectIndex = mIndexItems.size - 1
            }
        }
        if (mIndexItems.size > selectIndex) {
            listener?.onTouchListener(mIndexItems[selectIndex])
        }

        invalidate()
    }

    fun setTextColor(color: Int) {
        mTextColor = color
        mPaint.color = color
        invalidate()
    }


    fun setTextSize(size: Float) {
        if (mTextSize == size) {
            return
        }
        mTextSize = size
        mPaint.textSize = size
        invalidate()
    }

    interface OnSlideTouchListener {
        fun onTouchListener(letter: String)
    }

    fun setLetters(pinYinList: HashSet<String>) {
        mIndexItems.clear()
//        mIndexItems.add("定位")
        for (value in pinYinList) {
            mIndexItems.add(value)
        }
        requestLayout()
    }

    /**
     * 监听listView滑动，动态改变当前游标
     */
    fun onListViewScroll(letter: String) {
        for (index in mIndexItems.indices) {
            if (letter == mIndexItems[index]) {
                selectIndex = index
                invalidate()
                return
            }
        }
    }

}