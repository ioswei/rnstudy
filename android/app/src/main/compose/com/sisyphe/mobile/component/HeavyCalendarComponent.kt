package com.sisyphe.mobile.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_label_05_500
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_03_500
import com.lego.design.lego_design_title_04_500
import com.lego.design.lego_design_title_serif_01_600
import com.sisyphe.framework.actualWidth
import com.sisyphe.gaea.pojo.request.HeavyCalendarResponse
import com.sisyphe.mobile.model.CalendarEntity
import com.sisyphe.mobile.viewModel.HeavyCalendarViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
internal fun HeavyCalendarComponent(
    modifier: Modifier = Modifier,
    heavyCalendarViewModel: HeavyCalendarViewModel = viewModel(),
    onDismissClickBlock: () -> Unit = {},
    onCalendarBoxClick: (CalendarEntity.CalendarBean<HeavyCalendarResponse.HeavyCalendarEntity.HeavyCalendar>) -> Unit
) {
    Column(modifier = modifier) {
        TopBar {
            onDismissClickBlock.invoke()
            heavyCalendarViewModel.dismissHeavyCalendar()
        }
        WeekBar()
        CalendarBox(onCalendarBoxClick = onCalendarBoxClick)
    }
}

@Composable
private fun ColumnScope.TopBar(onDismissClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(horizontal = lego_design_spacing_m)
            .align(Alignment.CenterHorizontally),
        horizontalArrangement = Arrangement.End
    ) {
        LegoText(
            text = "重磅推荐日历",
            attribute = lego_design_title_03_500,
            color = lego_design_color_text_icon_black_1,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(start = 24.dp)
                .align(Alignment.CenterVertically)
                .weight(1f)
        )

        Icon(
            imageVector = Lego.Default.CloseRegular(),
            contentDescription = null,
            tint = lego_design_color_text_icon_black_1,
            modifier = Modifier
                .size(24.dp)
                .align(Alignment.CenterVertically)
                .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                    onDismissClick?.invoke()
                }
        )
    }
}

