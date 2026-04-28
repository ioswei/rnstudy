package com.sisyphe.order.view

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderRequest
import com.sisyphe.gaea.pojo.user.response.UserIntegralShoppingBagListResponse.ShoppingBagListInfo
import com.sisyphe.order.IntegralOrderConfirmProductComponent
import com.sisyphe.order.IntegralOrderConfirmProductViewModel

class IntegralOrderConfirmProductViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val viewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(IntegralOrderConfirmProductViewModel::class.java)

    init {
        addView(ComposeView(context).apply {
            setContent {
                IntegralOrderConfirmProductComponent(
                    modifier = Modifier.fillMaxWidth(),
                    viewModel = viewModel,
                )
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    fun insert(productList: List<ShoppingBagListInfo>) {
        viewModel.updateProductList(productList)
    }
}
