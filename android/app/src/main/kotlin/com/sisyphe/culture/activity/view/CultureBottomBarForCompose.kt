package com.sisyphe.culture.activity.view

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.culture.component.CultureBottomBarComponent
import com.sisyphe.culture.component.CultureBottomBarLocalViewModel
import com.sisyphe.gaea.pojo.response.CultureDetailResponse

/**
 * 文化活动底部组件
 */
class CultureBottomBarForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val cultureBottomBarLocalViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(CultureBottomBarLocalViewModel::class.java)

    private var onRefreshLogic: (isCountdown: Boolean) -> Unit = {}
    private var onApplyLogic: () -> Unit = {}
    private var onRemindLogic: () -> Unit = {}

    fun setOnRefreshLogic(onRefreshLogic: (isCountdown: Boolean) -> Unit) {
        this.onRefreshLogic = onRefreshLogic
    }

    fun setOnApplyLogic(onApplyLogic: () -> Unit) {
        this.onApplyLogic = onApplyLogic
    }

    fun setOnRemindLogic(onRemindLogic: () -> Unit) {
        this.onRemindLogic = onRemindLogic
    }

    init {
        addView(ComposeView(context).apply {
            setContent {
                CultureBottomBarComponent(
                    modifier = Modifier.fillMaxSize(), cultureBottomBarLocalViewModel = cultureBottomBarLocalViewModel,
                    doApplyLogic = {
                        onApplyLogic.invoke()
                    },
                    doRemindLogic = {
                        onRemindLogic.invoke()
                    },
                    doRefreshLogic = { isCountdown ->
                        onRefreshLogic.invoke(isCountdown)
                    },
                )
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    fun insert(cultureInfoBean: CultureDetailResponse.CultureInfoBean, isApply: Boolean, activityId: String) {
        cultureBottomBarLocalViewModel.updateActivityId(activityId)
        cultureBottomBarLocalViewModel.updateCultureInfoBean(cultureInfoBean)
        cultureBottomBarLocalViewModel.updateIsApply(isApply)
    }

    fun updateCommentCount(commentCount: Int) {
        cultureBottomBarLocalViewModel.updateCommentCount(commentCount)
    }

    fun updateSubscribeStatus(isSubscribe: Boolean) {
        cultureBottomBarLocalViewModel.updateIsSubscribe(isSubscribe)
    }

}