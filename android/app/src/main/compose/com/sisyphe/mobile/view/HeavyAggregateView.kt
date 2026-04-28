package com.sisyphe.mobile.view

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gaea.viewModel.HeavyDetailViewModel
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.sisyphe.gaea.pojo.request.HeavyDetailPageRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.component.HeavyAggregateLargerList
import com.sisyphe.mobile.component.HeavyDetailSubTabBar
import com.sisyphe.mobile.component.HeavyDetailTopView
import com.sisyphe.mobile.component.HeavyDetailsSmallList
import com.sisyphe.mobile.viewModel.HeavyAggregateModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * 重磅聚合页面
 */
@Composable
fun HeavyAggregateView(heavyDetailViewModel: HeavyAggregateModel = viewModel()) {
    //选择模式
    val isChooseSmallImage = remember {
        heavyDetailViewModel.isChooseSmallImage
    }

    //选择位置
    val chooseTabIndex = remember {
        heavyDetailViewModel.nowChooseTabBarIndex
    }

    //最新false  最热排名true
    val isNewHot = remember {
        heavyDetailViewModel.isBestHot
    }

    //需要预请求数据
    val isNeedPreData = remember {
        heavyDetailViewModel.isNeedPreData
    }

    //标题栏显示或隐藏
    val isShowSubTitle = remember { mutableStateOf(true) }

    //标题栏数据
    val tabBarList = heavyDetailViewModel.mTabBarList

    //年份显示
    val isShowYears = remember {
        heavyDetailViewModel.isShowYears
    }

    //置顶功能显示
    val isShowBackTopBottom = remember {
        heavyDetailViewModel.isShowBackTopBottom
    }

    //列表数据
    val detailPageEntityList = remember {
        heavyDetailViewModel.detailPageEntityList
    }

    val calendarData by remember { heavyDetailViewModel.calendarData }

    //点击日历监听
    LaunchedEffect(key1 = calendarData) {
        calendarData?.let {
            if (it.calendarId != 0 && it.releaseDate.isNotEmpty()) {
                if (isNewHot.value) {
                    isNewHot.value = false
                }
                heavyDetailViewModel.comeFromClickCalendar = true
                toCalendarDate(
                    releaseDataId = it.calendarId,
                    heavyDetailViewModel = heavyDetailViewModel,
                    releaseDate = it.releaseDate
                )
            }
        }
    }

    //请求到tabBar数据后再请求列表数据
    if (tabBarList.isNotEmpty()) {

        //标题栏点击以及最新最热点击
        LaunchedEffect(key1 = chooseTabIndex.intValue, key2 = isNewHot.value) {
            resetData(
                heavyDetailViewModel = heavyDetailViewModel,
                chooseTabIndex = chooseTabIndex.intValue,
                isNewHot = isNewHot.value
            )
        }

        //刷新数据
        LaunchedEffect(
            key1 = heavyDetailViewModel.inRefreshing.value,
            key2 = heavyDetailViewModel.inLoadMore.value
        ) {
            if (heavyDetailViewModel.inRefreshing.value && heavyDetailViewModel.isBestHot.value) {
                heavyDetailViewModel.nowChoosePageIndex.intValue = 1
                Log.d("HeavyDetailsView", "下拉刷新数据")
                //1 清理全部数据
                heavyDetailViewModel.hasInitData = false
                //2 重新请求
                val categoryId = heavyDetailViewModel.mTabBarCategoryList[chooseTabIndex.intValue]
                requestDetailPageData(
                    categoryId = categoryId.categoryId,
                    heavyDetailViewModel = heavyDetailViewModel,
                    hasWantedSort = isNewHot.value,
                    beginDate = ""
                )
            }

            //加载更多
            if (heavyDetailViewModel.inLoadMore.value && heavyDetailViewModel.isBestHot.value) {
                heavyDetailViewModel.nowChoosePageIndex.intValue += 1
                Log.d("HeavyDetailsView", "上拉加载数据")
                val categoryId = heavyDetailViewModel.mTabBarCategoryList[chooseTabIndex.intValue]
                requestDetailPageData(
                    pageNum = heavyDetailViewModel.nowChoosePageIndex.intValue,
                    categoryId = categoryId.categoryId,
                    heavyDetailViewModel = heavyDetailViewModel,
                    hasWantedSort = isNewHot.value,
                    beginDate = ""
                )
            }
        }

        //预请求
        LaunchedEffect(Unit) {
            snapshotFlow { isNeedPreData.value }.distinctUntilChanged().collectLatest {
                if (it) {
                    Log.d("HeavyDetailModel", "开始预请求数据$isNeedPreData")
                    requestDetailPageData(
                        categoryId = heavyDetailViewModel.mTabBarCategoryList[chooseTabIndex.intValue].categoryId,
                        heavyDetailViewModel = heavyDetailViewModel,
                        hasWantedSort = isNewHot.value,
                        beginDate = heavyDetailViewModel.beginDate.value,
                        operator = heavyDetailViewModel.operator
                    )
                }
            }
        }

        //显示顶部列表
        Column(modifier = Modifier.background(Color.White)) {

            //副标题栏（最新 最热 日历视图）
            AnimatedVisibility(
                visible = isShowSubTitle.value
            ) {
                HeavyDetailSubTabBar(isChooseSmallImage, isNewHot, chooseTabIndex, heavyDetailViewModel)
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (detailPageEntityList.size > 0) {
                    if (isChooseSmallImage.value) {
                        //小图
                        HeavyDetailsSmallList(
                            isShowSubTitle = isShowSubTitle,
                            block = { isPreLoadMore ->
                                heavyDetailViewModel.preLoadMoreData(isPreLoadMore)
                            }
                        )
                    } else {
                        //大图
                        HeavyAggregateLargerList(
                            isShowSubTitle = isShowSubTitle,
                            isPreLoadMore = { isPreLoadMore ->
                                heavyDetailViewModel.preLoadMoreData(isPreLoadMore)
                            }
                        )
                    }
                } else {
                    //显示暂无数据
                    if (heavyDetailViewModel.hasInitData) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                            )
                            LegoImage(
                                modifier = Modifier
                                    .width(100.dp)
                                    .height(100.dp),
                                model = "",
                                contentScale = ContentScale.FillBounds,
                                placeholder = painterResource(id = R.mipmap.lib_framework_v2_no_data),
                                error = painterResource(id = R.mipmap.lib_framework_v2_no_data),
                            )

                            LegoText(
                                modifier = Modifier.padding(top = lego_design_spacing_m),
                                attribute = lego_design_label_03_400,
                                color = Color(0x66000000),
                                textAlign = TextAlign.Center,
                                text = "暂未找到更多重磅  请重新选择后再试哦"
                            )
                        }
                    }
                }

                //显示年份
                Column(
                    modifier = Modifier
                        .padding(top = 24.dp)
                        .align(Alignment.TopEnd)
                ) {
                    AnimatedVisibility(
                        visible = isShowYears.value && chooseTabIndex.intValue == 0 && !isNewHot.value
                    ) {
                        ParticularYear(heavyDetailViewModel)
                    }
                }

                //置顶功能
                Column(
                    modifier = Modifier
                        .padding(bottom = 48.dp, end = 16.dp)
                        .align(Alignment.BottomEnd)
                ) {
                    AnimatedVisibility(
                        visible = isShowBackTopBottom.value
                    ) {
                        HeavyDetailTopView(heavyDetailViewModel)
                    }
                }
            }
        }
    }
}


