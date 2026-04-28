package com.sisyphe.mobile.fragment.view.forCompose

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import com.sisyphe.gaea.pojo.response.CategoryEntity
import com.sisyphe.gaea.pojo.response.RecommendCategoryModuleEntity
import com.sisyphe.mobile.components.RecommendComponent
import com.sisyphe.mobile.viewModel.IndexViewModel

/**
 * 新书推荐View，用于兼容 Android view；后期可移除
 */
@OptIn(ExperimentalFoundationApi::class)
class BestSellingBookViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null,
    var indexViewModel: IndexViewModel
) : FrameLayout(context, attrs) {

    private var refreshDataBlock: ((
        title: String?,
        categoryLabelList: List<CategoryEntity>?,
        categoryFirstPageList: List<RecommendCategoryModuleEntity.RecommendCategoryPageEntity>?
    ) -> Unit)? = null

    init {
        addView(ComposeView(context).apply {
            setContent {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.Transparent)
                ) {
                    RecommendComponent(indexViewModel = indexViewModel) { title, categoryLabelList, categoryFirstPageList ->
                        refreshDataBlock?.invoke(title, categoryLabelList, categoryFirstPageList)
                    }
                }
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    internal fun insert(
        recommendCategoryModuleEntity: RecommendCategoryModuleEntity?, refreshDataBlock: (
            title: String?,
            categoryLabelList: List<CategoryEntity>?,
            categoryFirstPageList: List<RecommendCategoryModuleEntity.RecommendCategoryPageEntity>?
        ) -> Unit
    ) {
        recommendCategoryModuleEntity?.let {
            indexViewModel.appendCategoryList(recommendCategoryModuleEntity.recommendLabelList)
            indexViewModel.appendCategoryProductList(recommendCategoryModuleEntity.recommendFirstPageList)
            indexViewModel.appendCategoryCardType(recommendCategoryModuleEntity.cardType)
            indexViewModel.appendCategoryBestsellingTitle(recommendCategoryModuleEntity.recommendTitle)
            indexViewModel.updateBestSellingType(recommendCategoryModuleEntity.cardType)
        }
        this.refreshDataBlock = refreshDataBlock
    }
}