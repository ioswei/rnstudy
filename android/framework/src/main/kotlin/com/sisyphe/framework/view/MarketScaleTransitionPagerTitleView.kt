package com.sisyphe.framework.view

import android.content.Context
import net.lucode.hackware.magicindicator.buildins.commonnavigator.titles.ColorTransitionPagerTitleView
import android.widget.LinearLayout
import com.sisyphe.framework.widget.fonts.enumetation.ConstantEnum
import com.sisyphe.framework.widget.fonts.utils.TextTypeFaceUtil

/**
 * 带颜色渐变和缩放的指示器标题
 */
class MarketScaleTransitionPagerTitleView(context: Context?) : ColorTransitionPagerTitleView(context) {
    var minScale = 0.82f
    private var widthMeasureSpec = 0f

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        setPadding(0,0,0,0)
        widthMeasureSpec = paint.measureText(text.toString()) + paddingLeft + paddingRight
    }

    override fun onEnter(index: Int, totalCount: Int, enterPercent: Float, leftToRight: Boolean) {
        super.onEnter(index, totalCount, enterPercent, leftToRight) // 实现颜色渐变
        pivotX = 2f
        pivotY = measuredHeight / 1.1f
        val scale = minScale + (1.0f - minScale) * enterPercent
        scaleX = scale
        scaleY = scale
        val margin = -(widthMeasureSpec * (1 - minScale) * (1 - enterPercent)).toInt()
        if (layoutParams is LinearLayout.LayoutParams){
            val lp = layoutParams as LinearLayout.LayoutParams
            lp.setMargins(lp.leftMargin, 0, margin, 0)
            layoutParams = lp
        }
    }

    override fun onLeave(index: Int, totalCount: Int, leavePercent: Float, leftToRight: Boolean) {
        super.onLeave(index, totalCount, leavePercent, leftToRight) // 实现颜色渐变
        pivotX = 2f
        pivotY = measuredHeight / 1.1f
        val scale = 1.0f + (minScale - 1.0f) * leavePercent
        scaleX = scale
        scaleY = scale
        val margin = -(widthMeasureSpec * (1 - minScale) * leavePercent).toInt()
        if (layoutParams is LinearLayout.LayoutParams){
            val lp = layoutParams as LinearLayout.LayoutParams
            lp.setMargins(lp.leftMargin, 0, margin, 0)
            layoutParams = lp
        }
    }

    override fun onSelected(index: Int, totalCount: Int) {
        super.onSelected(index, totalCount)
        typeface = TextTypeFaceUtil.getTypeFace(ConstantEnum.TextTypeFaceEnum.BOLD)
//        typeface = if(index==1){
//            TextTypeFaceUtil.getChildTypeFace(ConstantEnum.TextTypeFaceEnum.BOLD)
//        }else {
//            TextTypeFaceUtil.getTypeFace(ConstantEnum.TextTypeFaceEnum.BOLD)
//        }
    }

    override fun onDeselected(index: Int, totalCount: Int) {
        super.onDeselected(index, totalCount)
        typeface = TextTypeFaceUtil.getTypeFace(ConstantEnum.TextTypeFaceEnum.REGULAR)
//        typeface = if(index==1){
//            TextTypeFaceUtil.getChildTypeFace(ConstantEnum.TextTypeFaceEnum.REGULAR)
//        }else {
//            TextTypeFaceUtil.getTypeFace(ConstantEnum.TextTypeFaceEnum.REGULAR)
//        }
    }
}