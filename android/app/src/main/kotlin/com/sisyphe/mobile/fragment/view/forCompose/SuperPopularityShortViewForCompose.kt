package com.sisyphe.mobile.fragment.view.forCompose

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.gaea.pojo.response.SpecialShortModuleEntity
import com.sisyphe.mobile.components.ShortCoverListComponent
import com.sisyphe.mobile.viewModel.IndexViewModel

class SuperPopularityShortViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null,
    var guideIndexViewModel: IndexViewModel
) : FrameLayout(context, attrs) {

    private val indexViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(IndexViewModel::class.java)

    private var onRefresh: (Int) -> Unit = {}

    fun setOnRefresh(onRefresh: (Int) -> Unit) {
        this.onRefresh = onRefresh
    }

    init {
        addView(ComposeView(context).apply {
            setContent {
                ShortCoverListComponent(
                    modifier = Modifier
                        .fillMaxWidth(),
                    indexViewModel = indexViewModel,
                    guideIndexViewModel = guideIndexViewModel
                ) {
                    onRefresh(it)
                }
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    fun insert(specialShortEntity: SpecialShortModuleEntity) {
        indexViewModel.appendSpecialShortEntityList(specialShortEntity.hasNextPage, specialShortEntity.specialShortEntityList, specialShortEntity.cardType)
        indexViewModel.updateSpecialShortType(specialShortEntity.cardType)
        indexViewModel.updateSpecialShortIndex(specialShortEntity.index)
    }
}