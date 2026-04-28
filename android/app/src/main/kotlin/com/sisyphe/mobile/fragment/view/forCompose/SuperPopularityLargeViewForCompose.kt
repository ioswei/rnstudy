package com.sisyphe.mobile.fragment.view.forCompose

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import com.sisyphe.gaea.pojo.response.SpecialLargeModuleEntity
import com.sisyphe.mobile.components.LargeCoverListComponent
import com.sisyphe.mobile.viewModel.IndexViewModel

class SuperPopularityLargeViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private var onRefresh: (Int, String, String, List<SpecialLargeModuleEntity.SpecialLargeEntity>) -> Unit = { _, _, _, _ -> }

    fun setOnRefresh(onRefresh: (Int, String, String, List<SpecialLargeModuleEntity.SpecialLargeEntity>) -> Unit) {
        this.onRefresh = onRefresh
    }

    fun insert(indexViewModel: IndexViewModel, specialLargeEntity: SpecialLargeModuleEntity) {
        removeAllViews()

        addView(ComposeView(context).apply {
            setContent {
                LargeCoverListComponent(
                    modifier = Modifier.fillMaxWidth(),
                    indexViewModel = indexViewModel,
                    cardType = specialLargeEntity.cardType,
                    title = specialLargeEntity.title
                ) { index, cardType, title, specialLargeEntityList ->
                    onRefresh(index, cardType, title, specialLargeEntityList)
                }
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

        indexViewModel.updateSpecialLargeTitle(specialLargeEntity.title)
        indexViewModel.appendSpecialLargeEntityList(specialLargeEntity.cardType, specialLargeEntity.specialLargeEntityList)
        indexViewModel.updateSpecialLargeType(specialLargeEntity.cardType)
        indexViewModel.updateSpecialLargeIndex(specialLargeEntity.index, specialLargeEntity.cardType)
    }
}