package com.sisyphe.mobile.activity.shop_around

import ShopAroundRecommendationItem
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.lego_design_label_02_400
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.setNavigatorBarColor
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.dialog.WaitDialogForCompose
import com.sisyphe.framework.viewTrack
import com.sisyphe.gaea.pojo.request.ShopAroundRecommendRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.view.AiBottomSheetCompose
import com.sisyphe.mobile.activity.shop_around.view.AiRecommendationSetting
import com.sisyphe.mobile.activity.shop_around.view.LazyLoadingAnim
import com.sisyphe.mobile.activity.shop_around.view.LazyLoadingStackUp
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundAiRecommendationTopBarView
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundNoData
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundTabBar
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundAiRecommendationViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * ai 推荐
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.shopAroundAiRecommendationActivity, name = "Ai荐书")
class ShopAroundAiRecommendationActivity : AppCompatActivity() {


    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE)
    @JvmField
    var stationCode = ""

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_IS_NEED_SHOW_SETTING_PAGE)
    @JvmField
    var isShowSettingPage = false


    private val shopAroundAiRecommendationViewModel: ShopAroundAiRecommendationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)
        setNavigatorBarColor(R.color.color_f5f5f5)
        ARouter.getInstance().inject(this)

        shopAroundAiRecommendationViewModel.isShowSettingPage = isShowSettingPage
        shopAroundAiRecommendationViewModel.stationCode = stationCode

        viewTrack {
            buildJsonObject {
                put("Page", "逛店模式主页")
                put("Component", "AI荐书主页")
            }
        }

        setContent {
            AiRecommendationContent()
        }
    }


    @Composable
    fun AiRecommendationContent(shopAroundAiRecommendationViewModel: ShopAroundAiRecommendationViewModel = viewModel()) {
        shopAroundAiRecommendationViewModel.getBookRecommendTag.observeAsState()

        val composition by rememberLottieComposition(LottieCompositionSpec.Asset("AI_bg.json"))
        val composition2 by rememberLottieComposition(LottieCompositionSpec.Asset("AI_ball.json"))

        //是否显示设置
        val isShowSetting = remember {
            shopAroundAiRecommendationViewModel.isShowSetting
        }

        val isShowWaitDialog = remember {
            shopAroundAiRecommendationViewModel.isShowWaitDialog
        }

        //是否显示黑色主题（状态栏是黑色的，标题也是黑色的）
        val isBlackTheme = remember {
            shopAroundAiRecommendationViewModel.isBlackTheme
        }

        //是否显示瀑布流动画
        val isShowTransitionLottieAnim = remember {
            shopAroundAiRecommendationViewModel.isShowTransitionLottieAnim
        }

        //是否显示真个转场动画
        val isShowWholeTransitionAnim = remember {
            shopAroundAiRecommendationViewModel.isShowWholeTransitionAnim
        }


        //是否显示真个转场动画
        val isShowCardScrollAnim = remember {
            shopAroundAiRecommendationViewModel.isShowCardScrollAnim
        }

        //精选新书
        val curatedRecommendList = remember {
            shopAroundAiRecommendationViewModel.curatedRecommendList
        }

        //儿童精选
        val childrenRecommendList = remember {
            shopAroundAiRecommendationViewModel.childrenRecommendList
        }

        //是否已经请求过数据
        val hasRequestData = remember {
            shopAroundAiRecommendationViewModel.hasRequestData
        }

        val isShowTabBar = remember {
            shopAroundAiRecommendationViewModel.isShowTabBar
        }

        val isRefreshData = remember {
            shopAroundAiRecommendationViewModel.isRefreshData
        }

        val chooseIndex = remember { shopAroundAiRecommendationViewModel.nowChooseTabBarIndex }

        Box(modifier = Modifier.fillMaxSize()) {

            Image(
                painter = painterResource(R.mipmap.shop_around_gs_bg), "页面高斯背景",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )

            val coroutineScope = rememberCoroutineScope()

            Box(modifier = Modifier.padding(top = 88.dp)) {
                Column {
                    if (curatedRecommendList.size > 0 || childrenRecommendList.size > 0) {

                        val pagerState = if (childrenRecommendList.size > 0 && curatedRecommendList.size > 0) {
                            rememberPagerState(initialPage = 0) { 2 }
                        } else {
                            rememberPagerState(initialPage = 0) { 1 }
                        }


                        val tabBarList = if (childrenRecommendList.size > 0 && curatedRecommendList.size > 0) {
                            mutableListOf("精选推荐", "少儿推荐")
                        } else if (childrenRecommendList.size > 0) {
                            mutableListOf("少儿推荐")
                        } else {
                            mutableListOf("精选推荐")
                        }

                        if (tabBarList.size > 1) {
                            ShopAroundTabBar(
                                chooseIndex = chooseIndex,
                                tabBarList = tabBarList,
                                itemClick = {
                                    chooseIndex.intValue = it
                                    coroutineScope.launch {
                                        pagerState.scrollToPage(chooseIndex.value)
                                    }
                                }
                            )
                        }


                        if (!isShowWholeTransitionAnim.value) {
                            if (curatedRecommendList.size > 0 && childrenRecommendList.size > 0) {
                                //在显示动画的时候不显示左右滑卡片
                                if (!isShowCardScrollAnim.value) {
                                    HorizontalPager(
                                        state = pagerState,
                                        userScrollEnabled = false,
                                        beyondViewportPageCount = 1,
                                        modifier = Modifier
                                            .fillMaxSize(),
                                    ) { pageCount ->
                                        val list = if (pageCount == 0) {

                                            if (curatedRecommendList.size > 0) {
                                                curatedRecommendList
                                            } else {
                                                childrenRecommendList
                                            }
                                        } else {
                                            childrenRecommendList
                                        }
                                        ShopAroundRecommendationItem(
                                            list, stationCode,
                                            rcmndType = if (pageCount == 0) {
                                                if (curatedRecommendList.size > 0) {
                                                    "CURATED"
                                                } else {
                                                    "CHILDREN"
                                                }
                                            } else {
                                                "CHILDREN"
                                            }
                                        )
                                    }
                                }
                            } else {
                                if (curatedRecommendList.size > 0) {
                                    ShopAroundRecommendationItem(curatedRecommendList, stationCode, rcmndType = "CURATED")
                                } else {
                                    ShopAroundRecommendationItem(childrenRecommendList, stationCode, rcmndType = "CHILDREN")
                                }
                            }
                        }

                        LaunchedEffect(isRefreshData.value) {
                            if (isRefreshData.value) {
                                pagerState.scrollToPage(0)
                                isRefreshData.value = false
                            }
                        }

                    } else {
                        //暂无内容
                        if (hasRequestData.value && !isShowTransitionLottieAnim.value) {
                            val context = LocalContext.current
                            isBlackTheme.value = true
                            statusBarLightModeFullScreen()
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(color = Color.White)
                            ) {
                                ShopAroundNoData(modifier = Modifier.fillMaxSize())
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 32.dp)
                                        .clickableNoInteraction {
                                            if (LoginJumpUtils.isLoginJump(context, true)) {
                                                ARouter
                                                    .getInstance()
                                                    .build(Router.ActivityScope.myFavoritesList)
                                                    .withString(
                                                        CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE,
                                                        Cache.userInfo?.userCode
                                                    )
                                                    .withInt(CommonConstant.BundleKey.SET_CURRENT_ITEM_INDEX, 0)
                                                    .navigation()
                                            }
                                        },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = ImageVector.vectorResource(R.drawable.lib_read_ic_collection_unsel),
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier
                                            .padding(end = 4.dp)
                                            .size(16.dp)
                                    )
                                    LegoText("我的收藏", attribute = lego_design_label_02_400, color = Color.Black)
                                }
                            }
                        }
                    }
                }
            }

            //Lottie加载框
            if (isShowWholeTransitionAnim.value) {
                isShowTabBar.value = false
                if (isShowCardScrollAnim.value) {
                    isShowTabBar.value = true
                    LazyLoadingStackUp()
                }
                if (isShowTransitionLottieAnim.value) {
                    LazyLoadingAnim(composition, composition2)
                }
            }

            //标题
            Box(
                modifier = Modifier
                    .background(
                        color = if (curatedRecommendList.size == 0 && childrenRecommendList.size == 0 && hasRequestData.value && !isShowTransitionLottieAnim.value) {
                            //暂无数据
                            Color.White
                        } else {
                            Color(0xCC363837)
                        }
                    )
                    .padding(top = 44.dp)
            ) {
                ShopAroundAiRecommendationTopBarView("Ai荐书", isBlackTheme, clickLeft = {
                    finish()
                })
            }

            //底部弹出层
            AiBottomSheetCompose(isShowSetting) {
                AiRecommendationSetting {
                    if (childrenRecommendList.size == 0 && curatedRecommendList.size == 0) {
                        finish()
                    }
                }
            }

            if (isShowWaitDialog.value) {
                WaitDialogForCompose()
            }

        }

        LaunchedEffect(Unit) {
            if (isShowSettingPage) {
                isShowSetting.value = true
            } else {
                shopAroundAiRecommendationViewModel.startShowAnim()
                shopAroundAiRecommendationViewModel.getBookRecommendForCompose(ShopAroundRecommendRequest(stationCode))
            }
        }

        //如果首次进入且没有保存过标签，则关闭页面
        LaunchedEffect(isShowSetting.value) {
            if (!isShowSetting.value && shopAroundAiRecommendationViewModel.hasRequestBookTag.value && isShowSettingPage) {
                if (childrenRecommendList.size == 0 && curatedRecommendList.size == 0 && !shopAroundAiRecommendationViewModel.isSavaTagData.value) {
                    finish()
                }
            }
        }
    }

}