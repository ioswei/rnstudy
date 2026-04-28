package com.sisyphe.mobile.activity.ai.function

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_background_brand_tertiary_6
import com.lego.design.lego_design_color_background_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_03_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router


/**
 * 我的订单
 */
@Composable
fun AiMessageItemOrder(
    modifier: Modifier = Modifier,
    aiMessageDataItem: AiMessageData,
    aiMessageViewModel: AiMessageViewModel = viewModel()
) {
    aiMessageViewModel.userBasicInfoTag.observeAsState()

    val userBasicInfo by remember { aiMessageDataItem.userBasicEntity }

    val orderElementList = remember {
        mutableStateListOf(
            OrderElementEntity(elementName = "待付款", elementIcon = R.drawable.ic_ai_wallet),
            OrderElementEntity(elementName = "待发货", elementIcon = R.drawable.ic_ai_shipping),
            OrderElementEntity(elementName = "待收货", elementIcon = R.drawable.ic_ai_goods_train),
            OrderElementEntity(elementName = "售后", elementIcon = R.drawable.ic_ai_after_sales),
            OrderElementEntity(elementName = "全部订单", elementIcon = R.drawable.ic_ai_order),
        )
    }

    var size by remember { mutableStateOf(IntSize(0, 0)) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickableNoInteraction {
                ARouter.getInstance()
                    .build(Router.ActivityScope.orderListActivity)
                    .withInt(CommonConstant.BundleKey.POSITION, 0)
                    .navigation()
            }
            .background(
                brush = Brush.linearGradient(
                    colors = arrayListOf(
                        Color.White,
                        Color(0xFFEDFDF2),
                    ),
                    start = Offset(0f, size.height.toFloat()),
                    end = Offset(size.width.toFloat(), 0f)
                ),
            )
            .border(
                width = 1.dp,
                color = lego_design_color_background_gray_2,
            )
            .onGloballyPositioned {
                size = it.size
            }
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_ai_order_water_marker),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopEnd),
            tint = Color(0x99D4F7E0)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(lego_design_spacing_s)
        ) {
            LegoText(
                text = "我的订单",
                attribute = lego_design_title_03_500,
                color = lego_design_color_text_icon_black_1
            )

            Row(
                horizontalArrangement = Arrangement.SpaceAround,
                modifier = Modifier
                    .padding(top = lego_design_spacing_s)
                    .fillMaxWidth()
            ) {
                orderElementList.forEachIndexed { _, orderElementEntity ->
                    OrderElementComponent(
                        orderElementEntity = orderElementEntity,
                        orderCount = when (orderElementEntity.elementName) {
                            "待付款" -> {
                                userBasicInfo?.orderWaitPay ?: 0
                            }

                            "待发货" -> {
                                userBasicInfo?.orderWaitDeliver ?: 0
                            }

                            "待收货" -> {
                                userBasicInfo?.orderWaitReceiving ?: 0
                            }

                            "售后" -> {
                                userBasicInfo?.afterSaleCount ?: 0
                            }

                            else -> {
                                0
                            }
                        }
                    ) { elementName ->
                        when (elementName) {
                            "待付款" -> {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.orderListActivity)
                                    .withInt(CommonConstant.BundleKey.POSITION, 1)
                                    .navigation()
                            }

                            "待发货" -> {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.orderListActivity)
                                    .withInt(CommonConstant.BundleKey.POSITION, 2)
                                    .navigation()
                            }

                            "待收货" -> {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.orderListActivity)
                                    .withInt(CommonConstant.BundleKey.POSITION, 3)
                                    .navigation()
                            }

                            "售后" -> {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.afterSaleOrderList)
                                    .navigation()
                            }

                            "全部订单" -> {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.orderListActivity)
                                    .withInt(CommonConstant.BundleKey.POSITION, 0)
                                    .navigation()
                            }
                        }
                    }
                }
            }
        }
    }

    if (null == aiMessageDataItem.userBasicEntity.value) {
        aiMessageViewModel.getUserBasicInfoForCompose(aiMessageDataItem.itemIndex.toString())
    }

}

private data class OrderElementEntity(
    val elementName: String,
    val elementIcon: Int,
)

@Composable
private fun OrderElementComponent(
    modifier: Modifier = Modifier,
    orderElementEntity: OrderElementEntity,
    orderCount: Int = 0,
    onClick: (String) -> Unit
) {
    Box(
        modifier = modifier
            .clickableNoInteraction { onClick(orderElementEntity.elementName) }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
            modifier = modifier
        ) {
            Image(
                imageVector = ImageVector.vectorResource(orderElementEntity.elementIcon),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )

            LegoText(
                text = orderElementEntity.elementName,
                attribute = lego_design_label_03_400,
                color = lego_design_color_text_icon_black_3
            )
        }

        if (0 < orderCount) {
            Badge(
                containerColor = lego_design_color_background_brand_tertiary_6,
                contentColor = lego_design_color_text_icon_white_1,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(
                        x = if (orderCount in 1..9) 2.dp else if (orderCount in 10..99) 4.dp else 12.dp,
                        y = (-8).dp
                    )
                    .border(width = 1.dp, color = Color.White, shape = CircleShape)
            ) {
                LegoText(
                    text = if (orderCount in 1..99) "$orderCount" else "99+"
                )
            }
        }
    }
}