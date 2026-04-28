package com.sisyphe.mobile.fragment.view.forCompose

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import com.sisyphe.gaea.pojo.response.InsertBannerEntity
import com.sisyphe.mobile.components.InsertBannerAdvComponent
import com.sisyphe.mobile.viewModel.IndexViewModel

class InsertBannerAdvViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    fun insert(indexViewModel: IndexViewModel, insertBannerEntity: InsertBannerEntity) {
        removeAllViews()
        addView(ComposeView(context).apply {
            setContent {
                InsertBannerAdvComponent(
                    modifier = Modifier.fillMaxWidth(),
                    cardType = insertBannerEntity.cardType,
                    indexViewModel = indexViewModel
                )
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

        indexViewModel.updateInsertBannerEntity(insertBannerEntity.cardType, insertBannerEntity.bannerList)
    }
}