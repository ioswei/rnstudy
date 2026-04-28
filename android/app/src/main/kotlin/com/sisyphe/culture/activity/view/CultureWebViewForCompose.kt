package com.sisyphe.culture.activity.view

import android.app.Activity
import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.culture.component.CultureWebComponent
import com.sisyphe.culture.component.CultureWebViewModel

class CultureWebViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val cultureWebViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(CultureWebViewModel::class.java)

    fun insert(activity: Activity, url: String) {
        removeAllViews()

        addView(
            ComposeView(context).apply {
                setContent {
                    CultureWebComponent(modifier = Modifier.fillMaxWidth(), cultureWebViewModel = cultureWebViewModel, activity = activity)
                }
            },
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        )

        cultureWebViewModel.updateUrl(url)
    }
}