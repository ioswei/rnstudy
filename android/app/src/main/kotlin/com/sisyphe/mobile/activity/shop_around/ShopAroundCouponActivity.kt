package com.sisyphe.mobile.activity.shop_around

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.king.ultraswiperefresh.NestedScrollMode
import com.king.ultraswiperefresh.UltraSwipeRefresh
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
import com.lego.LegoSkeleton
import com.lego.design.lego_design_spacing_s
import com.sisyphe.framework.setNavigatorBarColor
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.gaea.pojo.request.ShopAroundDiscountRequest
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.CouponActivityEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundDetailGoodsCouponItem
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundItTheEnd
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundNoData
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundTopBar
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundCouponViewModel
import com.sisyphe.mobile.view.SisypheRefreshComponent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * 优惠券
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.storeAroundCouponActivity, name = "优惠券")
class ShopAroundCouponActivity : AppCompatActivity() {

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
            ShopAroundCouponMainCompose()
        }
    }

    @Composable
    fun ShopAroundCouponMainCompose(shopAroundCouponViewModel: ShopAroundCouponViewModel = viewModel()) {
        shopAroundCouponViewModel.stationCode = stationCode
        shopAroundCouponViewModel.getStoreAvailableCouponPagTag.observeAsState()
        shopAroundCouponViewModel.startGlobalTimer()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(top = 44.dp),
        ) {
            Column {
                ShopAroundTopBar(
                    title = "优惠券",
                    isBlackTheme = true
                ) {
                    finish()
                }

                LazyColumnForUltraSwipe()
            }
        }

        LaunchedEffect(Unit) {
            shopAroundCouponViewModel.getStoreAvailableCouponPagForCompose(ShopAroundDiscountRequest(stationCode = stationCode))
        }
    }

    /**
     * 上拉加载下拉刷新控件
     */
    @Composable
    fun LazyColumnForUltraSwipe(shopAroundCouponViewModel: ShopAroundCouponViewModel = viewModel()) {
        val refreshLayoutState = rememberUltraSwipeRefreshState()
        val isListCanLoadMore by remember { shopAroundCouponViewModel.isListCanLoadMore }

        val shopAroundLists = remember {
            shopAroundCouponViewModel.listData
        }

        val hasGetData = remember {
            shopAroundCouponViewModel.hasGetData
        }


        if (shopAroundLists.size <= 0 && !hasGetData.value) {
            LegoSkeleton(
                modifier = Modifier
                    .fillMaxSize()
            )
        } else {
            UltraSwipeRefresh(
                state = refreshLayoutState,
                onRefresh = {
                    shopAroundCouponViewModel.refreshData()
                },
                onLoadMore = {
                    shopAroundCouponViewModel.loadMoreData()
                },
                headerIndicator = { SisypheRefreshComponent() },
                footerIndicator = { SisypheRefreshComponent() },
                headerScrollMode = NestedScrollMode.Translate,
                footerScrollMode = NestedScrollMode.Translate,
                refreshEnabled = true,
                loadMoreEnabled = isListCanLoadMore,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = lego_design_spacing_s, start = lego_design_spacing_s, end = lego_design_spacing_s)
            ) {
                if (shopAroundLists.isNotEmpty()) {
                    LazyColumn {
                        items(shopAroundLists) {
                            ShopAroundCouponItem(it)
                        }

                        if (!isListCanLoadMore) {
                            item {
                                ShopAroundItTheEnd()
                            }
                        }
                    }

                } else {
                    ShopAroundNoData(modifier = Modifier.fillMaxSize())
                }
            }
        }


        //刷新完成数据监听
        LaunchedEffect(
            key1 = shopAroundCouponViewModel.inRefreshing.value,
            key2 = shopAroundCouponViewModel.isListCanLoadMore.value
        ) {
            snapshotFlow {
                Pair(
                    shopAroundCouponViewModel.inRefreshing.value,
                    shopAroundCouponViewModel.isListCanLoadMore.value,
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
                shopAroundCouponViewModel.inRefreshing.value = true
            }
        }

        //上拉加载
        LaunchedEffect(refreshLayoutState.isLoading) {
            if (refreshLayoutState.isLoading) {
                shopAroundCouponViewModel.inLoadMore.value = true
            }
        }

    }


    @Composable
    fun ShopAroundCouponItem(couponActivityEntity: CouponActivityEntity) {
        ShopAroundDetailGoodsCouponItem(stationCode = stationCode, couponActivityEntity, supportFragmentManager)
    }
}


