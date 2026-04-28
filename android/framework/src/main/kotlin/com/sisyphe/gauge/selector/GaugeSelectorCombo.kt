package com.sisyphe.gauge.selector

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_04_400
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.gaea.pojo.response.GaugeSelectorNewResponse.GaugeSelectorNewEntity.ComboInfoListEntity
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorNewViewModel

/**
 * 组合商品
 */
@OptIn(ExperimentalLayoutApi::class)
@Preview
@Composable
fun GaugeSelectorCombo(gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()) {

    val nowShowComboCodeList = remember {
        gaugeSelectorViewModel.nowShowComboCodeList
    }

    /**
     * 当前组合商品选中位置
     */
    val comboChoosePosition = remember {
        gaugeSelectorViewModel.comboChoosePosition
    }


    /**
     * 数据过滤
     */
    if (nowShowComboCodeList.size > 0) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = lego_design_spacing_l)
                .background(Color(0xffFAFAFA), shape = RoundedCornerShape(4.dp))
                .padding(lego_design_spacing_m)
        ) {

            LegoText("优惠组合")

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                nowShowComboCodeList.forEachIndexed { index, data ->
                    GaugeSelectorTypeComboItem(index, data)
                }
            }
        }
    }

    //有选中的情况
    LaunchedEffect(comboChoosePosition.intValue) {
        val chooseIndex = comboChoosePosition.intValue
        if (chooseIndex != -1) {
            gaugeSelectorViewModel.cleanSkuData()
            gaugeSelectorViewModel.isCombo.value = true
            gaugeSelectorViewModel.goodsType.value = "COMBO"
            val data = gaugeSelectorViewModel.comboInfoList[gaugeSelectorViewModel.comboChooseListPosition.intValue]
            gaugeSelectorViewModel.nowChooseSku.value = data.comboCode
            gaugeSelectorViewModel.updateHeadData(gaugeSelectorViewModel.comboChooseListPosition.intValue)
        } else {
            gaugeSelectorViewModel.goodsType.value = "SKU"
            gaugeSelectorViewModel.isCombo.value = false
        }
    }
}


@Composable
fun GaugeSelectorTypeComboItem(
    nowChoosePosition: Int,
    comboInfoListEntity: ComboInfoListEntity,
    gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()
) {

    val comboChoosePosition = remember { gaugeSelectorViewModel.comboChoosePosition }

    Box(
        modifier = Modifier
            .height(38.dp)
            .clickableNoInteraction {
                if (comboChoosePosition.intValue != nowChoosePosition) {
                    gaugeSelectorViewModel.comboChooseListPosition.intValue =
                        gaugeSelectorViewModel.comboInfoList.indexOfFirst {
                            it.comboCode == comboInfoListEntity.comboCode
                        }

                    comboChoosePosition.intValue = nowChoosePosition
                } else {
                    gaugeSelectorViewModel.comboChooseListPosition.intValue = -1
                    comboChoosePosition.intValue = -1
                }
            }, contentAlignment = Alignment.TopEnd
    ) {

        Box(modifier = Modifier.fillMaxHeight(), contentAlignment = Alignment.BottomStart) {

            Box(
                modifier = Modifier
                    .height(28.dp)
                    .background(
                        if (nowChoosePosition == comboChoosePosition.intValue) {
                            Color(0xffF2F9F3)
                        } else {
                            if (comboInfoListEntity.salePropertyStatus != "NORMAL") {
                                Color(0xFFE8E8E8)
                            } else {
                                Color(0xffF1F1F1)
                            }

                        }, shape = RoundedCornerShape(4.dp)
                    )
                    .then(
                        if (nowChoosePosition == comboChoosePosition.intValue) {
                            Modifier.border(
                                1.dp,
                                Color(0xff046626),
                                RoundedCornerShape(4.dp)
                            ) // 动态添加边框
                        } else {
                            Modifier // 如果没有边框，保持原样
                        }
                    )
                    .padding(
                        start = lego_design_spacing_s,
                        end = lego_design_spacing_s,
                        top = lego_design_spacing_xxs,
                        bottom = lego_design_spacing_xxs
                    ),

                contentAlignment = Alignment.CenterStart
            ) {
                LegoText(
                    comboInfoListEntity.comboName,
                    color = if (nowChoosePosition == comboChoosePosition.intValue) {
                        Color(0xff046626)
                    } else {
                        Color(0xE6000000)
                    }
                )
            }
        }

        //标签仅显示即将开售和缺货
        if (comboInfoListEntity.salePropertyStatus != "NORMAL") {

            if (comboInfoListEntity.salePropertyStatus == "SOLD_OUT" || comboInfoListEntity.salePropertyStatus == "TIMED_SALE") {
                Box(
                    modifier = Modifier
                        .background(
                            Color(
                                if (comboInfoListEntity.salePropertyStatus == "SOLD_OUT") {
                                    0xffe6e6e6
                                } else {
                                    0xffFCF2F2
                                }
                            ),
                            shape = RoundedCornerShape(topEnd = 4.dp, bottomStart = 4.dp)
                        )
                        .padding(start = lego_design_spacing_xxxs, end = lego_design_spacing_xxxs)
                ) {
                    //缺货，即将开售,
                    LegoText(
                        when (comboInfoListEntity.salePropertyStatus) {
                            "TIMED_SALE" -> {
                                "即将开售"
                            }

                            else -> {
                                "缺货"
                            }

                        }, attribute = lego_design_body_04_400, color = Color(
                            when (comboInfoListEntity.salePropertyStatus) {
                                "SOLD_OUT" -> {
                                    0x66000000
                                }

                                "PRESALE" -> {
                                    0xffc50000
                                }

                                else -> {
                                    0x66000000
                                }
                            }
                        )
                    )
                }
            }
        }
    }
}
