package com.sisyphe.mobile.fragment.view.forCompose

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import com.sisyphe.gaea.pojo.response.NewArrivalBookModuleEntity
import com.sisyphe.mobile.components.NewArrivalComponent
import com.sisyphe.mobile.viewModel.IndexViewModel

class NewArrivalViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private var onRefresh: (Int, String) -> Unit = { _, _ -> }

    fun setOnRefresh(onRefresh: (Int, String) -> Unit) {
        this.onRefresh = onRefresh
    }

    fun insert(indexViewModel: IndexViewModel, newArrivalBookModuleEntity: NewArrivalBookModuleEntity) {
        removeAllViews()

        addView(ComposeView(context).apply {
            setContent {
                NewArrivalComponent(
                    newArrivalBookModuleEntity = newArrivalBookModuleEntity,
                    modifier = Modifier.fillMaxWidth(),
                ) { index, cardType ->
                    onRefresh(index, cardType)
                }
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

//        indexViewModel.updateNewArrivalBookTitle(newArrivalBookModuleEntity.title)
//        indexViewModel.appendNewArrivalBookList(newArrivalBookModuleEntity.cardType, newArrivalBookModuleEntity.newArrivalBookEntity)
//        indexViewModel.updateNewArrivalBookCardType(newArrivalBookModuleEntity.cardType)
//        indexViewModel.updateNewArrivalBookIndex(newArrivalBookModuleEntity.index, newArrivalBookModuleEntity.cardType)
    }

}