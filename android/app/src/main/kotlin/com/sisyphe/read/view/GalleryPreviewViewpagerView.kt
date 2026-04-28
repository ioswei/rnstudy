package com.sisyphe.read.view

import android.animation.ValueAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.viewpager.widget.ViewPager
import com.sisyphe.mobile.databinding.LibReadViewGalleryPreviewBinding
import com.sisyphe.toolkit.px
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope


/**
 * 支持滑动的viewpager 且能够右滑退出
 */

@AndroidEntryPoint
class GalleryPreviewViewpagerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {
    var mBinding: LibReadViewGalleryPreviewBinding
    var mGalleryViewpagerViewListener: GalleryViewpagerViewListener? = null
    var mNowChoseIndex = 0
    var mMaxAlphaValue = 80.px()

    init {
        mBinding =
            LibReadViewGalleryPreviewBinding.inflate(LayoutInflater.from(context), this, true)
        initView()
    }

    fun initView() {
        mBinding.libReadViewGalleryPreviewGalleryBackToHome.translationX = -mMaxAlphaValue
        mBinding.libReadViewGalleryPreviewGalleryBackToHomeLayout.setRightSlideListener(object : GalleryBackToHomeLayout.RightSlideListener {
            override fun value(float: Float) {
                val value = float - mMaxAlphaValue
                if (mNowChoseIndex != 0) {
                    return
                }

                if (value >= 0) {
                    showAlpha(mMaxAlphaValue)
                    mBinding.libReadViewGalleryPreviewGalleryBackToHome.translationX = 0f
                    return
                }
                showAlpha(float)
                mBinding.libReadViewGalleryPreviewGalleryBackToHome.translationX = value
            }

            override fun isDone(float: Float) {
                if (float - mMaxAlphaValue >= 0) {
                    mGalleryViewpagerViewListener?.isDone()

                } else {
                    tryTransfer(float)
                }
            }
        })
    }

    fun showAlpha(float: Float) {
        mBinding.libReadViewGalleryPreviewGalleryBackToHome.alpha = float / mMaxAlphaValue
    }


    private fun tryTransfer(current: Float) {
        val animator = ValueAnimator.ofFloat(current, 0f)
        animator.duration = 200
        animator.addUpdateListener { valueAnimator: ValueAnimator ->
            val value = valueAnimator.animatedValue as Float + (-100).px()
            mBinding.libReadViewGalleryPreviewGalleryBackToHome.translationX = value
        }
        animator.start()
    }


    fun setNowSelectIndex(nowChoseIndex: Int) {
        mNowChoseIndex = nowChoseIndex
        mBinding.libReadViewGalleryPreviewGalleryBackToHomeLayout.setNowSelectIndex(nowChoseIndex)
    }


    fun getViewpager(): ViewPager {
        return mBinding.libReadLayoutGalleryPreviewViewPager
    }

    fun setGalleryViewpagerViewListener(galleryViewpagerViewListener: GalleryViewpagerViewListener) {
        mGalleryViewpagerViewListener = galleryViewpagerViewListener
    }

    interface GalleryViewpagerViewListener {
        fun isDone()
    }


}