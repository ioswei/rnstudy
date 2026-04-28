package com.sisyphe.culture.activity.view

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.culture.component.CultureDetailAddressComponent
import com.sisyphe.culture.component.CultureDetailAddressViewModel
import com.sisyphe.gaea.pojo.response.CultureDetailResponse.CultureInfoBean.BaseInfo

class CultureDetailAddressViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val cultureDetailAddressViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(CultureDetailAddressViewModel::class.java)

    private var onNaviClick: () -> Unit = {}

    fun setOnNaviClickListener(onNaviClick: () -> Unit) {
        this.onNaviClick = onNaviClick
    }

    init {
        addView(ComposeView(context).apply {
            setContent {
                CultureDetailAddressComponent(modifier = Modifier.fillMaxWidth(), cultureDetailAddressViewModel = cultureDetailAddressViewModel) {
                    onNaviClick()
                }
            }
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        })
    }

    fun insert(distance: String) {
        cultureDetailAddressViewModel.updateDistance(distance)
    }

    fun insert(baseInfo: BaseInfo) {
        cultureDetailAddressViewModel.updateStationName(baseInfo.stationName)
        cultureDetailAddressViewModel.updateAddress(baseInfo.addressDetail)
    }
}