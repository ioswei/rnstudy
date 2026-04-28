package com.sisyphe.mobile.activity.shop_around

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.king.ultraswiperefresh.NestedScrollMode
import com.king.ultraswiperefresh.UltraSwipeRefresh
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
import com.lego.LegoSkeleton
import com.lego.LegoTabBar
import com.lego.TabBarType
import com.lego.basic.LegoImage
import com.lego.design.lego_design_spacing_s
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.setNavigatorBarColor
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.viewTrack
import com.sisyphe.gaea.pojo.request.ShopAroundHomeRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundDetailGoodsActivityItem
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundItTheEnd
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundTopBar
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundDiscountsViewModel
import com.sisyphe.mobile.view.SisypheRefreshComponent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 本店优惠
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.shopAroundDiscountsActivity, name = "本店优惠")
class ShopAroundDiscountsActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE)
    @JvmField
    var stationCode = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)
        setNavigatorBarColor(R.color.color_f5f5f5)
        ARouter.getInstance().inject(this)

        viewTrack {
            buildJsonObject {
                put("Page", "逛店本店优惠")
            }
        }
        setContent {
            ShopAroundDiscountsCompose()
        }
    }


    @Composable
    fun ShopAroundDiscountsCompose(shopAroundDiscountsViewModel: ShopAroundDiscountsViewModel = viewModel()) {

        shopAroundDiscountsViewModel.getToreMarketingCategoryListTag.observeAsState()
        shopAroundDiscountsViewModel.getStoreActivityPageTag.observeAsState()
        shopAroundDiscountsViewModel.getRechargeDiscountTag.observeAsState()

        shopAroundDiscountsViewModel.stationCode = stationCode

        val nowChooseTabIndexData = remember {
            shopAroundDiscountsViewModel.nowChooseTabIndexData
        }

        val imageUrl = remember {
            shopAroundDiscountsViewModel.imageUrl
        }

        Column(
            modifier = Modifier
                .background(Color.White)
                .fillMaxWidth()
                .padding(top = 44.dp)
        ) {

            ShopAroundTopBar(title = "本店优惠", isBlackTheme = true) {
                finish()
            }

            val tabBarList = remember {
                shopAroundDiscountsViewModel.tabBarList
            }

            val nowChooseCategoryCode = remember {
                shopAroundDiscountsViewModel.nowChooseCategoryCode
            }

            if (nowChooseTabIndexData.value == -1) {
                LegoSkeleton(
                    modifier = Modifier
                        .fillMaxSize()
                )
            } else {
                Column(
                    modifier = Modifier.padding(
                        start = lego_design_spacing_s,
                        end = lego_design_spacing_s
                    )
                ) {
                    LegoTabBar(
                        chooseIndex = nowChooseTabIndexData,
                        tabBarList = tabBarList,
                        tabBarType = TabBarType.LEVEL_TAG,
                        startPadding = 0.dp,
                        tagPaddingValues = PaddingValues(8.dp, 4.dp, 8.dp, 4.dp),
                        itemClick = { position ->

                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店本店优惠")
                                    put("Component", "逛店本店优惠—分类栏")
                                    put("SortNo", "${position + 1}")
                                    put("EntityName", tabBarList[position])
                                }
                            }

                            nowChooseTabIndexData.value = position
                            nowChooseCategoryCode.value =
                                shopAroundDiscountsViewModel.tabBarOriginList[position].marketingCategory ?: ""
                        }
                    )

                    if (nowChooseCategoryCode.value == "RECHARGE_DISCOUNT") {
                        //请求充值优惠
                        shopAroundDiscountsViewModel.getRechargeDiscountForCompose(
                            ShopAroundHomeRequest(stationCode = shopAroundDiscountsViewModel.stationCode)
                        )
                        //充值优惠显示图片
                        if (imageUrl.value.isBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(R.mipmap.ic_media_control_placeholder), "",
                                    modifier = Modifier.size(120.dp),
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                            ) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = lego_design_spacing_s)
                                    ) {
                                        AsyncImage(
                                            model = imageUrl.value,
                                            contentDescription = "网络图片",
                                            modifier = Modifier
                                                .fillMaxWidth(),
                                            contentScale = ContentScale.FillWidth,
                                            placeholder = painterResource(R.drawable.lib_framework_card_pld), // 加载中显示的图片
                                            error = painterResource(R.drawable.lib_framework_card_pld)            // 加载失败显示的图片
                                        )
                                    }
                                }
                            }
                        }

                    } else {
                        if (nowChooseCategoryCode.value.isNotBlank()) {
                            LazyColumnForUltraSwipe()
                        }
                    }
                }
            }

        }

        //请求顶部tabbar
        LaunchedEffect(Unit) {
            shopAroundDiscountsViewModel.getToreMarketingCategoryListForCompose(ShopAroundHomeRequest(stationCode = stationCode))
            shopAroundDiscountsViewModel.startGlobalTimer()
        }

        //请求列表数据
        LaunchedEffect(nowChooseTabIndexData.value) {
            if (nowChooseTabIndexData.value != -1 && shopAroundDiscountsViewModel.nowChooseCategoryCode.value != "RECHARGE_DISCOUNT" && shopAroundDiscountsViewModel.nowChooseCategoryCode.value.isNotBlank()) {
                shopAroundDiscountsViewModel.refreshData()
            }
        }
    }


    /**
     * 上拉加载下拉刷新控件
     */
    @Composable
    fun LazyColumnForUltraSwipe(shopAroundDiscountsViewModel: ShopAroundDiscountsViewModel = viewModel()) {
        val refreshLayoutState = rememberUltraSwipeRefreshState()
        val isListCanLoadMore by remember { shopAroundDiscountsViewModel.isListCanLoadMore }
        val shopAroundLists = remember { shopAroundDiscountsViewModel.listData }
        val isShowWaitDialog = remember { shopAroundDiscountsViewModel.isShowWaitDialog }
        if (shopAroundLists.size <= 0) {
            LegoSkeleton(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 0.dp, end = 0.dp)
            )
        } else {
            UltraSwipeRefresh(
                state = refreshLayoutState,
                onRefresh = {
                    isShowWaitDialog.value = true
                    shopAroundDiscountsViewModel.refreshData()
                },
                onLoadMore = {
                    shopAroundDiscountsViewModel.loadMoreData()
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
                    LazyColumn(modifier = Modifier.fillMaxSize()) {

                        itemsIndexed(shopAroundLists) { index, item ->
                            ShopAroundDetailGoodsActivityItem(
                                item,
                                stationCode = stationCode,
                                supportFragmentManager,
                                isFromType = 1,
                                isShowCommodityCoverage = shopAroundDiscountsViewModel.nowChooseCategoryCode.value != "CAFE",
                                sortNo = index

                            )
                        }
                        if (!isListCanLoadMore) {
                            item {
                                ShopAroundItTheEnd()
                            }

                        }
                    }
                }
            }
            refreshLayoutState.isRefreshing = isShowWaitDialog.value
        }


        //刷新完成数据监听
        LaunchedEffect(
            key1 = shopAroundDiscountsViewModel.inRefreshing.value,
            key2 = shopAroundDiscountsViewModel.isListCanLoadMore.value
        ) {
            snapshotFlow {
                Pair(
                    shopAroundDiscountsViewModel.inRefreshing.value,
                    shopAroundDiscountsViewModel.isListCanLoadMore.value,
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

        //下拉刷新
        LaunchedEffect(refreshLayoutState.isRefreshing) {
            if (refreshLayoutState.isRefreshing) {
                shopAroundDiscountsViewModel.inRefreshing.value = true
            }
        }

        //上拉加载
        LaunchedEffect(refreshLayoutState.isLoading) {
            if (refreshLayoutState.isLoading) {
                shopAroundDiscountsViewModel.inLoadMore.value = true
            }
        }

        /**
         * 监听最新 ，销量，价格变化
         */
        LaunchedEffect(shopAroundDiscountsViewModel.nowChooseTabIndex.value) {

            when (shopAroundDiscountsViewModel.nowChooseTabIndex.value) {
                0 -> {
                    //最新
                    shopAroundDiscountsViewModel.orderFieldData.value = "LATEST"
                    shopAroundDiscountsViewModel.orderDirectionData.value = "ASC"
                }

                1 -> {
                    //销量
                    shopAroundDiscountsViewModel.orderFieldData.value = "TOTAL_SOLD_VOLUME"
                    shopAroundDiscountsViewModel.orderDirectionData.value = "ASC"
                }

                2 -> {
                    //价格升序
                    shopAroundDiscountsViewModel.orderFieldData.value = "PRICE"
                    shopAroundDiscountsViewModel.orderDirectionData.value = "ASC"
                }

                else -> {
                    //价格降序
                    shopAroundDiscountsViewModel.orderFieldData.value = "PRICE"
                    shopAroundDiscountsViewModel.orderDirectionData.value = "DESC"
                }
            }

            if (shopAroundDiscountsViewModel.nowChooseCategoryCode.value != "RECHARGE_DISCOUNT" && shopAroundDiscountsViewModel.nowChooseCategoryCode.value.isNotBlank()) {
                shopAroundDiscountsViewModel.refreshData()
            }
        }

    }


    @Preview
    @Composable
    fun ShopAroundDiscountsPreview() {
        ShopAroundDiscountsCompose()
    }

}