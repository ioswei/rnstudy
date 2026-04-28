package com.sisyphe.gauge.selector

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_label_03_500
import com.lego.design.lego_design_price_04_600
import com.lego.design.lego_design_price_05_400
import com.lego.design.lego_design_price_05_600
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorNewViewModel

/**
 * 底部按钮
 * 逻辑分别有
 * 立即购买
 * 即将开售
 * 到货提醒
 * 预售购买
 * 加入购物车
 */

@Composable
fun GaugeSelectorBottomContent(
    gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()
) {

    gaugeSelectorViewModel.arrivalReminderTag.observeAsState()
    Column {
        GaugeSelectorBottomContentAlert()

        Column(
            modifier = Modifier
                .background(Color.White)
                .padding(top = 5.dp)
        ) {
            val buttonList = remember {
                gaugeSelectorViewModel.buttonList
            }

            val isClickArrivalReminder = remember {
                gaugeSelectorViewModel.isClickArrivalReminder
            }

            if (buttonList.size > 0) {

                //单按钮样式
                if (buttonList.size == 1) {

                    val nowPrice = remember {
                        gaugeSelectorViewModel.nowCalculatePrice
                    }

                    val type = buttonList[0]

                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .fillMaxWidth()
                            .background(
                                color = Color(gaugeSelectorViewModel.getSingleBtnColor(type)),
                                RoundedCornerShape(4.dp)
                            )
                            .clickableNoInteraction {
                                gaugeSelectorViewModel.clickBtn(type)
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegoText(
                            text = gaugeSelectorViewModel.getSingleBtnText(type),
                            color = Color(gaugeSelectorViewModel.getSingleBtnTextColor(type)),
                            attribute = lego_design_label_02_500
                        )


                        Row(verticalAlignment = Alignment.Bottom) {
                            if (nowPrice.value.isNotBlank()
                                && type != "ARRIVAL_REMINDER"
                                && type != "PRESALE_SOLD_OUT"
                                && type != "BUY_NOT_SUPPORTED"
                                && type != "SOLD_OUT"
                                && type != "PRESALE_NOT_STARTED"
                                && type != "SECKILL_IN_PROGRESS"
                                && type != "CART_CONFIRM_CHANGE_SPEC"
                                && type != "CART"
                                && type != "TIMED_SALE"
                            ) {

                                val parts = nowPrice.value.split(".")
                                val wholePart = parts[0] // 小数点前的部分
                                val decimalPart = if (parts.size > 1) parts[1] else "00" // 小数点后的部分（如果没有则补齐）

                                LegoText(
                                    "￥",
                                    attribute = lego_design_price_05_400,
                                    color = Color(gaugeSelectorViewModel.getBtnTextColor(type))
                                )

                                LegoText(
                                    wholePart,
                                    attribute = lego_design_price_04_600,
                                    color = Color(gaugeSelectorViewModel.getBtnTextColor(type))
                                )

                                LegoText(
                                    ".",
                                    attribute = lego_design_price_04_600,
                                    color = Color(gaugeSelectorViewModel.getBtnTextColor(type))
                                )

                                LegoText(
                                    decimalPart,
                                    attribute = lego_design_price_05_600,
                                    color = Color(gaugeSelectorViewModel.getBtnTextColor(type))
                                )
                            }
                        }


                    }
                } else {


                    val nowPrice = remember {
                        gaugeSelectorViewModel.nowCalculatePrice
                    }

                    val leftBtn = buttonList[0]
                    //双按钮样式
                    Row {
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .weight(1f)
                                .background(
                                    color = Color(gaugeSelectorViewModel.getBtnColor(leftBtn)),
                                    shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
                                )
                                .clickableNoInteraction {
                                    gaugeSelectorViewModel.clickBtn(leftBtn)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            LegoText(
                                text = gaugeSelectorViewModel.getBtnText(leftBtn),
                                color = Color(gaugeSelectorViewModel.getBtnTextColor(leftBtn)),
                                attribute = lego_design_label_03_500,
                            )
                        }

                        val rightBtn = buttonList[1]

                        Row(
                            modifier = Modifier
                                .height(40.dp)
                                .weight(1f)
                                .background(
                                    color = Color(gaugeSelectorViewModel.getBtnColor(rightBtn)),
                                    RoundedCornerShape(bottomEnd = 4.dp, topEnd = 4.dp)
                                )
                                .clickableNoInteraction {
                                    gaugeSelectorViewModel.clickBtn(rightBtn)
                                },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {


                            Row(verticalAlignment = Alignment.Bottom) {

                                LegoText(
                                    text = gaugeSelectorViewModel.getBtnText(rightBtn),
                                    attribute = lego_design_label_03_500,
                                    color = Color(gaugeSelectorViewModel.getBtnTextColor(rightBtn)),
                                )

                                if (nowPrice.value.isNotBlank() && rightBtn != "ARRIVAL_REMINDER"
                                    && rightBtn != "PRESALE_SOLD_OUT"
                                    && rightBtn != "BUY_NOT_SUPPORTED"
                                    && rightBtn != "SECKILL_IN_PROGRESS"
                                    && rightBtn != "SOLD_OUT"
                                    && rightBtn != "TIMED_SALE"
                                    && rightBtn != "PRESALE_NOT_STARTED"
                                    && rightBtn != "CART_CONFIRM_CHANGE_SPEC"
                                ) {

                                    val parts = nowPrice.value.split(".")
                                    val wholePart = parts[0] // 小数点前的部分
                                    val decimalPart =
                                        if (parts.size > 1) parts[1] else "00" // 小数点后的部分（如果没有则补齐）

                                    LegoText(
                                        "￥",
                                        attribute = lego_design_price_05_400,
                                        color = Color(
                                            gaugeSelectorViewModel.getBtnTextColor(rightBtn)
                                        )
                                    )

                                    LegoText(
                                        wholePart,
                                        attribute = lego_design_price_04_600,
                                        color = Color(gaugeSelectorViewModel.getBtnTextColor(rightBtn))
                                    )

                                    LegoText(
                                        ".",
                                        attribute = lego_design_price_04_600,
                                        color = Color(gaugeSelectorViewModel.getBtnTextColor(rightBtn))
                                    )


                                    LegoText(
                                        decimalPart,
                                        attribute = lego_design_price_05_600,
                                        color = Color(gaugeSelectorViewModel.getBtnTextColor(rightBtn))
                                    )
                                }
                            }


                        }
                    }
                }
            }

            /**
             * 补货提醒
             */
            LaunchedEffect(isClickArrivalReminder.value) {
                if (isClickArrivalReminder.value) {
                    isClickArrivalReminder.value = false
                    gaugeSelectorViewModel.toastReplenishStockForCompose(
                        gaugeSelectorViewModel.nowChooseSku.value,
                        gaugeSelectorViewModel.nowChooseSpu
                    )
                }
            }

        }


    }
}


/**
 * 按钮顶部的提示
 */
@Preview
@Composable
fun GaugeSelectorBottomContentAlert(gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()) {

    val saleChannelTips = remember {
        gaugeSelectorViewModel.saleChannelTips
    }

    if (saleChannelTips.value.isNotBlank()) {
        Column {

            Box(
                modifier = Modifier
                    .background(Color(0xffFEF4F4))
                    .fillMaxWidth()
                    .padding(top = 5.dp, bottom = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    saleChannelTips.value,
                    color = Color(0xffE91331),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(5.dp))
        }
    }
}