package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.haibin.calendarview.Calendar
import com.haibin.calendarview.MonthView
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx

class FootprintMonthView(context: Context) : MonthView(context) {

    /**
     * 自定义魅族标记的文本画笔
     */
    private val mTextPaint = Paint()

    /**
     * 自定义魅族标记的圆形背景
     */
    private val mSchemeBasicPaint = Paint()
    private var mRadio = 0f
    private var mPadding = 0
    private var mSchemeBaseLine = 0f

    init {
        mTextPaint.textSize = 8f.roundPx().toFloat()
        mTextPaint.color = -0x1
        mTextPaint.isAntiAlias = true
        mTextPaint.isFakeBoldText = true

        mSchemeBasicPaint.isAntiAlias = true
        mSchemeBasicPaint.style = Paint.Style.FILL
        mSchemeBasicPaint.textAlign = Paint.Align.CENTER
        mSchemeBasicPaint.isFakeBoldText = true
        mRadio = 7f.roundPx().toFloat()
        mPadding = 4f.roundPx()
        val metrics = mSchemeBasicPaint.fontMetrics
        mSchemeBaseLine = mRadio - metrics.descent + (metrics.bottom - metrics.top) / 2 + 1f.roundPx().toFloat()
    }

    /**
     * 绘制选中的日子
     *
     * @param canvas    canvas
     * @param calendar  日历日历calendar
     * @param x         日历Card x起点坐标
     * @param y         日历Card y起点坐标
     * @param hasScheme hasScheme 非标记的日期
     * @return true 则绘制onDrawScheme，因为这里背景色不是互斥的
     */
    override fun onDrawSelected(canvas: Canvas?, calendar: Calendar?, x: Int, y: Int, hasScheme: Boolean): Boolean {
        mSelectedPaint.style = Paint.Style.FILL
        val radius = when {
            mItemWidth > mItemHeight -> {
                mItemHeight / 2F
            }
            mItemWidth == mItemHeight -> {
                mItemWidth / 2F
            }
            mItemWidth < mItemHeight -> {
                mItemWidth / 2F
            }
            else -> {
                mItemWidth / 2F
            }
        }
        if (hasScheme) {
            canvas?.drawCircle(x + mItemWidth / 2F, y + mItemHeight / 2F + 0F.px(), radius - 8F, mSelectedPaint)
        } else {
            canvas?.drawCircle(x + mItemWidth / 2F, y + mItemHeight / 2F, radius - 8F, mSelectedPaint)
        }
        return true
    }

    /**
     * 绘制标记的事件日子
     *
     * @param canvas   canvas
     * @param calendar 日历calendar
     * @param x        日历Card x起点坐标
     * @param y        日历Card y起点坐标
     */
    override fun onDrawScheme(canvas: Canvas?, calendar: Calendar?, x: Int, y: Int) {
        mSchemeBasicPaint.color = calendar?.schemeColor ?: Color.parseColor("#000000")
        canvas?.drawCircle(x + mItemWidth / 2F, y + mItemHeight - 8F.px(), 2F.px(), if (!isSelected(calendar)) mSchemeBasicPaint else mSelectTextPaint)
    }

    private fun getTextWidth(text: String): Float {
        return mTextPaint.measureText(text)
    }

    /**
     * 绘制文本
     *
     * @param canvas     canvas
     * @param calendar   日历calendar
     * @param x          日历Card x起点坐标
     * @param y          日历Card y起点坐标
     * @param hasScheme  是否是标记的日期
     * @param isSelected 是否选中
     */
    override fun onDrawText(canvas: Canvas?, calendar: Calendar?, x: Int, y: Int, hasScheme: Boolean, isSelected: Boolean) {
        val cx = x + mItemWidth / 2F
        val cy = y + mItemHeight / 2F + 12F

        val isInRange = isInRange(calendar)

        when {
            isSelected -> {
                canvas?.drawText(
                    calendar?.day.toString(),
                    cx,
                    cy,
                    mSelectTextPaint
                )
            }
            hasScheme -> {
                canvas?.drawText(
                    if (calendar?.isCurrentDay == true && isInRange) "今" else calendar?.day.toString(),
                    cx,
                    cy,
                    if (calendar?.isCurrentDay == true && isInRange) mCurDayTextPaint else if (calendar?.isCurrentMonth == true && isInRange) mSchemeTextPaint else mOtherMonthTextPaint
                )
            }
            else -> {
                canvas?.drawText(
                    if (calendar?.isCurrentDay == true && isInRange) "今" else calendar?.day.toString(),
                    cx,
                    cy,
                    if (calendar?.isCurrentDay == true && isInRange) mCurDayTextPaint else if (calendar?.isCurrentMonth == true && isInRange) mCurMonthTextPaint else
                        mOtherMonthTextPaint.apply {
                            color = Color.parseColor("#7A7A7A")
                        }
                )
            }
        }
    }
}