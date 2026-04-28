package com.sisyphe.culture.activity.view

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.culture.component.CultureVipProductLocalViewModel
import com.sisyphe.culture.component.VipsProductListComponent
import com.sisyphe.gaea.pojo.response.CultureProductListResponse.CultureProductListEntity

class VipsProductListViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val cultureVipProductLocalViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(CultureVipProductLocalViewModel::class.java)

    private var oneKeyPurchaseClick: (List<CultureProductListEntity>) -> Unit = {}

    fun setOneKeyPurchaseClick(oneKeyPurchaseClick: (List<CultureProductListEntity>) -> Unit) {
        this.oneKeyPurchaseClick = oneKeyPurchaseClick
    }

    init {
        addView(
            ComposeView(context).apply {
                setContent {
                    VipsProductListComponent(modifier = Modifier.fillMaxWidth(), cultureVipProductLocalViewModel = cultureVipProductLocalViewModel) {
                        oneKeyPurchaseClick.invoke(it)
                    }
                }
            },
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        )
    }

    fun insert(vipProductList: List<CultureProductListEntity>) {
        cultureVipProductLocalViewModel.insertVipProductList(vipProductList)
    }
}