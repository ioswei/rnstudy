package com.sisyphe.gauge.selector

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_04_400
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.gaea.pojo.response.LocalSalePropertyEntity
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorNewViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 规格
 */
@OptIn(ExperimentalLayoutApi::class)
@Preview
@Composable
fun GaugeSelectorType(gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()) {

    /**
     * 销售属性，也就是sku
     */
    val salePropertyList = remember {
        gaugeSelectorViewModel.salePropertyList
    }


    /**
     * 选中的销售属性文案，用来排查数据
     */
    val nowChooseSalePropertyName = remember {
        gaugeSelectorViewModel.salePropertyName
    }

    val isSingleSku = remember {
        gaugeSelectorViewModel.isSingleSku
    }

    if (salePropertyList.size > 0 && !isSingleSku.value) {


        Column {

            Spacer(modifier = Modifier.height(lego_design_spacing_l))

            nowChooseSalePropertyName.value = ""

            salePropertyList.forEachIndexed { superIndex, data ->

                if (data.propertyValues.size > 0) {

                    Column(
                        modifier = Modifier
                            .padding(bottom = lego_design_spacing_l)
                    ) {

                        //销售属性title
                        LegoText(data.propertyName)

                        Spacer(modifier = Modifier.height(2.dp))

                        //sku展示
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                        ) {
                            data.propertyValues.forEachIndexed { index, data ->
                                GaugeSelectorTypeItem(superIndex, index, data, salePropertyList)
                            }
                        }
                    }
                }
            }

            //同级默认数据
            LaunchedEffect(Unit) {
                gaugeSelectorViewModel.getPropertyValues()
                gaugeSelectorViewModel.cleanComboData()
            }
        }
    }
}

/**
 * @param  nowChoosePosition sku层级，一般只有一层，但是有多个数据的话可能会有2层（文创yyi）
 * @param  nowLevelPosition 在当前层级中的位置
 * @param  salePropertyEntity 在当前层级中的具体数据
 * @param  salePropertyList sku层级数据，整个sku层级数据
 */
@Composable
fun GaugeSelectorTypeItem(
    nowChoosePosition: Int,
    nowLevelPosition: Int,
    salePropertyEntity: LocalSalePropertyEntity.LocalPropertyValuesEntity,
    salePropertyList: SnapshotStateList<LocalSalePropertyEntity>,
    gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()
) {

    //具体的skuInfoList 数据，包含了商品属性等全部数据，用来比对当前选择的数据
    val skuInfoList = remember {
        gaugeSelectorViewModel.skuInfoList
    }

    //当前已选中的销售属性
    var splicingName = ""

    //有多层规格的情况
    if (salePropertyList.size > 1) {
        salePropertyList.forEachIndexed { index, localSalePropertyEntity ->
            if (nowChoosePosition != index) {
                localSalePropertyEntity.propertyValues.forEach {
                    //实时记录当前选中的拼接字段
                    if (it.defaultChecked.value) {
                        splicingName += if (splicingName.isNotBlank()) {
                            "-" + it.showText
                        } else {
                            it.showText
                        }
                    }
                }
            } else {
                splicingName += if (splicingName.isNotBlank()) {
                    "-" + salePropertyEntity.showText
                } else {
                    salePropertyEntity.showText
                }
            }
        }
    } else {
        splicingName = salePropertyEntity.showText
    }

    Log.d("splicing", "splicingName=$splicingName")

    //当前选中的销售属性是否在商品属性中包含，如果没包含，说明当前最后一层选中的销售属性没意义
    val skuInfoData = skuInfoList.findLast {
        it.saleProperty == splicingName
    }
    Log.d("splicing", "skuInfoData=$skuInfoData")

    val isCanUsable = if (salePropertyList.size > 1) {
        if (skuInfoData == null) {
            if (salePropertyEntity.defaultChecked.value) {
                true
            } else {
                gaugeSelectorViewModel.nowGaugeChooseItemName(salePropertyList).isBlank()
            }
        } else {
            true
        }
//        skuInfoData != null
    } else {
        true
    }

    val isChecked = remember {
        salePropertyEntity.defaultChecked
    }

    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .padding(top = 2.dp)
            .height(38.dp)
            .clickableNoInteraction {

                val nowChooseName = gaugeSelectorViewModel.nowGaugeChooseItemName(salePropertyList)
                Log.d(
                    "splicing",
                    "nowChooseName=" + nowChooseName + " salePropertyEntity.showText=" + salePropertyEntity.showText
                )
                val isClickSelf = nowChooseName == salePropertyEntity.showText

                if (!isCanUsable && !isClickSelf) {
                    return@clickableNoInteraction
                }

                gaugeSelectorViewModel.cleanComboData()
                gaugeSelectorViewModel.resetCountState()

                coroutineScope.launch {
                    delay(300)
                    gaugeSelectorViewModel.getPropertyValues()
                }

                //如果当前按钮已经选中了，则取消选中
                if (isChecked.value) {
                    isChecked.value = false
                    return@clickableNoInteraction
                }

                gaugeSelectorViewModel.quantity.intValue = 1


                //如果当前按钮没有选中，则选中，取消其他同级选中的
                val salePropertyBean = salePropertyList[nowChoosePosition]
                salePropertyBean.propertyValues.forEachIndexed { index, data ->
                    data.defaultChecked.value = index == nowLevelPosition
                }
            }, contentAlignment = Alignment.TopEnd
    ) {

        Box(modifier = Modifier.fillMaxHeight(), contentAlignment = Alignment.BottomStart) {

            Box(
                modifier = Modifier
                    .height(28.dp)
                    .background(
                        if (isCanUsable) {
                            Color(0xffF7F7F7)
                        } else {
                            Color(0xFFE8E8E8)
                        }, shape = RoundedCornerShape(4.dp)
                    )
                    .then(
                        if (isChecked.value) {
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
                    salePropertyEntity.showText, color =
                    if (!isCanUsable) {
                        Color(0x33000000)
                    } else {
                        if (skuInfoData?.salePropertyStatus == "SOLD_OUT") {
                            Color(0x33000000)
                        } else {
                            if (isChecked.value) {
                                Color(0xff046626)
                            } else {
                                Color(0xE6000000)
                            }


                        }
                    }
                )
            }
        }


        //标签仅显示即将开售和缺货
        if (skuInfoData?.salePropertyStatus != "NORMAL") {

            if (skuInfoData?.salePropertyStatus == "SOLD_OUT" || skuInfoData?.salePropertyStatus == "TIMED_SALE") {
                Box(
                    modifier = Modifier
                        .background(
                            Color(
                                if (skuInfoData.salePropertyStatus == "SOLD_OUT") {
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
                        when (skuInfoData.salePropertyStatus) {
                            "TIMED_SALE" -> {
                                "即将开售"
                            }

                            else -> {
                                "缺货"
                            }

                        }, attribute = lego_design_body_04_400, color = Color(
                            when (skuInfoData.salePropertyStatus) {
                                "SOLD_OUT" -> {
                                    0x66000000
                                }

                                "PRESALE" -> {
                                    0xffc50000
                                }

                                //即将开售
                                "TIMED_SALE" -> {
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