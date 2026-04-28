package com.sisyphe.culture.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_04_400
import com.lego.design.lego_design_color_background_brand_primary_1
import com.lego.design.lego_design_color_background_gray_1
import com.lego.design.lego_design_color_line_gray_1
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_05_300
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_05_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.gaea.pojo.response.CultureDetailResponse.ActivityStatus
import com.sisyphe.gaea.pojo.response.CultureDetailResponse.RenderingStyle
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert
import kotlinx.coroutines.launch

@Composable
internal fun CultureSessionListComponent(
    modifier: Modifier = Modifier,
    cultureSessionListViewModel: CultureSessionListViewModel = viewModel(),
    onSessionListClick: (CultureDetailResponse.CultureInfoBean.TourActivity.ActivityInfo) -> Unit
) {
    val sessionList = remember { cultureSessionListViewModel.sessionList }
    val lazyListState = rememberLazyListState()
    var targetIndex by remember { mutableIntStateOf(0) }
    val currentActivityId by remember { cultureSessionListViewModel.currentActivityId }
    val coroutineScope = rememberCoroutineScope()

    LazyRow(
        state = lazyListState,
        modifier = modifier
            .height(50.dp)
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs)
    ) {
        itemsIndexed(sessionList) { _, item ->
            SessionComponent(item, cultureSessionListViewModel) {
                cultureSessionListViewModel.updateActivityId(item.activityId)
                onSessionListClick(it)
            }
        }

        if (sessionList.size >= 6) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(2f, true)
                        .background(
                            color = lego_design_color_background_gray_1,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(lego_design_spacing_xs)
                        .clickableNoInteraction {
                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.cultureSessionDetail)
                                .withString(CommonConstant.BundleKey.SESSION_ID, cultureSessionListViewModel.tourActivityId.value)
                                .navigation()
                        },
                ) {
                    LegoText(
                        text = "查看\n全部场次",
                        attribute = lego_design_title_05_500,
                        textAlign = TextAlign.Center,
                        color = lego_design_color_text_icon_black_4,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        val index = sessionList.indexOfFirst { it.activityId == currentActivityId }
        targetIndex = if (-1 == index) {
            0
        } else {
            index
        }
    }

    LaunchedEffect(targetIndex) {
        coroutineScope.launch {
            lazyListState.animateScrollToItem(targetIndex)
        }
    }
}

