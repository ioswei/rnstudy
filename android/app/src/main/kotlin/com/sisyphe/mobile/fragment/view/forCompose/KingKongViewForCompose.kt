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
import com.sisyphe.gaea.pojo.response.KingKongInfo
import com.sisyphe.mobile.components.KingKongComponent
import com.sisyphe.mobile.viewModel.IndexViewModel

/**
 * 金刚区包装 View，用于兼容 Android view；后期可移除
 */
class KingKongViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private val indexViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(IndexViewModel::class.java)

    init {
        addView(ComposeView(context).apply {
            setContent {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.Transparent)
                ) {
                    KingKongComponent(indexViewModel = indexViewModel)
                }
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    internal fun insert(kingKongInfo: KingKongInfo) {
        indexViewModel.appendKingKongEntityList(kingKongInfo.kingKongList)
    }
}