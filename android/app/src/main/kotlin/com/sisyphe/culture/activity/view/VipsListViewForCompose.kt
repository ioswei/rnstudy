package com.sisyphe.culture.activity.view

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.culture.adapter.entity.VipsEntity
import com.sisyphe.culture.component.CultureVipsLocalViewModel
import com.sisyphe.culture.component.VipsListComponent

class VipsListViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val cultureVipsLocalViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(CultureVipsLocalViewModel::class.java)

    init {
        addView(
            ComposeView(context).apply {
                setContent {
                    VipsListComponent(cultureVipsLocalViewModel = cultureVipsLocalViewModel)
                }
            },
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        )
    }

    fun insert(vipsList: List<VipsEntity>) {
        cultureVipsLocalViewModel.insertVipsList(vipsList)
    }
}