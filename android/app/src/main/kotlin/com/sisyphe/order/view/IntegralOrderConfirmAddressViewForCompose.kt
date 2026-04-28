package com.sisyphe.order.view

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.order.IntegralOrderConfirmAddressComponent
import com.sisyphe.order.IntegralOrderConfirmAddressViewModel

class IntegralOrderConfirmAddressViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val viewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(IntegralOrderConfirmAddressViewModel::class.java)

    private var onAddressClick: (UserAddressListResponseX.DataBean?) -> Unit = {}

    fun setOnAddressClick(onAddressClick: (UserAddressListResponseX.DataBean?) -> Unit) {
        this.onAddressClick = onAddressClick
    }

    init {
        addView(ComposeView(context).apply {
            setContent {
                IntegralOrderConfirmAddressComponent(
                    modifier = Modifier.fillMaxWidth(),
                    viewModel = viewModel,
                ) {
                    onAddressClick(it)
                }
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    fun insert(addressBean: UserAddressListResponseX.DataBean) {
        viewModel.updateAddressBean(addressBean)
    }

    fun getAddressBean(): UserAddressListResponseX.DataBean? {
        return viewModel.addressBean.value
    }
}