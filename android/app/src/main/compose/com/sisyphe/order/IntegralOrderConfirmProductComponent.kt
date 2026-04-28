package com.sisyphe.order

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_04_500
import com.sisyphe.framework.actualWidth
import com.sisyphe.gaea.pojo.user.response.UserIntegralShoppingBagListResponse.ShoppingBagListInfo
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

@Composable
internal fun IntegralOrderConfirmProductComponent(
    modifier: Modifier = Modifier,
    viewModel: IntegralOrderConfirmProductViewModel = viewModel(),
) {
    val productList = remember { viewModel.productList }

    Column(
        modifier = modifier
            .background(color = Color.White)
            .padding(bottom = lego_design_spacing_m)
    ) {
        LegoText(
            text = "积分商品",
            attribute = lego_design_title_04_500,
            color = lego_design_color_text_icon_black_1,
            modifier = Modifier.padding(top = lego_design_spacing_m, start = lego_design_spacing_m)
        )

        Box(modifier = Modifier
            .fillMaxWidth()
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                ARouter
                    .getInstance()
                    .build(Router.ReactNativeScope.INTEGRAL_PRODUCT_LIST)
                    .withString(CommonConstant.BundleKey.MODULE_NAME, Router.getReactModuleScope(Router.ReactNativeScope.INTEGRAL_PRODUCT_LIST))
                    .withParcelableArrayList(CommonConstant.BundleKey.MODULE_PARAMS, productList.toMutableList() as ArrayList)
                    .navigation()
            }
        ) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = lego_design_spacing_xs),
                contentPadding = PaddingValues(horizontal = lego_design_spacing_m),
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s)
            ) {
                itemsIndexed(productList) { _, item ->
                    IntegralOrderConfirmProductItem(item)
                }

                item {
                    Spacer(modifier = Modifier.width(98.dp.actualWidth() / 2))
                }
            }

            if (0 < productList.size) {
                Row(
                    modifier = Modifier
                        .padding(top = lego_design_spacing_xs)
                        .width(98.dp.actualWidth())
                        .height(80.dp.actualWidth())
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = arrayListOf(
                                    Color.White.copy(alpha = .0f),
                                    Color.White.copy(alpha = .7f),
                                    Color.White.copy(alpha = .8f),
                                    Color.White,
                                    Color.White,
                                ),
                            ),
                            shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
                        )
                        .align(Alignment.CenterEnd)
                        .padding(end = lego_design_spacing_m),
                    horizontalArrangement = Arrangement.End
                ) {
                    var count = 0
                    productList.forEach {
                        count += it.number
                    }
                    LegoText(
                        text = "共${count}件",
                        attribute = lego_design_title_04_500,
                        color = lego_design_color_text_icon_black_4,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .padding(end = lego_design_spacing_xxxs)
                    )
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.lib_order_ic_right_arrow),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_4,
                        modifier = Modifier
                            .size(14.dp)
                            .align(Alignment.CenterVertically)
                    )
                }
            }
        }
    }
}

@Composable
internal fun IntegralOrderConfirmProductItem(productItem: ShoppingBagListInfo) {
    Box(
        modifier = Modifier
            .width(80.dp.actualWidth())
            .aspectRatio(1f)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(4.dp), clip = true, ambientColor = Color(0x267A7A7A))
            .clip(RoundedCornerShape(4.dp))
    ) {
        if (productItem.productImgList.isNotEmpty()) {
            LegoImage(
                model = productItem.productImgList[0],
                modifier = Modifier
                    .fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

internal class IntegralOrderConfirmProductViewModel : ViewModel() {

    val productList = mutableStateListOf<ShoppingBagListInfo>()

    fun updateProductList(productList: List<ShoppingBagListInfo>) {
        this.productList.clear()
        this.productList.addAll(productList)
    }
}

@Preview
@Composable
private fun IntegralOrderConfirmProductPreview() {
    Column {
        IntegralOrderConfirmProductComponent()
    }
}