package com.sisyphe.mobile.fragment.view.forCompose

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.ViewModelProvider
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.gaea.pojo.response.BannerInfo
import com.sisyphe.mobile.components.BannerComponent
import com.sisyphe.mobile.viewModel.IndexViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * 首页独家定制
 */
@AndroidEntryPoint
class BannerViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val indexViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(IndexViewModel::class.java)

    init {
        addView(ComposeView(context).apply {
            setContent {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.Transparent)
                ) {
                    BannerComponent(indexViewModel)
                }
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    fun insert(arrayList: List<BannerInfo.BannerEntity>) {
        indexViewModel.appendBannerEntityList(arrayList)
    }

    fun setBannerAutoPlay(isAutoPlay: Boolean) {
        indexViewModel.setBannerAutoPlay(isAutoPlay)
    }

}