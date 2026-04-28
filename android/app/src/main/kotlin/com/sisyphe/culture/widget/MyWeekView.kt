package com.sisyphe.culture.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.haibin.calendarview.Calendar
import com.haibin.calendarview.WeekView
import com.sisyphe.toolkit.roundPx

class MyWeekView(context: Context?) : WeekView(context) {

    private val mTextPaint: Paint = Paint()

    private val mSchemeBasicPaint: Paint = Paint()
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
        mSchemeBasicPaint.color = -0x12acad
        mSchemeBasicPaint.isFakeBoldText = true
        mRadio = 7f.roundPx().toFloat()
        mPadding = 4f.roundPx()
        val metrics = mSchemeBasicPaint.fontMetrics
        mSchemeBaseLine = mRadio - metrics.descent + (metrics.bottom - metrics.top) / 2 + 1f.roundPx()
    }

    /**
     * @param canvas    canvas
     * @param calendar  日历日历calendar
     * @param x         日历Card x起点坐标
     * @param hasScheme hasScheme 非标记的日期
     * @return true 则绘制onDrawScheme，因为这里背景色不是是互斥的
     */
    override fun onDrawSelected(canvas: Canvas?, calendar: Calendar?, x: Int, hasScheme: Boolean): Boolean {
        mSelectedPaint.style = Paint.Style.FILL
        canvas?.drawRect((x + mPadding).toFloat(), mPadding.toFloat(), (x + mItemWidth - mPadding).toFloat(), (mItemHeight - mPadding).toFloat(), mSelectedPaint)
        return true
    }

    override fun onDrawScheme(canvas: Canvas?, calendar: Calendar?, x: Int) {
        mSchemeBasicPaint.color = calendar?.schemeColor ?: Color.parseColor("#000000")

        canvas?.drawCircle(x + mItemWidth - mPadding - mRadio / 2, mPadding + mRadio, mRadio, mSchemeBasicPaint)

        calendar?.scheme?.let {
            canvas?.drawText(
                it,
                x + mItemWidth - mPadding - mRadio / 2 - getTextWidth(calendar.scheme) / 2,
                mPadding + mSchemeBaseLine, mTextPaint
            )
        }
    }

    private fun getTextWidth(text: String): Float {
        return mTextPaint.measureText(text)
    }

    override fun onDrawText(canvas: Canvas?, calendar: Calendar?, x: Int, hasScheme: Boolean, isSelected: Boolean) {
        val cx = x + mItemWidth / 2
        val top = -mItemHeight / 6

        val isInRange = isInRange(calendar)

        when {
            isSelected -> {
                canvas?.drawText(
                    java.lang.String.valueOf(calendar?.day), cx.toFloat(), mTextBaseLine + top,
                    mSelectTextPaint
                )
                calendar?.lunar?.let { canvas?.drawText(it, cx.toFloat(), mTextBaseLine + mItemHeight / 10, mSelectedLunarTextPaint) }
            }
            hasScheme -> {
                canvas?.drawText(
                    java.lang.String.valueOf(calendar?.day), cx.toFloat(), mTextBaseLine + top,
                    if (calendar?.isCurrentMonth == true && isInRange) mSchemeTextPaint else mOtherMonthTextPaint
                )
                calendar?.lunar?.let { canvas?.drawText(it, cx.toFloat(), mTextBaseLine + mItemHeight / 10, mCurMonthLunarTextPaint) }
            }
            else -> {
                canvas?.drawText(
                    java.lang.String.valueOf(calendar?.day), cx.toFloat(), mTextBaseLine + top,
                    if (calendar?.isCurrentDay == true && isInRange) mCurDayTextPaint else if (calendar?.isCurrentMonth == true && isInRange) mCurMonthTextPaint else mOtherMonthTextPaint
                )
                calendar?.lunar?.let {
                    canvas?.drawText(
                        it, cx.toFloat(), mTextBaseLine + mItemHeight / 10,
                        if (calendar.isCurrentDay && isInRange) mCurDayLunarTextPaint else if (calendar.isCurrentMonth) mCurMonthLunarTextPaint else mOtherMonthLunarTextPaint
                    )
                }
            }
        }
    }
}