@Composable
private fun WeekBar() {
    val weekList = remember {
        mutableStateListOf(
            "一", "二", "三", "四", "五", "六", "日",
        )
    }
    Row(
        modifier = Modifier
            .padding(horizontal = lego_design_spacing_m)
            .fillMaxWidth()
            .height(30.dp)
    ) {
        weekList.forEachIndexed { _, item ->
            LegoText(
                text = item,
                attribute = lego_design_label_05_500,
                color = lego_design_color_text_icon_black_3,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .width(38.dp.actualWidth())
                    .weight(1f)
                    .align(Alignment.CenterVertically)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalendarBox(
    heavyCalendarViewModel: HeavyCalendarViewModel = viewModel(),
    onCalendarBoxClick: (CalendarEntity.CalendarBean<HeavyCalendarResponse.HeavyCalendarEntity.HeavyCalendar>) -> Unit
) {
    heavyCalendarViewModel.heavyCalendarBookListTag.observeAsState(initial = Unit)
    val calendarForLinearList = remember { heavyCalendarViewModel.calendarForLinearList }

    if (calendarForLinearList.isNotEmpty()) {
        val theCalendarIndexAnchor by remember { heavyCalendarViewModel.theCalendarIndexAnchor }
        val lazyListState = rememberLazyListState(initialFirstVisibleItemIndex = theCalendarIndexAnchor)
        val inCalculation by remember { heavyCalendarViewModel.inCalculation }
        val coroutineScope = rememberCoroutineScope()
        val nestedScrollSource by remember { heavyCalendarViewModel.nestedScrollSource }
        val nestedScrollConnection = remember {
            object : NestedScrollConnection {
                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    coroutineScope.launch {
                        heavyCalendarViewModel.updateNestedScrollSource(null)
                    }
                    return super.onPostFling(consumed, available)
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    coroutineScope.launch {
                        heavyCalendarViewModel.updateNestedScrollSource(NestedScrollSource.Fling)
                    }
                    return super.onPreFling(available)
                }

                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (NestedScrollSource.Drag == source) {
                        coroutineScope.launch {
                            heavyCalendarViewModel.updateNestedScrollSource(source)
                        }
                    }
                    return super.onPreScroll(available, source)
                }
            }
        }

        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs)
                .nestedScroll(nestedScrollConnection)
        ) {
            calendarForLinearList.forEach { calendarEntity ->
                when (calendarEntity.calendarType) {
                    CalendarEntity.CalendarType.CALENDAR_MONTH -> {
                        stickyHeader {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .background(color = Color.White),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                LegoText(
                                    text = "${calendarEntity.calendarList[0].year}年${calendarEntity.calendarList[0].month + 1}月",
                                    attribute = lego_design_title_04_500,
                                    color = lego_design_color_text_icon_black_1
                                )
                            }
                        }
                    }

                    CalendarEntity.CalendarType.CALENDAR_DAY -> {
                        itemsIndexed(calendarEntity.calendarList.chunked(7)) { _, calendarList ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Absolute.SpaceEvenly
                                ) {
                                    calendarList.forEachIndexed { _, calendarEntity ->
                                        val isClickEmptyCalendar by remember { heavyCalendarViewModel.isClickEmptyCalendar }

                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(38f / 68f)
                                                .clickable(
                                                    enabled = !isClickEmptyCalendar,
                                                    indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                                    if (calendarEntity.actual) {
                                                        calendarEntity.extraData.apply {
                                                            if (null != this.value) {
                                                                onCalendarBoxClick(calendarEntity)
                                                                heavyCalendarViewModel.dismissHeavyCalendar()
                                                            } else {
                                                                heavyCalendarViewModel.clickEmptyCalendar()
                                                            }
                                                        }
                                                    }
                                                }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(1f),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (heavyCalendarViewModel.isToday("${calendarEntity.year}${calendarEntity.month + 1}${calendarEntity.day}")) {
                                                    /* 今天 */
                                                    LegoText(
                                                        text = if (calendarEntity.actual) "今" else "",
                                                        attribute = lego_design_label_02_500,
                                                        color = if (heavyCalendarViewModel.isChecked("${calendarEntity.year}${calendarEntity.month}${calendarEntity.day}")) lego_design_color_text_icon_white_1 else lego_design_color_text_icon_brand_primary,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier
                                                            .size(28.dp.actualWidth())
                                                            .background(
                                                                color = if (heavyCalendarViewModel.isChecked("${calendarEntity.year}${calendarEntity.month}${calendarEntity.day}")) lego_design_color_text_icon_brand_primary else Color.White,
                                                                shape = CircleShape
                                                            )
                                                            .padding(top = 3.dp)
                                                    )
                                                } else {
                                                    /* 日期 */
                                                    LegoText(
                                                        text = if (calendarEntity.actual) "${calendarEntity.day}" else "",
                                                        attribute = lego_design_label_02_500,
                                                        color = if (heavyCalendarViewModel.isChecked("${calendarEntity.year}${calendarEntity.month}${calendarEntity.day}")) lego_design_color_text_icon_white_1 else lego_design_color_text_icon_black_1,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier
                                                            .size(28.dp.actualWidth())
                                                            .background(
                                                                color = if (heavyCalendarViewModel.isChecked("${calendarEntity.year}${calendarEntity.month}${calendarEntity.day}")) lego_design_color_text_icon_brand_primary else Color.White,
                                                                shape = CircleShape
                                                            )
                                                            .padding(top = 3.dp)
                                                    )
                                                }
                                            }

                                            /* 重磅商品 */
                                            if (calendarEntity.actual) {
                                                AnimatedVisibility(
                                                    visible = null != calendarEntity.extraData.value,
                                                    enter = fadeIn(animationSpec = tween(durationMillis = 800)),
                                                    modifier = Modifier
//                                                        .padding(top = lego_design_spacing_xxs)
                                                        .align(Alignment.CenterHorizontally)
                                                ) {
                                                    calendarEntity.extraData.let { heavyCalendar ->
                                                        val heavyCalendarValue = heavyCalendar.value
                                                        if (null != heavyCalendarValue) {
                                                            Box(
                                                                modifier = Modifier
//                                                                    .aspectRatio(38f / 36f)
//                                                                    .fillMaxWidth()
//                                                                    .weight(1f)
                                                                    .width(38.dp.actualWidth())
                                                                    .fillMaxHeight()
                                                                    .background(color = lego_design_color_text_icon_brand_primary, shape = RoundedCornerShape(4.dp)),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                val titleName = heavyCalendarValue.releaseTag
                                                                LegoText(
                                                                    text = when (titleName.length) {
                                                                        in 1..3 -> {
                                                                            titleName
                                                                        }

                                                                        4 -> {
                                                                            titleName.substring(0, 2) + "\n" + titleName.substring(2)
                                                                        }

                                                                        in 5..6 -> {
                                                                            titleName.substring(0, 3) + "\n" + titleName.substring(3)
                                                                        }

                                                                        else -> {
                                                                            titleName
                                                                        }
                                                                    },
                                                                    attribute = lego_design_label_05_500,
                                                                    color = lego_design_color_text_icon_white_1,
                                                                    textAlign = TextAlign.Center,
                                                                    maxLines = 2,
                                                                )

                                                                if (1 < heavyCalendarValue.countNum) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .offset(x = 6.dp, y = (-6).dp)
                                                                            .background(color = lego_design_color_text_icon_brand_primary, shape = CircleShape)
                                                                            .border(width = 1.dp, color = Color.White, shape = CircleShape)
                                                                            .align(Alignment.TopEnd),
                                                                        contentAlignment = Alignment.Center
                                                                    ) {
                                                                        LegoText(
                                                                            text = "${heavyCalendarValue.countNum}",
                                                                            attribute = lego_design_label_05_500,
                                                                            color = lego_design_color_text_icon_white_1,
                                                                            modifier = Modifier.padding(horizontal = lego_design_spacing_xxs)
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    color = lego_design_color_line_gray_2,
                                    thickness = 1.dp,
                                    modifier = Modifier
                                        .padding(top = lego_design_spacing_xs)
                                        .fillMaxWidth(),
                                )
                            }
                        }
                    }

                    CalendarEntity.CalendarType.CALENDAR_HEAVY_TITLE -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .background(color = Color.White),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                LegoText(
                                    text = "${calendarEntity.calendarList[0].month + 1}月敬请期待",
                                    attribute = lego_design_title_04_500,
                                    color = lego_design_color_text_icon_black_3
                                )
                            }
                        }
                    }

                    CalendarEntity.CalendarType.CALENDAR_HEAVY -> {
                        itemsIndexed(
                            items = calendarEntity.calendarList.chunked(7),
                        ) { index, calendarList ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    calendarList.forEachIndexed { index, calendarEntity ->
                                        AnimatedVisibility(
                                            visible = null != calendarEntity.extraData.value,
                                            enter = fadeIn(animationSpec = tween(durationMillis = 800))
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .padding(
                                                        end = if (index == calendarList.lastIndex) 0.dp else lego_design_spacing_xs,
                                                        bottom = lego_design_spacing_xs
                                                    )
                                                    .width(38.dp.actualWidth())
                                                    .aspectRatio(38f / 36f)
                                            ) {
                                                if (calendarEntity.actual) {
                                                    calendarEntity.extraData.let { heavyCalendar ->
                                                        val heavyCalendarValue = heavyCalendar.value
                                                        if (null != heavyCalendarValue) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxSize()
                                                                    .background(color = lego_design_color_text_icon_brand_primary, shape = RoundedCornerShape(4.dp)),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                LegoText(
                                                                    text = heavyCalendarValue.releaseTag,
                                                                    attribute = lego_design_label_05_500,
                                                                    color = lego_design_color_text_icon_white_1,
                                                                    textAlign = TextAlign.Center
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (index == calendarEntity.calendarList.lastIndex) {
                                    HorizontalDivider(
                                        color = lego_design_color_line_gray_2,
                                        thickness = 1.dp,
                                        modifier = Modifier
                                            .padding(vertical = lego_design_spacing_s)
                                            .fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            /* 当列表滚动到底部时就开始请求下一年的数据 */
            item {
                if (!inCalculation) {
                    heavyCalendarViewModel.initSuffixCalendarList()
                }
            }
        }

        LaunchedEffect(key1 = theCalendarIndexAnchor) {
            snapshotFlow { theCalendarIndexAnchor }
                .distinctUntilChanged()
                .collect { theCalendarIndexAnchor ->
                    lazyListState.animateScrollToItem(theCalendarIndexAnchor)
                }
        }

        LaunchedEffect(key1 = lazyListState) {
            snapshotFlow { lazyListState.firstVisibleItemIndex }
                .distinctUntilChanged()
                .collect {
                    coroutineScope.launch {
                        heavyCalendarViewModel.getYearAndMonthForCurrentItem(it)
                    }
                }
        }

        LaunchedEffect(key1 = nestedScrollSource) {
            /* 监听列表滚动状态，当列表处于停滞时并且在第一条则触发机制 */
            snapshotFlow { nestedScrollSource }
                .map { null == it && 0 == lazyListState.firstVisibleItemIndex }
                .distinctUntilChanged()
                .filter { it }
                .collect {
                    if (!inCalculation) {
                        val firstVisibleItemIndex = lazyListState.firstVisibleItemIndex
                        val firstVisibleItemScrollOffset = lazyListState.firstVisibleItemScrollOffset

                        heavyCalendarViewModel.initPrefixCalendarList { size ->
                            coroutineScope.launch {
                                lazyListState.scrollToItem(firstVisibleItemIndex + size, firstVisibleItemScrollOffset)
                            }
                        }
                    }
                }
        }
    } else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            LegoText(
                text = "数据准备中",
                attribute = lego_design_title_serif_01_600,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        }
    }

    LaunchedEffect(key1 = Unit) {
        launch {
            heavyCalendarViewModel.initCalendarList()
        }
    }
}

@Preview
@Composable
private fun HeavyCalendarPreview() {
    Column(
        modifier = Modifier
            .padding(horizontal = lego_design_spacing_m)
            .fillMaxWidth()
            .aspectRatio(358f / 540f)
    ) {
        TopBar()
        WeekBar()
        CalendarBox {

        }
    }
}