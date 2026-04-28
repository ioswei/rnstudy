package com.sisyphe.mobile.component

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.sisyphe.mobile.R
import com.sisyphe.mobile.view.resetData
import com.sisyphe.mobile.viewModel.HeavyAggregateModel

/**
 * 显示置顶功能规则如下
 * 1：如果是最新的情况下，只要item不可见则显示置顶，点击置顶-回到当天最近的item
 * 2: 如果是最热的情况下 到了第三屏幕则显示，点击后到顶部
 */
@Composable
fun HeavyDetailTopView(heavyDetailViewModel: HeavyAggregateModel) {
    Column(
        modifier = Modifier
            .width(40.dp)
            .height(40.dp)
            .background(
                shape = RoundedCornerShape(40.dp),
                color = Color(0x80000000)
            )
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                //最热回到顶部
                if (heavyDetailViewModel.isBestHot.value) {
                    heavyDetailViewModel.updateChooseIndexPosition(0)
                } else {
                    //如果是从日历点击而来，有可能找不到离当天最近的数据，这里需要清理数据数据后重新请求
                    val nearestId = heavyDetailViewModel.nearestItemCalendarId
                    val position =
                        heavyDetailViewModel.detailPageEntityList.indexOfFirst { it.releaseCalendarId == nearestId }
                    Log.d("HeavyDetailsView", "position=$position")
                    if (position == -1) {
                        //没找到当前数据,重新请求当前数据
                        resetData(
                            heavyDetailViewModel = heavyDetailViewModel,
                            chooseTabIndex = heavyDetailViewModel.nowChooseTabBarIndex.intValue,
                            isNewHot = heavyDetailViewModel.isBestHot.value
                        )
                        return@clickable
                    } else {
                        //最新，回到当前item
                        heavyDetailViewModel.updateChooseIndexPosition(
                            heavyDetailViewModel.getChooseIndex(
                                heavyDetailViewModel.detailPageEntityList
                            )
                        )
                    }
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {

        val isBestHot = remember {
            heavyDetailViewModel.isBestHot
        }

        if (isBestHot.value) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                LegoImage(
                    model = R.drawable.lib_market_heavy_detail_back_top,
                    modifier = Modifier
                        .width(lego_design_spacing_m)
                        .height(lego_design_spacing_m)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(
                    if (isBestHot.value) {
                        20.dp
                    } else {
                        40.dp
                    }
                )
                .padding(top = 2.dp),
            contentAlignment =
            if (isBestHot.value) {
                Alignment.TopCenter
            } else {
                Alignment.Center
            }
        ) {
            LegoText(
                maxLines = 2,
                text = if (isBestHot.value) {
                    "置顶"
                } else {
                    "回到\n今天"
                },
                attribute = lego_design_label_05_400,
                color = Color.White
            )
        }
    }
}


