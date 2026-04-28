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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.sisyphe.framework.viewTrack
import com.sisyphe.gaea.pojo.request.HeavyHighValueRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.component.HeavyDetailHighValueSubTabBar
import com.sisyphe.mobile.component.HeavyHighValueLargerList
import com.sisyphe.mobile.component.HeavyHighValueSmallList
import com.sisyphe.mobile.component.HeavyHighValueTopView
import com.sisyphe.mobile.viewModel.HeavyHighValueModel
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 高值珍藏页面
 */
@Composable
fun HeavyHighValueView(heavyHighValueModel: HeavyHighValueModel = viewModel()) {

    heavyHighValueModel.tag.observeAsState()

    //选择模式
    val isChooseSmallImage = remember {
        heavyHighValueModel.isChooseSmallImage
    }

    //最新false  最热排名true
    val isNewHot = remember {
        heavyHighValueModel.isBestHot
    }

    //置顶功能显示
    val isShowBackTopBottom = remember {
        heavyHighValueModel.isShowBackTopBottom
    }

    //列表数据
    val detailPageEntityList = remember {
        heavyHighValueModel.detailPageEntityList
    }

    //标题栏显示或隐藏
    val isShowSubTitle = remember { mutableStateOf(true) }

    //标题栏点击以及最新最热点击
    LaunchedEffect(isNewHot.value) {
        highValueResetData(
            heavyHighValueModel = heavyHighValueModel,
            isNewHot = isNewHot.value
        )
    }

    //刷新数据
    LaunchedEffect(
        key1 = heavyHighValueModel.inRefreshing.value,
        key2 = heavyHighValueModel.inLoadMore.value
    ) {
        if (heavyHighValueModel.inRefreshing.value) {
            heavyHighValueModel.nowChoosePageIndex.intValue = 1
            heavyHighValueModel.hasMoreData.value = true
            //1 清理全部数据
            heavyHighValueModel.hasInitData = false
            //2 重新请求
            requestDetailPageData(
                heavyHighValueModel = heavyHighValueModel,
                isNewHot = isNewHot.value,
            )
        }

        //加载更多
        if (heavyHighValueModel.inLoadMore.value) {
            heavyHighValueModel.nowChoosePageIndex.intValue += 1
            Log.d("HeavyDetailsView", "上拉加载数据")
            requestDetailPageData(
                pageNum = heavyHighValueModel.nowChoosePageIndex.intValue,
                heavyHighValueModel = heavyHighValueModel,
                isNewHot = isNewHot.value,
            )
        }
    }


    //显示顶部列表
    Column(modifier = Modifier.background(Color.White)) {

        //副标题栏（最新 最热）
        AnimatedVisibility(
            visible = isShowSubTitle.value
        ) {
            HeavyDetailHighValueSubTabBar(isChooseSmallImage, isNewHot)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            if (detailPageEntityList.size > 0) {
                if (isChooseSmallImage.value) {
                    //小图
                    HeavyHighValueSmallList(
                        isShowSubTitle = isShowSubTitle,
                    )
                } else {
                    //大图
                    HeavyHighValueLargerList(
                        isShowSubTitle = isShowSubTitle,
                    )
                }
            } else {
                //显示暂无数据
                if (heavyHighValueModel.hasInitData) {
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


            //置顶功能
            Column(
                modifier = Modifier
                    .padding(bottom = 48.dp, end = 16.dp)
                    .align(Alignment.BottomEnd)
            ) {
                AnimatedVisibility(
                    visible = isShowBackTopBottom.value
                ) {
                    HeavyHighValueTopView(heavyHighValueModel)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewTrack {
            buildJsonObject {
                put("Page", "聚合页高值珍藏")
            }
        }
    }
}


/**
 * 重置数据
 * 主要来着顶部按钮点击和最新最热
 */
fun highValueResetData(
    heavyHighValueModel: HeavyHighValueModel,
    isNewHot: Boolean
) {
    heavyHighValueModel.clearAllDataList()
    heavyHighValueModel.nowChoosePageIndex.intValue = 1
    //1 清理全部数据
    heavyHighValueModel.hasInitData = false
    heavyHighValueModel.hasMoreData.value = true
    requestDetailPageData(
        heavyHighValueModel = heavyHighValueModel,
        isNewHot = isNewHot,
    )
}


/**
 * 首页数据请求
 */
private fun requestDetailPageData(
    heavyHighValueModel: HeavyHighValueModel,
    isNewHot: Boolean,
    pageNum: Int = 1,
) {
    val order = if (isNewHot) {
        "HOTTEST"
    } else {
        "LATEST"
    }
    heavyHighValueModel.doGetHighValueDetailPageForCompose(
        HeavyHighValueRequest(
            pageNum = pageNum,
            pageSize = 10,
            orderField = order
        )
    )
}






