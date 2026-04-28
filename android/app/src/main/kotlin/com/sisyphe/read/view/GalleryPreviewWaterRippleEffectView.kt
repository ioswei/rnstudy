package com.sisyphe.read.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.databinding.LibReadViewGalleryPreviewViewPagerAnimItemBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope


/**
 * 支持滑动的viewpager 且能够右滑退出
 */

@AndroidEntryPoint
class GalleryPreviewWaterRippleEffectView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {
    var mBinding: LibReadViewGalleryPreviewViewPagerAnimItemBinding

    init {
        mBinding =
            LibReadViewGalleryPreviewViewPagerAnimItemBinding.inflate(LayoutInflater.from(context), this, true)
        initView()
    }

    fun initView() {

    }


}