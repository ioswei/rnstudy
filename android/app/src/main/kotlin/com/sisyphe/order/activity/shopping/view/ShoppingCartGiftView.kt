package com.sisyphe.order.activity.shopping.view

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity.GiftProductInfo
import com.sisyphe.order.ShoppingCartGiftComponent

class ShoppingCartGiftView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val giftViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(GiftViewModel::class.java)

    private var onGiftDialogClick: (GiftProductInfo) -> Unit = { }

    fun setOnGiftDialogClickListener(onGiftDialogClick: (GiftProductInfo) -> Unit) {
        this.onGiftDialogClick = onGiftDialogClick
    }

    init {
        addView(
            ComposeView(context).apply {
                setContent {
                    ShoppingCartGiftComponent(
                        giftViewModel = giftViewModel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                    ) {
                        onGiftDialogClick(it)
                    }
                }
            },
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        )
    }

    fun insertGiftBean(giftBean: ProductBean.GiftBean) {
        giftViewModel.insertGiftBean(giftBean)
    }

}

class GiftViewModel : ViewModel() {

    val giftBean = mutableStateOf<ProductBean.GiftBean?>(null)

    fun insertGiftBean(giftBean: ProductBean.GiftBean) {
        this.giftBean.value = giftBean
    }
}