@Composable
private fun SessionComponent(
    sessionItem: CultureDetailResponse.CultureInfoBean.TourActivity.ActivityInfo,
    cultureSessionListViewModel: CultureSessionListViewModel = viewModel(),
    onSessionListClick: (CultureDetailResponse.CultureInfoBean.TourActivity.ActivityInfo) -> Unit
) {
    val currentActivityId by remember { cultureSessionListViewModel.currentActivityId }

    Box(
        modifier = Modifier
            .width(104.dp)
            .height(50.dp)
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                onSessionListClick(sessionItem)
            }
    ) {
        when (sessionItem.type) {
            RenderingStyle.SAME_CITY -> {
                Column(
                    modifier = Modifier
                        .background(
                            color = if (currentActivityId == sessionItem.activityId) lego_design_color_background_brand_primary_1 else Color.White,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (currentActivityId == sessionItem.activityId) lego_design_color_text_icon_brand_primary else lego_design_color_line_gray_1,
                            shape = RoundedCornerShape(lego_design_spacing_xxs)
                        )
                        .padding(lego_design_spacing_xs)
                ) {
                    LegoText(
                        text = sessionItem.stationName.ifEmpty { sessionItem.addressDetail },
                        attribute = lego_design_title_05_500,
                        color = if (currentActivityId == sessionItem.activityId) lego_design_color_text_icon_brand_primary else lego_design_color_text_icon_black_1,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        LegoText(
                            text = sessionItem.activityStartTime.convert(format = "M/d"),
                            attribute = lego_design_label_05_300,
                            color = lego_design_color_text_icon_black_4
                        )
                        LegoText(
                            text = "·",
                            attribute = lego_design_label_05_300,
                            color = lego_design_color_text_icon_black_4
                        )
                        LegoText(
                            text = "${sessionItem.activityStartTime.convert(format = "HH:mm")}~${
                                sessionItem.activityEndTime.convert(
                                    format = "HH:mm"
                                )
                            }",
                            attribute = lego_design_label_05_300,
                            color = lego_design_color_text_icon_black_4
                        )
                    }
                }
            }

            RenderingStyle.DIFFERENT -> {
                Column(
                    modifier = Modifier
                        .background(
                            color = if (currentActivityId == sessionItem.activityId) lego_design_color_background_brand_primary_1 else Color.White,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (currentActivityId == sessionItem.activityId) lego_design_color_text_icon_brand_primary else lego_design_color_line_gray_1,
                            shape = RoundedCornerShape(lego_design_spacing_xxs)
                        )
                        .padding(lego_design_spacing_xs)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        LegoText(
                            text = sessionItem.areaCity,
                            attribute = lego_design_title_05_500,
                            color = if (currentActivityId == sessionItem.activityId) lego_design_color_text_icon_brand_primary else lego_design_color_text_icon_black_1
                        )
                        LegoText(
                            text = "\u0020·\u0020",
                            attribute = lego_design_title_05_500,
                            color = if (currentActivityId == sessionItem.activityId) lego_design_color_text_icon_brand_primary else lego_design_color_text_icon_black_1
                        )
                        LegoText(
                            text = sessionItem.activityStartTime.convert(format = "M/d"),
                            attribute = lego_design_title_05_500,
                            color = if (currentActivityId == sessionItem.activityId) lego_design_color_text_icon_brand_primary else lego_design_color_text_icon_black_1
                        )
                    }

                    LegoText(
                        text = sessionItem.stationName.ifEmpty { sessionItem.addressDetail },
                        attribute = lego_design_label_05_300,
                        color = lego_design_color_text_icon_black_4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            RenderingStyle.FOOT -> {

            }
        }
        if (ActivityStatus.OVER == sessionItem.activityStatus) {
            LegoText(
                text = "已结束",
                attribute = lego_design_body_04_400,
                color = lego_design_color_text_icon_black_4,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(y = (-8).dp)
                    .width(34.dp)
                    .background(color = lego_design_color_background_gray_1, shape = RoundedCornerShape(2.dp))

            )
        }
    }
}

@Preview
@Composable
private fun CultureSessionListPreview() {
    SessionComponent(
        sessionItem = CultureDetailResponse.CultureInfoBean.TourActivity.ActivityInfo(
            activityEndTime = "2024-07-05 15:00:00",
            activityId = "",
            activityName = "",
            /**
             * 活动副标题
             */
            activitySecondaryTitle = "",
            activityStartTime = "2024-06-25 15:00:00",
            activityStatus = ActivityStatus.OVER,
            areaCity = "广州",
            addressDetail = "",
            stationName = "广州万象城店",
            stationCode = "",
        )
    ) {

    }
}

internal class CultureSessionListViewModel : ViewModel() {

    val currentActivityId = mutableStateOf("")
    val tourActivityId = mutableStateOf("")

    val sessionList = mutableStateListOf<CultureDetailResponse.CultureInfoBean.TourActivity.ActivityInfo>()

    fun updateActivityId(currentActivityId: String) {
        this.currentActivityId.value = currentActivityId
    }

    fun updateTourActivityId(tourActivityId: String) {
        this.tourActivityId.value = tourActivityId
    }

    fun updateSessionList(sessionList: List<CultureDetailResponse.CultureInfoBean.TourActivity.ActivityInfo>) {
        this.sessionList.clear()
        this.sessionList.addAll(sessionList)
    }
}