/**
 * 重置数据
 * 主要来着顶部按钮点击和最新最热
 */
fun resetData(
    heavyDetailViewModel: HeavyAggregateModel,
    chooseTabIndex: Int,
    isNewHot: Boolean
) {
    Log.d("HeavyDetailsView", "标题栏点击以及最新最热点击")
    heavyDetailViewModel.updateIsNeedPreData(false)
    heavyDetailViewModel.clearAllDataList()
    heavyDetailViewModel.nowChoosePageIndex.intValue = 1
    //1 清理全部数据
    heavyDetailViewModel.hasInitData = false
    //2 重新请求
    val categoryId = heavyDetailViewModel.mTabBarCategoryList[chooseTabIndex]
    requestDetailPageData(
        categoryId = categoryId.categoryId,
        heavyDetailViewModel = heavyDetailViewModel,
        hasWantedSort = isNewHot,
        beginDate = ""
    )
}


/**
 * 年份显示
 */
@Composable
fun ParticularYear(heavyDetailViewModel: HeavyAggregateModel) {
    Box(
        modifier = Modifier
            .width(76.dp)
            .height(32.dp)
            .background(
                shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
                color = Color.White
            ),
        contentAlignment = Alignment.Center
    ) {
        LegoText(text = heavyDetailViewModel.nowChooseYears.value, modifier = Modifier)
    }
}

/**
 * 跳转到日历
 * 1：如果选中日期在当前日期范围内，则移动到当前日期
 * 2：如果选中日期在当前日期范围外，则清理全部数据，重新通过current请求数据，如果用户此时点击了置顶功能，则在清理数据，重新
 */
private fun toCalendarDate(
    releaseDataId: Int,
    releaseDate: String,
    heavyDetailViewModel: HeavyAggregateModel
) {
    val list = heavyDetailViewModel.detailPageEntityList
    val position = list.indexOfFirst { it.releaseCalendarId == releaseDataId }
    if (position != -1) {
        Log.d("HeavyDetailsView", "日历数据返回到固定位置")
        heavyDetailViewModel.updateChooseIndexPosition(position)
    } else {
        Log.d("HeavyDetailsView", "当前数据里面没找到固定数据")
        //当前数据没有请求到这个数据，需要重新请求数据
        heavyDetailViewModel.nowChoosePageIndex.intValue = 1
        //1 清理全部数据
        heavyDetailViewModel.hasInitData = false
        //2 重新请求
        val categoryId =
            heavyDetailViewModel.mTabBarCategoryList[heavyDetailViewModel.nowChooseTabBarIndex.intValue]
        requestDetailPageData(
            categoryId = categoryId.categoryId,
            heavyDetailViewModel = heavyDetailViewModel,
            hasWantedSort = heavyDetailViewModel.isBestHot.value,
            beginDate = releaseDate
        )
    }
}

/**
 * 首页数据请求
 */
private fun requestDetailPageData(
    categoryId: Int,
    heavyDetailViewModel: HeavyDetailViewModel,
    hasWantedSort: Boolean,
    beginDate: String,
    pageNum: Int = 1,
    operator: String? = null
) {
    heavyDetailViewModel.doGetHeavyDetailPageForCompose(
        HeavyDetailPageRequest(
            pageNum = pageNum,
            categoryId = if (categoryId == -1) {
                null
            } else {
                categoryId
            },
            pageSize = 20,
            hasWantedSort = hasWantedSort,
            beginDate = beginDate,
            operator = operator
        )
    )
}






