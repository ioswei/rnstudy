package com.sisyphe.gauge.selector

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_title_04_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.R
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorNewViewModel


/**
 * 计步器
 */
@Preview
@Composable
fun GaugeSelectorCount(gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()) {

    /**
     * 最大限购数量
     */
    val maxLimit = remember {
        gaugeSelectorViewModel.maxLimit
    }

    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
        ,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegoText("数量")

        val nowChooseIndex = remember {
            gaugeSelectorViewModel.quantity
        }

        val isCanMinus = remember {
            gaugeSelectorViewModel.isCanMinus
        }

        val isCanAdd = remember {
            gaugeSelectorViewModel.isCanAdd
        }

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                Image(
                    painter = painterResource(
                        if (isCanMinus.value && maxLimit.intValue != 0 && nowChooseIndex.value > 1) {
                            R.drawable.stepper_minus_norm
                        } else {
                            R.drawable.stepper_minus_gary
                        }
                    ),

                    //走向数量减减
                    "",
                    modifier = Modifier.clickableNoInteraction {
                        if (nowChooseIndex.intValue > 1) {

                            //未选中任何规格和组合时，点击购买需要中断
                            if (gaugeSelectorViewModel.comboChoosePosition.intValue == -1 && gaugeSelectorViewModel.salePropertyName.value == "请选择规格") {
                                Toast.makeText(context, "请选择规格", Toast.LENGTH_SHORT).show()
                                return@clickableNoInteraction
                            }

                            nowChooseIndex.intValue -= 1

                            if (!isCanAdd.value) {
                                isCanAdd.value = true
                            }

                            if (nowChooseIndex.intValue == 1) {
                                isCanMinus.value = false
                            }

                        } else {
                            isCanMinus.value = false
                        }
                    })



                LegoText(
                    text = if (maxLimit.intValue != 0) {
                        "${nowChooseIndex.intValue}"
                    } else {
                        "0"
                    },
                    attribute = lego_design_title_04_500,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier.widthIn(min = 40.dp),
                    textAlign = TextAlign.Center
                )

                Image(
                    painter = painterResource(
                        if (isCanAdd.value && maxLimit.intValue != 0) {
                            R.drawable.stepper_add_norm
                        } else {
                            R.drawable.stepper_add_gary
                        }
                    ),

                    "",
                    modifier = Modifier.clickableNoInteraction {
                        if (nowChooseIndex.intValue <= maxLimit.intValue - 1) {

                            //未选中任何规格和组合时，点击购买需要中断
                            if (gaugeSelectorViewModel.comboChoosePosition.intValue == -1 && gaugeSelectorViewModel.salePropertyName.value == "请选择规格") {
                                Toast.makeText(context, "请选择规格", Toast.LENGTH_SHORT).show()
                                return@clickableNoInteraction
                            }


                            nowChooseIndex.intValue += 1

                            if (!isCanMinus.value) {
                                isCanMinus.value = true
                            }

                            if (nowChooseIndex.intValue == maxLimit.intValue) {
                                if (isCanAdd.value) {
                                    isCanAdd.value = false
                                }
                            }

                        } else {
                            isCanAdd.value = false
                        }
                    })
            }
        }
    }


}