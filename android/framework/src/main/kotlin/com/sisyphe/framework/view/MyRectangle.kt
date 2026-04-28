package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R


class MyRectangle : ConstraintLayout {

    private var widthWeight = 0f
    private var heightWeight = 0f

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    constructor(context: Context, attrs: AttributeSet?, defStyle: Int) : super(context, attrs, defStyle) {
        val array = getContext().theme.obtainStyledAttributes(attrs, R.styleable.MyRectangle, defStyle, 0)
        val n = array.indexCount
        for (i in 0 until n) {
            when (val arr = array.getIndex(i)) {
                R.styleable.MyRectangle_widthWeight -> widthWeight = array.getFloat(arr, 1f)
                R.styleable.MyRectangle_heightWeight -> heightWeight = array.getFloat(arr, 1f)
            }
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // For simple implementation, or internal size is always 0.
        // We depend on the container to specify the layout size of
        // our view. We can't really know what it is since we will be
        // adding and removing different arbitrary views and do not
        // want the layout to change as this happens.
        var widthMeasureSpecNow = widthMeasureSpec
        var heightMeasureSpecNow = heightMeasureSpec
        setMeasuredDimension(View.getDefaultSize(0, widthMeasureSpecNow), View.getDefaultSize(0, heightMeasureSpecNow))

        try {
            // Children are just made to fill our space.
            val childWidthSize = measuredWidth
            val childHeightSize: Int = (measuredWidth / widthWeight * heightWeight).toInt()
            // 高度和宽度
            widthMeasureSpecNow = MeasureSpec.makeMeasureSpec(childWidthSize, MeasureSpec.EXACTLY)
            heightMeasureSpecNow = MeasureSpec.makeMeasureSpec(childHeightSize, MeasureSpec.EXACTLY)
            super.onMeasure(widthMeasureSpecNow, heightMeasureSpecNow)
        } catch (e: Exception) {
            e.stackTrace
        }
    }

    fun setWeight(widthWeightValue: Float? = null, heightWeightValue: Float? = null) {
        widthWeightValue?.let { widthWeight = it }
        heightWeightValue?.let { heightWeight = it }
        requestLayout()
    }

}