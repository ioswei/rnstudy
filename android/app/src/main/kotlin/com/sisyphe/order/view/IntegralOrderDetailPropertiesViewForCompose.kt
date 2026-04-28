package com.sisyphe.order.view

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.order.IntegralOrderDetailPropertiesComponent
import com.sisyphe.order.IntegralOrderDetailPropertiesViewModel

class IntegralOrderDetailPropertiesViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val viewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(IntegralOrderDetailPropertiesViewModel::class.java)

    private var invoiceClick: (Int) -> Unit = {}

    fun setOnInvoiceClick(invoiceClick: (Int) -> Unit) {
        this.invoiceClick = invoiceClick
    }

    init {
        addView(ComposeView(context).apply {
            setContent {
                IntegralOrderDetailPropertiesComponent(
                    modifier = Modifier.fillMaxWidth(),
                    viewModel = viewModel,
                ) {
                    invoiceClick(it)
                }
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    fun insert(dataBean: OrderDetailV2lResponseX.DataBean) {
        viewModel.updateDataBean(dataBean)
    }
}
