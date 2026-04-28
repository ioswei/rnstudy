package com.sisyphe.market.view

import android.content.Context
import androidx.viewpager.widget.ViewPager

/**
 * viewpager自适应高度
 */
class WarpViewPager(context: Context):ViewPager(context) {

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        var height = 0
        if (childCount > 0){
            for (i in 0..childCount){
                val child = getChildAt(i)
                child?.measure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
                val h = child?.measuredHeight?:0
                if (h > height){
                    height = h
                }
            }
        }
        val heightMeasureSpec1 = MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
        super.onMeasure(widthMeasureSpec, heightMeasureSpec1)

    }
}