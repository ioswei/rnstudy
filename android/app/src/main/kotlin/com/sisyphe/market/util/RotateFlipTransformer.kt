package com.sisyphe.market.util


import android.view.View
import androidx.viewpager.widget.ViewPager
import com.stx.xhb.androidx.transformers.BasePageTransformer
import com.troy.Trojan
import kotlin.math.abs

class RotateFlipTransformer(var isScalable: Boolean) : BasePageTransformer() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val ROTATION = 180.0f

    override fun transformPage(view: View, position: Float) {
        val viewPager = if (view.parent is ViewPager) {
            view.parent as ViewPager
        } else {
            return
        }
        setSize(view, position)
        val index = getRealPosition(viewPager, view)
        if (index < -1.0f) {
            handleInvisiblePage(view, index)
        } else if (index <= 0.0f) {
            handleLeftPage(view, index)
        } else if (index <= 1.0f) {
            handleRightPage(view, index)
        } else {
            handleInvisiblePage(view, index)
        }
    }

    private fun getRealPosition(viewPager: ViewPager, page: View): Float {
        val width = viewPager.measuredWidth - viewPager.paddingLeft - viewPager.paddingRight
        return (page.left - viewPager.scrollX - viewPager.paddingLeft).toFloat() / width
    }

    private fun setSize(page: View, position: Float) {
        if (!isScalable) return
        val percentage = 1f - abs(position - position / 20f)
        trojan.debug("percentage:$percentage")
        page.scaleX = if (position != 0f && position != 1f) {
            percentage
        } else {
            1f
        }
        page.scaleY = if (position != 0f && position != 1f) {
            percentage
        } else {
            1f
        }
    }


    override fun handleInvisiblePage(view: View, position: Float) {
    }

    override fun handleLeftPage(view: View, position: Float) {
        view.translationX = -view.width * position
        val rotation = ROTATION * position
        view.rotationY = rotation

        if (position > -0.5) {
            view.visibility = View.VISIBLE
        } else {
            view.visibility = View.INVISIBLE
        }
    }

    override fun handleRightPage(view: View, position: Float) {
        view.translationX = -view.width * position
        val rotation = ROTATION * position
        view.rotationY = rotation

        if (position < 0.5) {
            view.visibility = View.VISIBLE
        } else {
            view.visibility = View.INVISIBLE
        }
    }
}