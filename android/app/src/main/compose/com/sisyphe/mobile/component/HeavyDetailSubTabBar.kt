package com.sisyphe.mobile.component

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.LegoTabBar
import com.lego.TabBarType
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.sisyphe.mobile.view.HeavySwitchBar
import com.sisyphe.mobile.viewModel.HeavyAggregateModel
import com.sisyphe.mobile.viewModel.HeavyCalendarViewModel


/**
 * 执行动画的副标题
 */
@Composable
internal fun HeavyDetailSubTabBar(
    isChooseSmallImage: MutableState<Boolean>,
    isNewHot: MutableState<Boolean>,
    chooseIndex: MutableIntState,
    heavyDetailViewModel: HeavyAggregateModel,
    heavyCalendarViewModel: HeavyCalendarViewModel = viewModel(),
) {
    Column(modifier = Modifier.padding(top = 8.dp)) {
        LegoTabBar(
            chooseIndex = chooseIndex,
            tabBarList = heavyDetailViewModel.mTabBarList,
            tabBarType = TabBarType.LEVEL_TAG,
            tagPaddingValues=  PaddingValues(8.dp, 4.dp, 8.dp, 4.dp),
            startPadding = lego_design_spacing_m,
            itemClick = { position ->
                Log.d("LegoTabBar", "点击的位置为=$position")
                chooseIndex.intValue = position
            }
        )

        Row(
            modifier = Modifier.padding(
                start = lego_design_spacing_m,
                top = lego_design_spacing_m,
                bottom = lego_design_spacing_m,
                end = lego_design_spacing_m
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "最新",
                color = if (isNewHot.value) {
                    lego_design_color_text_icon_black_3
                } else {
                    lego_design_color_text_icon_brand_primary
                },
                modifier = Modifier.clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }) {
                    isNewHot.value = false
                }

            )
            Text(
                text = "最热",
                modifier = Modifier
                    .padding(start = 24.dp)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }) {
                        isNewHot.value = true
                    },
                color = if (isNewHot.value) {
                    lego_design_color_text_icon_brand_primary
                } else {
                    lego_design_color_text_icon_black_3
                },
            )

            Spacer(
                modifier = Modifier
                    .width(0.dp)
                    .weight(1f)
                    .padding(end = lego_design_spacing_s),
            )

            if (heavyDetailViewModel.detailPageEntityList.size != 0) {
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(24.dp)
                        .background(
                            color = Color.White, shape = CircleShape
                        )
                        .border(
                            width = 1.dp,
                            shape = CircleShape,
                            color = lego_design_color_line_gray_2
                        )
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }) {
                            val releaseDate =
                                heavyDetailViewModel.detailPageEntityList[heavyDetailViewModel.nowChooseRealTimeIndexPosition.intValue].releaseDate
                            val categoryId =
                                heavyDetailViewModel.mTabBarCategoryList[chooseIndex.intValue].categoryId
                            heavyDetailViewModel.isShowingCalendar.value = true
                            heavyCalendarViewModel.openHeavyCalendar(
                                categoryId = if (categoryId == -1) {
                                    0
                                } else {
                                    categoryId
                                },
                                year = releaseDate
                                    .substring(0, 4)
                                    .toInt(),
                                month = releaseDate
                                    .substring(4, 6)
                                    .toInt(),
                                day = releaseDate
                                    .substring(6, 8)
                                    .toInt()
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    LegoText(
                        text = "日历视图",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_1,
                        textAlign = TextAlign.Center,
                    )
                }
            }


            Spacer(modifier = Modifier.width(lego_design_spacing_s))

            HeavySwitchBar(
                block = { isCheck ->
                    heavyDetailViewModel.updateIsNeedPreData(false)
                    isChooseSmallImage.value = !isCheck
                },
                width = 64.dp,
                height = 24.dp,
                switchIsOpen = !isChooseSmallImage.value
            )
        }
    }
}