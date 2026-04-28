package com.sisyphe.culture.activity.view

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.culture.component.CultureTitleComponent

class CultureTitleViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val cultureTitleViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(CultureTitleViewModel::class.java)

    init {
        addView(ComposeView(context).apply {
            setContent {
                CultureTitleComponent(
                    modifier = Modifier
                        .fillMaxSize(),
                    cultureTitleViewModel = cultureTitleViewModel
                )
            }
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        })
    }

    fun insert(city: String, title: String) {
        cultureTitleViewModel.updateCity(city)
        cultureTitleViewModel.updateTitle(title)
    }

}

internal class CultureTitleViewModel : ViewModel() {

    val city = mutableStateOf("")

    val title = mutableStateOf("")

    fun updateCity(city: String) {
        this.city.value = city
    }

    fun updateTitle(title: String) {
        this.title.value = title
    }
}