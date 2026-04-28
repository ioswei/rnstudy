package com.sisyphe.gauge.selector

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_price_04_600
import com.lego.design.lego_design_price_05_400
import com.lego.design.lego_design_price_05_600
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_title_serif_04_600
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorNewViewModel


/**
 * 规格选择器顶部
 */
@Preview
@Composable
fun GaugeSelectorHead(gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()) {

    val isSingleSku = remember {
        gaugeSelectorViewModel.isSingleSku
    }


    val localHeadData = remember {
        gaugeSelectorViewModel.localHeadData
    }

    val isCombo = remember {
        gaugeSelectorViewModel.isCombo
    }

    val discountAmount = remember {
        gaugeSelectorViewModel.localHeadData.value.discountAmount
    }


    //当前选择的销售属性
    val salePropertyName = remember {
        gaugeSelectorViewModel.salePropertyName
    }


    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = lego_design_spacing_s)
            .height(
                if (localHeadData.value.spuType == 1 || localHeadData.value.spuType == 4) {
                    90.dp
                } else {
                    80.dp
                }
            )
    ) {

        LegoImage(
            model = localHeadData.value.image,
            modifier = Modifier
                .width(
                    if (localHeadData.value.spuType == 1 || localHeadData.value.spuType == 4) {
                        60.dp
                    } else {
                        80.dp
                    }
                )
                .height(
                    if (localHeadData.value.spuType == 1 || localHeadData.value.spuType == 4) {
                        90.dp
                    } else {
                        80.dp
                    }
                )
                .border(1.dp, color = Color(0xffF0F0F0)),
            error = painterResource(
                id = if (localHeadData.value.spuType == 1 || localHeadData.value.spuType == 4) {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                } else {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                }
            ),
            placeholder = painterResource(
                id = if (localHeadData.value.spuType == 1 || localHeadData.value.spuType == 4) {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                } else {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                }
            )
        )

        Column(modifier = Modifier.padding(start = lego_design_spacing_s)) {

            LegoText(
                localHeadData.value.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                attribute = lego_design_title_serif_04_600
            )


            val pressName = if (localHeadData.value.pressName.isNotBlank()) {
                " | " + localHeadData.value.pressName
            } else {
                ""
            }

            Spacer(modifier = Modifier.height(4.dp))


            if (!isCombo.value) {
                if(localHeadData.value.author.isNotBlank()||pressName.isNotBlank()){
                    LegoText(
                        localHeadData.value.author + pressName,
                        attribute = lego_design_label_05_400,
                        color = lego_design_color_text_icon_black_4
                    )
                }
            }


            Column(
                modifier = Modifier
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom
            ) {

                if (isCombo.value) {
                    Text("共" + localHeadData.value.comboAmount + "件", fontSize = 10.sp)
                }

                Row(
                    modifier = Modifier.wrapContentHeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .wrapContentHeight()
                            .weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {

                        if (localHeadData.value.salePrice.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                val amount = localHeadData.value.salePrice
                                val lastDotIndex = amount.lastIndexOf('.')
                                val wholePart: String
                                val decimalPart: String
                                if (lastDotIndex != -1) {
                                    wholePart = amount.substring(0, lastDotIndex)
                                    decimalPart = amount.substring(lastDotIndex + 1)
                                } else {
                                    wholePart = amount
                                    decimalPart = "00"
                                }
                                LegoText(
                                    "￥",
                                    attribute = lego_design_price_05_400,
                                    color = Color(0XFFC50000)
                                )

                                LegoText(
                                    wholePart,
                                    attribute = lego_design_price_04_600,
                                    color = Color(0XFFC50000)
                                )

                                LegoText(
                                    ".",
                                    attribute = lego_design_price_04_600,
                                    color = Color(0XFFC50000)
                                )

                                LegoText(
                                    decimalPart,
                                    attribute = lego_design_price_05_600,
                                    color = Color(0XFFC50000)
                                )


                                if (isCombo.value && discountAmount.value.isNotBlank()) {
                                    Row(
                                        modifier = Modifier
                                            .padding(start = 10.dp, bottom = 5.dp)
                                            .background(
                                                color = Color(0xffFCF6EC),
                                                shape = RoundedCornerShape(15)
                                            )
                                    ) {
                                        Text("已减", fontSize = 10.sp, color = Color(0xffC1A87C))
                                        Text(
                                            discountAmount.value,
                                            fontSize = 10.sp,
                                            color = Color(0xffC1A87C)
                                        )
                                    }
                                }


                            }
                        }

                    }
                }

                if (!isSingleSku.value) {
                    LegoText(
                        if (isCombo.value) {
                            "已选：" + localHeadData.value.title
                        } else {
                            "已选：" + salePropertyName.value
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        attribute = lego_design_label_05_400,
                        color = lego_design_color_text_icon_black_1
                    )
                }

            }
        }
    }
}


