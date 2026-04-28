package com.sisyphe.market.view.swipper


import android.view.View
import androidx.viewpager.widget.ViewPager.PageTransformer
import com.troy.Trojan
import kotlin.math.abs
import kotlin.math.floor


class OverlayTransformer : PageTransformer {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private var scaleOffset = 100f
    private var transOffset = 85f
    var overlayCount: Int
        private set

    constructor(overlayCount: Int) {
        this.overlayCount = overlayCount
    }

    constructor(overlayCount: Int, scaleOffset: Float, transOffset: Float) {
        this.overlayCount = overlayCount
        if (scaleOffset.compareTo(-1f) != 0) this.scaleOffset = scaleOffset
        if (transOffset.compareTo(-1f) != 0) this.transOffset = transOffset
    }

    override fun transformPage(page: View, position: Float) {
        if (position <= 0.0f) { //当前页
            page.translationX = 0f
            page.alpha = 1 - 0.5f * abs(position)
            page.isClickable = true
        } else {
            otherTrans(page, position)
            page.isClickable = false
        }
    }

    private fun otherTrans(page: View, position: Float) {
        try {
            //缩放比例
            val scale = (page.width - scaleOffset * position) / page.width.toFloat()
            page.scaleX = scale
            page.scaleY = scale
            page.alpha = 1f
            if (position > overlayCount - 1 && position < overlayCount) { //当前页向右滑动时,最右面第四个及以后页面应消失
                val curPositionOffset = transOffset * floor(position.toDouble()).toFloat() //向下取整
                val lastPositionOffset =
                    transOffset * floor((position - 1).toDouble()).toFloat() //上一个卡片的偏移量
                val singleOffset = 1 - abs(position % position.toInt())
                val transX: Float =
                    -page.width * position + (lastPositionOffset + singleOffset * (curPositionOffset - lastPositionOffset))
                page.translationX = transX
            } else if (position <= overlayCount - 1) {
                val transX: Float = -page.width * position + transOffset * position
                page.translationX = transX
            } else {
                page.alpha = 0f
                //page.setTranslationX(0); //不必要的隐藏在下面
            }
        } catch (e: Exception) {
            trojan.exception(e)
        }
    }
}