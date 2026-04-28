package com.sisyphe.mobile.activity.shop_around

import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.king.ultraswiperefresh.NestedScrollMode
import com.king.ultraswiperefresh.UltraSwipeRefresh
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
import com.lego.LegoSkeleton
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_black_5
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_error
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_05_500
import com.lego.modifier.clickableNoInteraction
import com.poseidon.Poseidon
import com.sisyphe.comments.dialog.CommonBottomSheetForComposeDialog
import com.sisyphe.framework.setNavigatorBarColor
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity
import com.sisyphe.gaea.pojo.response.ShopAroundResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundCouponView
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundHeavyRecommendDetailHead
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundItTheEnd
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundNoData
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundSearchViewModel
import com.sisyphe.mobile.view.SisypheRefreshComponent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 新版逛店营销活动
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.storeAroundDetailSearch, name = "新版逛店营销活动")
class ShopAroundDetailSearchActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_SEARCH_DATA)
    @JvmField
    var conditionActivityEntity: ShopAroundDetailQueryEntity.ConditionActivityEntity? = null

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE)
    @JvmField
    var stationCode = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)
        setNavigatorBarColor(R.color.color_f5f5f5)
        ARouter.getInstance().inject(this)

        setContent {
            ShopAroundDetailSearchActivityCompose()
        }
    }


    @Composable
    fun ShopAroundDetailSearchActivityCompose(shopAroundSearchViewModel: ShopAroundSearchViewModel = viewModel()) {
        shopAroundSearchViewModel.getActivityProductPageTag.observeAsState()
        shopAroundSearchViewModel.stationCode = stationCode
        shopAroundSearchViewModel.conditionActivityTopEntity = conditionActivityEntity

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xffF7F7F7))
        ) {

            ShopAroundDetailSearchActivitySearch()

            ShopAroundDetailSearchActivityCoupon()

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                    )
                    .padding(
                        start = lego_design_spacing_m, end = lego_design_spacing_m
                    )
            ) {
                ShopAroundDetailSearchActivityTabBar()
                LazyColumnForUltraSwipe()
            }
        }

    }

    @Composable
    fun ShopAroundDetailSearchActivityTabBar(shopAroundSearchViewModel: ShopAroundSearchViewModel = viewModel()) {

        val nowChooseTabIndex = remember {
            shopAroundSearchViewModel.nowChooseTabIndex
        }

        val nowChooseTabSortData = remember {
            shopAroundSearchViewModel.nowChooseTabSortData
        }

        Row(
            modifier = Modifier.padding(
                end = lego_design_spacing_m,
                top = lego_design_spacing_s
            )
        ) {

            LegoText(
                "默认", attribute = lego_design_label_02_400,
                modifier = Modifier
                    .padding(end = 24.dp)
                    .clickableNoInteraction {
                        nowChooseTabIndex.value = 0
                    },
                color = if (nowChooseTabIndex.value == 0) {
                    lego_design_color_text_icon_brand_primary
                } else {
                    Color(0x99000000)
                }
            )

            LegoText(
                "销量", attribute = lego_design_label_02_400,
                modifier = Modifier
                    .padding(end = 24.dp)
                    .clickableNoInteraction {
                        nowChooseTabIndex.value = 1
                    },
                color = if (nowChooseTabIndex.value == 1) {
                    lego_design_color_text_icon_brand_primary
                } else {
                    Color(0x99000000)
                }
            )

            Row(
                modifier = Modifier.clickableNoInteraction {
                    if (nowChooseTabIndex.value == 2) {
                        if (nowChooseTabSortData.value == 0) {
                            nowChooseTabSortData.value = 1
                        } else {
                            nowChooseTabSortData.value = 0
                        }
                    } else {
                        nowChooseTabIndex.value = 2
                        nowChooseTabSortData.value = 0
                    }
                }, verticalAlignment = Alignment.CenterVertically
            ) {
                LegoText(
                    "价格", attribute = lego_design_label_02_400,
                    color = if (nowChooseTabIndex.value == 2) {
                        lego_design_color_text_icon_brand_primary
                    } else {
                        Color(0x99000000)
                    }
                )

                Spacer(modifier = Modifier.width(5.dp))

                Image(
                    painter = painterResource(
                        if (nowChooseTabIndex.intValue == 2) {
                            when (nowChooseTabSortData.value) {
                                0 -> {
                                    R.drawable.lib_search_ic_order_indicator_asc_green
                                }

                                1 -> {
                                    R.drawable.lib_search_ic_order_indicator_desc_green
                                }

                                else -> {
                                    R.drawable.lib_search_ic_order_indicator_green_normal
                                }
                            }
                        } else {
                            R.drawable.lib_search_ic_order_indicator_green_normal
                        },
                    ), "", modifier = Modifier.padding(bottom = 1.dp)
                )
            }
        }


    }


    @Composable
    fun ShopAroundDetailSearchActivitySearch(shopAroundSearchViewModel: ShopAroundSearchViewModel = viewModel()) {
        var userMessage by remember {
            shopAroundSearchViewModel.searchTitle
        }

        val closeKeyBord = remember {
            shopAroundSearchViewModel.closeKeyBord
        }

        val keyboardController = LocalSoftwareKeyboardController.current

        val focusManager = LocalFocusManager.current

        val focusRequester = remember { FocusRequester() }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 44.dp, end = lego_design_spacing_s)
        ) {

            Icon(
                imageVector = Lego.Default.ArrowLeft(),
                contentDescription = null,
                tint = lego_design_color_text_icon_black_4,
                modifier = Modifier
                    .clickableNoInteraction {
                        finish()
                    }
                    .padding(start = lego_design_spacing_m)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .background(
                        color = Color.White, shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                BasicTextField(
                    value = userMessage,
                    onValueChange = {
                        userMessage = it
                    },
                    textStyle = TextStyle(
                        fontSize = 16.sp,
                        color = Color.Black,
                        lineHeight = 26.sp
                    ),
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Search
                    ),
                    singleLine = true,
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            // 执行搜索操作
                            closeKeyBord.value = true
                            shopAroundSearchViewModel.refreshData()
                            // 收起键盘
                            focusManager.clearFocus()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .padding(start = 36.dp),
                )



                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {

                    Icon(
                        imageVector = Lego.Default.Search(),
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier
                            .clickableNoInteraction {
                                finish()
                            }
                            .padding(start = lego_design_spacing_m)
                            .size(16.dp)
                    )
                    if (userMessage.isEmpty()) {
                        LegoText(
                            "搜索活动内商品",
                            color = lego_design_color_text_icon_black_5,
                            attribute = lego_design_label_02_400,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 8.dp)
                        )
                    }

                }
            }

            if (userMessage.isNotEmpty()) {
                LegoText(
                    "搜索",
                    attribute = lego_design_label_03_400,
                    modifier = Modifier
                        .clickableNoInteraction {
                            closeKeyBord.value = true
                            shopAroundSearchViewModel.refreshData()
                        }
                        .padding(start = lego_design_spacing_s)
                )
            }
        }

        LaunchedEffect(closeKeyBord.value) {

            if (closeKeyBord.value) {
                closeKeyBord.value = false

                //键盘的隐藏显示
                focusManager.clearFocus(true)
                keyboardController?.hide()
            }
        }

    }


    //优惠券信息
    @Composable
    fun ShopAroundDetailSearchActivityCoupon(shopAroundSearchViewModel: ShopAroundSearchViewModel = viewModel()) {
        val conditionActivityTopEntity = shopAroundSearchViewModel.conditionActivityTopEntity
        conditionActivityTopEntity?.endDate = "2025-04-28 23:59:59"
        //倒计时专用
        val nowCount = remember {
            shopAroundSearchViewModel.nowCount
        }

        val endDate = remember {
            mutableStateOf("")
        }

        val countTimeColor = remember {
            mutableStateOf(false)
        }


        Box(
            modifier = Modifier
                .heightIn(min = 58.dp)
                .padding(start = lego_design_spacing_s, end = lego_design_spacing_s)
                .clickableNoInteraction {
                    CommonBottomSheetForComposeDialog().open(supportFragmentManager) {
                        ShopAroundCouponView(conditionActivityEntity = conditionActivityEntity, stationCode = stationCode)
                    }
                },
            contentAlignment = Alignment.BottomStart
        ) {

            //背景
            Image(
                painter = painterResource(R.drawable.shop_around_detail_discounts_bg),
                "",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                contentScale = ContentScale.FillWidth
            )

            Row(
                modifier = Modifier
                    .padding(top = lego_design_spacing_s)
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .border(1.dp, color = Color(0xffF3CCCC), shape = RoundedCornerShape(8.dp))
                    .padding(
                        start = lego_design_spacing_m,
                        end = lego_design_spacing_m,
                        top = lego_design_spacing_xs,
                        bottom = lego_design_spacing_xs
                    )
            ) {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 58.dp), verticalArrangement = Arrangement.Center
                ) {

                    Box(modifier = Modifier, contentAlignment = Alignment.TopStart) {
                        Text(
                            text = conditionActivityTopEntity?.activityName ?: "",
                            fontSize = 14.sp
                        )
                    }


                    //日期
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        LegoText(
                            endDate.value,
                            attribute = lego_design_label_03_400,
                            color = if (countTimeColor.value) {
                                lego_design_color_text_icon_error
                            } else {
                                Color(0x66000000)
                            }
                        )

                        Icon(
                            imageVector = Lego.Default.ChevronRight(),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(start = lego_design_spacing_xxs)
                                .size(12.dp),
                            tint = lego_design_color_text_icon_black_4
                        )
                    }
                }
            }
        }


        LaunchedEffect(nowCount.value) {
            Log.d("nowCount", "nowCount.value=" + nowCount.value)
            val endTime = conditionActivityTopEntity?.endDate
            val systemTimestamp = System.currentTimeMillis() +
                            Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withLocale(Locale.CHINA)
            // 将字符串解析为 LocalDateTime 对象
            val localDateTime = LocalDateTime.parse(endTime, formatter)
            // 设置时区为中国上海（东八区）
            val zoneId = ZoneId.of("Asia/Shanghai")
            // 将 LocalDateTime 转换为 ZonedDateTime
            val zonedDateTime = localDateTime.atZone(zoneId)
            // 获取时间戳（以毫秒为单位）
            val endTimestamp = zonedDateTime.toInstant().toEpochMilli()
            val showTime = CountdownUtils.formatCountdownText(endTimestamp - systemTimestamp)
            Log.d("nowCount", "nowCount=$showTime")
            if (showTime == "剩余时间较长" || showTime == "已过期") {
                val originStartData = conditionActivityTopEntity?.startDate
                val originEndDate = conditionActivityTopEntity?.endDate
                endDate.value = "$originStartData~$originEndDate"
                countTimeColor.value = false
            } else {
                shopAroundSearchViewModel.startGlobalTimer()
                countTimeColor.value = true
                endDate.value = showTime + "结束"
            }
        }
    }

    /**
     * 上拉加载下拉刷新控件
     */
    @Composable
    fun LazyColumnForUltraSwipe(shopAroundSearchViewModel: ShopAroundSearchViewModel = viewModel()) {
        val refreshLayoutState = rememberUltraSwipeRefreshState()
        val isListCanLoadMore by remember { shopAroundSearchViewModel.isListCanLoadMore }
        val shopAroundLists = remember {
            shopAroundSearchViewModel.listData
        }

        val hasRequestData = remember {
            shopAroundSearchViewModel.hasRequestData
        }

        val isShowWaitDialog = remember { shopAroundSearchViewModel.isShowWaitDialog }

        if (shopAroundLists.size <= 0) {
            if (hasRequestData.value) {
                ShopAroundNoData(modifier = Modifier.background(Color.White))
            } else {
                LegoSkeleton(
                    modifier = Modifier
                        .fillMaxSize()
                )
            }
        } else {
            UltraSwipeRefresh(
                state = refreshLayoutState,
                onRefresh = {
                    isShowWaitDialog.value = true
                    shopAroundSearchViewModel.refreshData()
                },
                onLoadMore = {
                    shopAroundSearchViewModel.loadMoreData()
                },
                headerIndicator = { SisypheRefreshComponent() },
                footerIndicator = { SisypheRefreshComponent() },
                headerScrollMode = NestedScrollMode.Translate,
                footerScrollMode = NestedScrollMode.Translate,
                refreshEnabled = true,
                loadMoreEnabled = isListCanLoadMore,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = lego_design_spacing_s)
            ) {
                if (shopAroundLists.isNotEmpty()) {
                    LazyColumn {
                        items(shopAroundLists) {
                            ShopAroundHeavyRecommendItem(it)
                        }

                        if (!isListCanLoadMore) {
                            item {
                                ShopAroundItTheEnd()
                            }
                        }

                    }
                }
                refreshLayoutState.isRefreshing = isShowWaitDialog.value
            }
        }


        //刷新完成数据监听
        LaunchedEffect(
            key1 = shopAroundSearchViewModel.inRefreshing.value,
            key2 = shopAroundSearchViewModel.isListCanLoadMore.value
        ) {
            snapshotFlow {
                Pair(
                    shopAroundSearchViewModel.inRefreshing.value,
                    shopAroundSearchViewModel.isListCanLoadMore.value,
                )
            }.distinctUntilChanged().collect {
                if (!it.first) {
                    refreshLayoutState.isRefreshing = false
                }

                if (!it.second) {
                    refreshLayoutState.isLoading = false
                }
            }
        }

        //刷新完成数据监听
        LaunchedEffect(
            shopAroundSearchViewModel.searchTitle.value,
        ) {
            if (shopAroundSearchViewModel.searchTitle.value == "") {
                shopAroundSearchViewModel.refreshData()
            }
        }

        //下拉刷新
        LaunchedEffect(refreshLayoutState.isRefreshing) {
            if (refreshLayoutState.isRefreshing) {
                shopAroundSearchViewModel.inRefreshing.value = true
            }
        }

        //上拉加载
        LaunchedEffect(refreshLayoutState.isLoading) {
            if (refreshLayoutState.isLoading) {
                shopAroundSearchViewModel.inLoadMore.value = true
            }
        }

        /**
         * 监听最新 ，销量，价格变化
         */
        LaunchedEffect(
            key1 = shopAroundSearchViewModel.nowChooseTabIndex.value,
            key2 = shopAroundSearchViewModel.nowChooseTabSortData.value
        ) {
            snapshotFlow {
                Pair(
                    shopAroundSearchViewModel.nowChooseTabIndex.value,
                    shopAroundSearchViewModel.nowChooseTabSortData.value
                )
            }.distinctUntilChanged().collect {
                when (it.first) {
                    0, 1 -> {
                        if (it.first == 0) {
                            //最新
                            shopAroundSearchViewModel.orderField.value = "LATEST"
                            shopAroundSearchViewModel.orderDirection.value = "DESC"

                        } else {
                            //销量
                            shopAroundSearchViewModel.orderField.value = "TOTAL_SOLD_VOLUME"
                            shopAroundSearchViewModel.orderDirection.value = "DESC"
                        }
                        shopAroundSearchViewModel.refreshData()
                    }

                    2 -> {
                        //0 升序 1 倒序 2 默认
                        when (it.second) {
                            0 -> {
                                shopAroundSearchViewModel.orderField.value = "PRICE"
                                shopAroundSearchViewModel.orderDirection.value = "ASC"
                            }

                            1 -> {
                                shopAroundSearchViewModel.orderField.value = "PRICE"
                                shopAroundSearchViewModel.orderDirection.value = "DESC"

                            }

                            else -> {
                                shopAroundSearchViewModel.orderField.value = "PRICE"
                                shopAroundSearchViewModel.orderDirection.value = "ASC"
                            }
                        }
                        shopAroundSearchViewModel.refreshData()
                    }

                    else -> {
                        //-1 不去刷新数据
                    }
                }
            }
        }
    }

    /**
     * 重磅推荐详情
     */
    @Composable
    fun ShopAroundHeavyRecommendItem(shopAroundEntity: ShopAroundResponse.LocalShopAroundEntity) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = lego_design_spacing_s)
                .background(color = Color.White, shape = RoundedCornerShape(12.dp))

        ) {

            ShopAroundHeavyRecommendDetailHead(
                shopAroundEntity,
                stationCode = stationCode,
                4
            )

            val marketingActivityList = shopAroundEntity.marketingActivityList
            if (marketingActivityList.size > 0) {
                //商品活动
                Row(modifier = Modifier.padding(top = lego_design_spacing_s), verticalAlignment = Alignment.CenterVertically) {
                    LegoText("商品活动", modifier = Modifier.weight(1f), attribute = lego_design_label_03_400)
                    LegoText("更多活动", attribute = lego_design_label_05_400)
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.lib_account_ic_go_black),
                        contentDescription = "前进",
                        tint = Color.DarkGray,
                        modifier = Modifier
                            .size(10.dp)
                            .align(Alignment.CenterVertically)
                    )
                }


                //活动列表
                Column {
                    marketingActivityList.forEach {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = lego_design_spacing_xs)
                                .border(
                                    1.dp, color = Color(0xffF3CCCC),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(
                                    start = lego_design_spacing_s,
                                    end = lego_design_spacing_s,
                                    top = lego_design_spacing_xs,
                                    bottom = lego_design_spacing_xs
                                ),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            LegoText(it, attribute = lego_design_title_05_500)
                        }
                    }
                }
            }
        }
    }


    @Composable
    @Preview
    fun ShopAroundDetailSearchActivityPreview() {
        ShopAroundDetailSearchActivityCompose()
    }

}