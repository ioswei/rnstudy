package com.sisyphe.gauge.selector

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.sisyphe.gaea.pojo.request.GaugeSelectorDynRequest
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorNewViewModel

/**
 * 规格选择器ui
 */
@Composable
fun GaugeSelectorContent(
    gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()
) {
    gaugeSelectorViewModel.gaugeSelectorDynamicTag.observeAsState()
    GaugeSelectorBaseContent {

        Box(contentAlignment = Alignment.BottomCenter) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 40.dp)
            ) {
                //顶部头
                GaugeSelectorHead()

                //赠品
                GaugeSelectorPerGiveaway()

                LazyColumn {

                    //规格sku
                    item { GaugeSelectorType() }

                    //组合商品
                    item { GaugeSelectorCombo() }

                    //数量
                    item { GaugeSelectorCount() }

                    //限购提示
                    item { GaugeSelectorLimit() }

                    //优惠活动
                    item { GaugeSelectorActivity() }
                }
            }

            //立即购买等底部按钮
            GaugeSelectorBottomContent()

            //全局加载框
            GaugeGlobalDialog()

            //动态请求
            val nowChooseIndex = remember {
                gaugeSelectorViewModel.quantity
            }

            val nowChooseSku = remember {
                gaugeSelectorViewModel.nowChooseSku
            }

            val goodsType = remember {
                gaugeSelectorViewModel.goodsType
            }

            val activityCode = remember {
                gaugeSelectorViewModel.activityCode
            }


            /**
             * 除了切换活动不请求外，其他均要请求
             */
            LaunchedEffect(
                nowChooseIndex.intValue,
                nowChooseSku.value,
            ) {
                if (nowChooseSku.value.isNotBlank()) {
                    gaugeSelectorViewModel.isShowLoadDialog.value = true
                    gaugeSelectorViewModel.getGaugeSelectDynDataForCompose(
                        GaugeSelectorDynRequest(
                            usageChannel = gaugeSelectorViewModel.usageChannel,
                            activityCode = activityCode.value,
                            quantity = nowChooseIndex.intValue,
                            spuCode = gaugeSelectorViewModel.nowChooseSpu,
                            skuCode = nowChooseSku.value,
                            goodsType = goodsType.value
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun GaugeSelectorBaseContent(content: @Composable () -> Unit) {
    val configuration = LocalConfiguration.current
    val screenHeightPx = (configuration.screenHeightDp.dp) * 0.853f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(screenHeightPx)
            .background(color = Color.White, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .padding(
                start = lego_design_spacing_m,
                end = lego_design_spacing_m,
                bottom = lego_design_spacing_s
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp),
            contentAlignment = Alignment.Center

        ) {
            Spacer(
                modifier = Modifier
                    .width(36.dp)
                    .height(5.dp)
                    .background(Color(0xffCCCCCC))
            )
        }
        content.invoke()
    }

}




