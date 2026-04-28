package com.sisyphe.mobile.fragment.view.forCompose

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import com.sisyphe.gaea.pojo.response.ShortModuleEntity
import com.sisyphe.mobile.components.ShortBooksComponent
import com.sisyphe.mobile.viewModel.IndexViewModel

class ShortBookViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null,
    val indexViewModel: IndexViewModel,
    private val guideIndexViewModel: IndexViewModel
) : FrameLayout(context, attrs) {

    private var dataIdChangeObserve by mutableIntStateOf(0)

    init {
        addView(ComposeView(context).apply {
            setContent {
                SetContentView()
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    @Composable
    fun SetContentView() {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Color.Transparent)
        ) {
            if (dataIdChangeObserve >= 0) {
                ShortBooksComponent(indexViewModel = indexViewModel, guideIndexViewModel = guideIndexViewModel)
            }
        }
    }

    fun insert(shortModuleEntity: ShortModuleEntity) {
        indexViewModel.updateShortBookModuleTitle(shortModuleEntity.title)
        indexViewModel.updateShortBookModuleList(shortModuleEntity.specialShortEntityList)
        indexViewModel.updateShortBookModuleType(shortModuleEntity.cardType)
    }

}