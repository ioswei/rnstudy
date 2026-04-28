package com.sisyphe.read.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Route
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.component.LegoActionBar
import com.lego.design.Lego
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_label_03_500
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxl
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.read.viewModel.CalendarAchievementViewModel
import com.sisyphe.toolkit.Router

@Route(path = Router.ActivityScope.CALENDAR_DRAGON_WORD_ACHIEVEMENT_HISTORY_ACTIVITY, name = "龙字点亮记录")
class CalendarDragonWordAchievementHistoryActivity : ComponentActivity() {

    private val calendarAchievementViewModel: CalendarAchievementViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        setContent {
            MaterialTheme(
                colorScheme = MaterialTheme.colorScheme.copy(
                    background = Color.White
                )
            ) {
                Scaffold(
                    topBar = {
                        LegoActionBar(
                            navigationImageVector = Lego.Default.ArrowLeft(),
                            navigationClick = { finish() },
                            title = "龙字点亮记录"
                        )
                    }
                ) {
                    CalendarDragonWordAchievementHistoryComponent(modifier = Modifier.padding(it))
                }
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        calendarAchievementViewModel.requestCalendarDragonWordAchievementWallForCompose()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalendarDragonWordAchievementHistoryComponent(
    modifier: Modifier = Modifier,
    calendarAchievementViewModel: CalendarAchievementViewModel = viewModel(),
) {
    calendarAchievementViewModel.calendarAchievementWallListTag.observeAsState()
    val calendarAchievementWallMapList = remember { calendarAchievementViewModel.calendarAchievementWallMapList }

    LazyColumn(
        contentPadding = PaddingValues(bottom = lego_design_spacing_xxl),
        modifier = modifier
    ) {
        calendarAchievementWallMapList.forEach { (title, calendarAchievementWallMapList) ->
            stickyHeader {
                LegoText(
                    text = title,
                    attribute = lego_design_label_02_500,
                    color = lego_design_color_text_icon_black_2,
                    modifier = Modifier
                        .padding(start = lego_design_spacing_m)
                        .fillMaxWidth()
                        .background(color = Color.White)
                        .padding(vertical = lego_design_spacing_xs)
                )
            }

            items(calendarAchievementWallMapList) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
                    modifier = Modifier
                        .padding(horizontal = lego_design_spacing_m)
                        .padding(top = lego_design_spacing_xs)
                        .fillMaxWidth()
                ) {
                    it.forEach {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = 1.dp,
                                    color = lego_design_color_line_gray_2,
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(bottom = lego_design_spacing_s)
                        ) {
                            LegoImage(
                                model = it.shengxiaoUrl,
                                modifier = Modifier
                                    .padding(lego_design_spacing_xs)
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                            )

                            LegoText(
                                text = it.litUpTime,
                                attribute = lego_design_label_03_500,
                                color = lego_design_color_text_icon_black_2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                            )
                        }
                    }

                    if (0 != it.size % 4) {
                        repeat(4 - it.size % 4) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = lego_design_spacing_s)
                            )
                        }
                    }
                }
            }
        }
    }
}