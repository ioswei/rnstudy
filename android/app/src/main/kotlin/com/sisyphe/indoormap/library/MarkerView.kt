package com.sisyphe.indoormap.library

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.AnimationSet
import android.view.animation.DecelerateInterpolator
import android.view.animation.ScaleAnimation
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibIndoorLayoutMarkerViewBinding
import com.sisyphe.toolkit.roundPx

class MarkerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibIndoorLayoutMarkerViewBinding.inflate(LayoutInflater.from(context), this, true)

    private var cachePropName = ""

    init {
        layoutParams = LayoutParams(104.roundPx(), 188.roundPx())
    }

    fun setPropName(propName: String) {
        if (propName.contains("不二生活") || propName.contains("童心宇宙")) {
            binding.libIndoorLayoutMarkerViewBackgroundShape.setBackgroundResource(R.drawable.lib_indoor_layout_marker_view_ic_in_side_shape_yellow)
            binding.libIndoorLayoutMarkerViewCenterView.setBackgroundColor(Color.parseColor("#E79522"))
            binding.libIndoorLayoutMarkerViewBackgroundCircle.setBackgroundResource(R.drawable.lib_indoor_layout_marker_view_ic_in_side_circle_yellow)
        } else {
            binding.libIndoorLayoutMarkerViewBackgroundShape.setBackgroundResource(R.drawable.lib_indoor_layout_marker_view_ic_in_side_shape_green)
            binding.libIndoorLayoutMarkerViewCenterView.setBackgroundColor(Color.parseColor("#048726"))
            binding.libIndoorLayoutMarkerViewBackgroundCircle.setBackgroundResource(R.drawable.lib_indoor_layout_marker_view_ic_in_side_circle_green)
        }

        if (propName.contains("不二生活")) {
            binding.libIndoorLayoutMarkerViewTagTitle.text = "商品在这个位置"
        } else {
            binding.libIndoorLayoutMarkerViewTagTitle.text = "图书在这个位置"
        }

        binding.libIndoorLayoutMarkerViewPropName.text = String.format("%s", propName)
        if (cachePropName != propName) {
            this.cachePropName = propName
            fadeIn()
        }
    }

    private fun fadeIn() {
        val animationSet = AnimationSet(false).apply {
            duration = 600
            startOffset = 100

            addAnimation(AlphaAnimation(0f, 1f).apply {
                duration = 500
                interpolator = DecelerateInterpolator()
                startOffset = 100
                fillBefore = true
                fillAfter = true
            })
            addAnimation(ScaleAnimation(
                0f, 1f, 0f, 1f,
                Animation.RELATIVE_TO_PARENT, .5f,
                Animation.RELATIVE_TO_PARENT, .5f
            ).apply {
                duration = 600
                interpolator = AccelerateInterpolator()
                fillBefore = true
                fillAfter = true
            })
        }

        binding.libIndoorLayoutMarkerViewTopView.startAnimation(animationSet)

        binding.libIndoorLayoutMarkerViewBottomView.startAnimation(ScaleAnimation(
            .2f, 1f, .2f, 1f,
            Animation.RELATIVE_TO_SELF, .5f,
            Animation.RELATIVE_TO_SELF, .5f
        ).apply {
            duration = 600
            interpolator = AccelerateInterpolator()
            fillBefore = true
            fillAfter = true
        })
    }

//    override fun setVisibility(visibility: Int) {
//        super.setVisibility(visibility)
//        when (visibility) {
//            View.VISIBLE -> {
//                binding.root.visibility = View.GONE
//            }
//
//            View.INVISIBLE -> {
//                binding.root.visibility = View.GONE
//            }
//
//            View.GONE -> {
//                binding.root.visibility = View.GONE
//            }
//        }
//    }

}