package com.sisyphe.mobile.fragment.view.forCompose

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import com.lego.design.lego_design_spacing_m
import com.sisyphe.gaea.pojo.response.CategoryEntity
import com.sisyphe.gaea.pojo.response.CategoryModuleEntity
import com.sisyphe.mobile.components.BooksCategoryComponent
import com.sisyphe.mobile.components.BooksCategoryComponentBean
import com.sisyphe.mobile.viewModel.IndexViewModel

class CategoryBookViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, var indexViewModel: IndexViewModel
) : FrameLayout(context, attrs) {

    private var refreshDataBlock: ((
        title: String?,
        categoryLabelList: List<CategoryEntity>?,
        categoryFirstPageList: List<CategoryModuleEntity.CategoryPageEntity>?
    ) -> Unit)? = null

    private var dataIdChangeObserve by mutableIntStateOf(0)
    private var dataId: String = ""

    init {
        addView(ComposeView(context).apply {
            setContent {
                setContentView()
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    @Composable
    fun setContentView() {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Color.Transparent)
        ) {
            if (dataIdChangeObserve >= 0) {
                BooksCategoryComponent(dataId = dataId, indexViewModel = indexViewModel) { title, categoryLabelList, categoryFirstPageList ->
                    refreshDataBlock?.invoke(title, categoryLabelList, categoryFirstPageList)
                }
            }
        }
    }

    fun insert(
        categoryModuleEntity: CategoryModuleEntity,
        refreshDataBlock: (
            title: String?,
            categoryLabelList: List<CategoryEntity>?,
            categoryFirstPageList: List<CategoryModuleEntity.CategoryPageEntity>?
        ) -> Unit
    ) {
        val categoryBean = indexViewModel.booksCategoryComponentList.find { bean ->
            bean.categoryModuleEntity === categoryModuleEntity
        } ?: run {
            val bean = BooksCategoryComponentBean(
                id = "${System.currentTimeMillis()}",
                categoryModuleEntity = categoryModuleEntity
            )
            indexViewModel.appendCategoryComponent(bean)
            bean
        }
        dataId = categoryBean.id
        dataIdChangeObserve += 1
        categoryBean.apply {
            appendCategoryLabelList(categoryModuleEntity.categoryLabelList)
            appendCategoryPageList(categoryModuleEntity.categoryFirstPageList)
            appendCategoryComponentTitle(categoryModuleEntity.title)
            appendHasNextPage(categoryModuleEntity.hasNextPage)
            appendCardType(categoryModuleEntity.cardType)
        }
        this.refreshDataBlock = refreshDataBlock
    }

}