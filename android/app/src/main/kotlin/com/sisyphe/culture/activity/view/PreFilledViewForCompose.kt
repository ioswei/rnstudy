package com.sisyphe.culture.activity.view

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.culture.component.CulturePreFilledComponent
import com.sisyphe.culture.component.CulturePreFilledLocalViewModel
import com.sisyphe.gaea.pojo.response.CultureDetailResponse

/**
 * 预填写组件
 */
class PreFilledViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val culturePreFilledLocalViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(CulturePreFilledLocalViewModel::class.java)

    init {
        addView(ComposeView(context).apply {
            setContent {
                CulturePreFilledComponent(modifier = Modifier.fillMaxSize(), culturePreFilledLocalViewModel = culturePreFilledLocalViewModel)
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    fun insert(cultureInfoBean: CultureDetailResponse.CultureInfoBean, activityId: String) {
        culturePreFilledLocalViewModel.updateCultureInfoBean(cultureInfoBean, activityId)
    }

    fun updateDistanceContent(distanceContent: String) {
        culturePreFilledLocalViewModel.updateDistanceContent(distanceContent)
    }

}