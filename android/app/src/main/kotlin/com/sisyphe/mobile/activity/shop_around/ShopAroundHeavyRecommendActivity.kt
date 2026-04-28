package com.sisyphe.mobile.activity.shop_around

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.setNavigatorBarColor
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.viewTrack
import com.sisyphe.gaea.pojo.request.ShopAroundRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.view.HorizontalPagerItem
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundTabBar
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundTopBar
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundHeavyRecommendViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 重磅推荐/独家专享/主推商品
 */

@Route(path = Router.ActivityScope.shopAroundHeavyRecommendActivity, name = "重磅推荐")
@AndroidEntryPoint
class ShopAroundHeavyRecommendActivity : AppCompatActivity() {

    /**
     * 0 重磅推荐
     * 1 独家专享
     * 2 主推商品
     */
    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM)
    @JvmField
    var comeFrom = 0

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE)
    @JvmField
    var stationCode = ""

    private val shopAroundHeavyRecommendViewModel: ShopAroundHeavyRecommendViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusBarDarkModeFullScreen()
        setStatusBarColor(android.R.color.transparent)
        setNavigatorBarColor(R.color.color_f5f5f5)
        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)

        when (comeFrom) {
            0 -> {
                viewTrack {
                    buildJsonObject {
                        put("Page", "逛店重磅推荐页")
                    }
                }
            }
            1 -> {
                viewTrack {
                    buildJsonObject {
                        put("Page", "逛店独家专享页")
                    }
                }
            }
            else -> {
                viewTrack {
                    buildJsonObject {
                        put("Page", "逛店主推商品页")
                    }
                }
            }
        }

        setContent {
            ShopAroundHeavyRecommendCompose()
        }
    }


    @Composable
    fun ShopAroundHeavyRecommendCompose(
        shopAroundHeavyRecommendViewModel: ShopAroundHeavyRecommendViewModel = viewModel()
    ) {
        shopAroundHeavyRecommendViewModel.stationCode = stationCode
        shopAroundHeavyRecommendViewModel.sourceFrom = comeFrom
        shopAroundHeavyRecommendViewModel.doGetHeavyRecommendPageListTag.observeAsState()
        shopAroundHeavyRecommendViewModel.doGetMainPromotedPageListTag.observeAsState()
        shopAroundHeavyRecommendViewModel.doGetExclusiveRecommendPageListTag.observeAsState()
        shopAroundHeavyRecommendViewModel.doMainPromotedCategoryTabTag.observeAsState()
        shopAroundHeavyRecommendViewModel.doExclusiveRecommendCategoryTabTag.observeAsState()

        //tabBar标题栏数据
        val pagerState = rememberPagerState(initialPage = 0) {
            if (comeFrom == 1) {
                3
            } else {
                2
            }
        }

        shopAroundHeavyRecommendViewModel.stationCode = stationCode

        Box {

            AccompanistBlur()


            Column(modifier = Modifier.padding(top = 44.dp)) {
                //TabBar
                ShopAroundTopBar(
                    title =
                    when (comeFrom) {
                        0 -> {
                            "重磅推荐"
                        }

                        1 -> {
                            "独家专享"
                        }

                        else -> {
                            "主推商品"
                        }
                    }
                ) {
                    finish()
                }

                Column(
                    modifier = Modifier
                ) {

                    if (comeFrom == 0) {
                        HorizontalPagerItem(pageCount = 0, comeFrom = comeFrom, fragmentManager = supportFragmentManager)
                    } else {

                        TabTopArea()

                        HorizontalPager(
                            state = pagerState,
                            userScrollEnabled = true,
                            //预加载数量
                            beyondViewportPageCount = 3,
                            modifier = Modifier
                                .fillMaxSize(),
                        ) { pageCount ->
                            HorizontalPagerItem(
                                pageCount = pageCount,
                                comeFrom = comeFrom,
                                fragmentManager = supportFragmentManager
                            )
                        }
                    }
                }
            }
        }

        LaunchedEffect(shopAroundHeavyRecommendViewModel.nowChooseTabBarIndex.intValue) {
            snapshotFlow { shopAroundHeavyRecommendViewModel.nowChooseTabBarIndex.intValue }.distinctUntilChanged()
                .collectLatest {
                    pagerState.scrollToPage(it)
                }
        }

        // 监听滚动结束
        LaunchedEffect(pagerState.isScrollInProgress) {
            if (!pagerState.isScrollInProgress) {
                snapshotFlow { pagerState.currentPage }.distinctUntilChanged()
                    .collectLatest {
                        // 滚动结束时的回调
                        shopAroundHeavyRecommendViewModel.nowChooseTabBarIndex.intValue = pagerState.currentPage
                    }
            }
        }


        /**
         * 首次进入，请求数据
         * 重磅推荐请求列表数据，其他请求副标题数据
         */
        LaunchedEffect(Unit) {
            when (comeFrom) {
                //重磅推荐
                0 -> {
                    shopAroundHeavyRecommendViewModel.doGetHeavyRecommendPageListForCompose(
                        tracker = "0",
                        ShopAroundRequest(stationCode = stationCode)
                    )
                }

            }
        }

        //监听顶部tabBar变化
        LaunchedEffect(pagerState.currentPage) {
            shopAroundHeavyRecommendViewModel.currentHorizontalNum = pagerState.currentPage
        }
    }

    @Composable
    fun AccompanistBlur() {
        Image(
            painter = painterResource(R.mipmap.shop_around_gs_bg), "页面高斯背景",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
    }

    @Composable
    fun TabTopArea(shopAroundHeavyRecommendViewModel: ShopAroundHeavyRecommendViewModel = viewModel()) {
        val chooseIndex = remember { shopAroundHeavyRecommendViewModel.nowChooseTabBarIndex }

        val tabBarList =
            if (comeFrom == 1) {
                mutableListOf("全部", "推石定制", "独家渠道")
            } else {
                mutableListOf("新品上架", "门店畅销")
            }

        ShopAroundTabBar(
            chooseIndex = chooseIndex,
            tabBarList = tabBarList,
            itemClick = {
                chooseIndex.intValue = it
            }
        )
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: ShopAroundCollectEvent) {
        shopAroundHeavyRecommendViewModel.setShopAroundCollectEvent(event)
    }


    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

}