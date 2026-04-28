package com.sisyphe.culture.activity.view

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.culture.component.CultureSessionListComponent
import com.sisyphe.culture.component.CultureSessionListViewModel
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.toolkit.roundPx

class CultureSessionListViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val cultureSessionListViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application)
        .create(CultureSessionListViewModel::class.java)

    private var onSessionListClick: (CultureDetailResponse.CultureInfoBean.TourActivity.ActivityInfo) -> Unit = {}

    fun setOnSessionListClick(onSessionListClick: (CultureDetailResponse.CultureInfoBean.TourActivity.ActivityInfo) -> Unit) {
        this.onSessionListClick = onSessionListClick
    }

    init {
        addView(ComposeView(context).apply {
            setContent {
                CultureSessionListComponent(
                    modifier = Modifier.fillMaxSize(),
                    cultureSessionListViewModel = cultureSessionListViewModel
                ) {
                    onSessionListClick(it)
                }
            }
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 58f.roundPx())
        })
    }

    fun insert(
        activityId: String,
        sessionList: List<CultureDetailResponse.CultureInfoBean.TourActivity.ActivityInfo>,
        tourActivityId: String
    ) {
        cultureSessionListViewModel.updateActivityId(activityId)
        cultureSessionListViewModel.updateSessionList(sessionList)
        cultureSessionListViewModel.updateTourActivityId(tourActivityId)
    }
}