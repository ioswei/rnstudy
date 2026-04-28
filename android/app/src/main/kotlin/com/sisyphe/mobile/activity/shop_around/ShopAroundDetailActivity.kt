package com.sisyphe.mobile.activity.shop_around

import android.os.Bundle
import android.util.Log
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.LegoTabBar
import com.lego.TabBarType
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_body_03_400
import com.lego.design.lego_design_color_background_brand_primary_6
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_04_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.setNavigatorBarColor
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.viewTrack
import com.sisyphe.gaea.pojo.request.ShopAroundDetailCollectRequest
import com.sisyphe.gaea.pojo.request.ShopAroundDetailQuery
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundDetailAiTranslate
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundDetailGoodsActivity
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundDetailGoodsCoupon
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundDetailHead
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundDetailRecommendItem
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundHeaderTabBarComponent
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundDetailViewModel
import com.sisyphe.mobile.commodity.CommodityMaterialLargeImageDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 新版逛店详情
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.storeAroundDetailActivity, name = "逛店详情")
class ShopAroundDetailActivity : AppCompatActivity() {


    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_SPU_CODE)
    @JvmField
    var spuCode = ""

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE)
    @JvmField
    var stationCode = ""


    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_DETAIL_FROM_PAGE)
    @JvmField
    var sourceFromName = ""

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_DETAIL_FROM_SOURCE_COMPONENT)
    @JvmField
    var sourceComponent = ""


    private val shopAroundDetailViewModel: ShopAroundDetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)
        setNavigatorBarColor(R.color.color_f5f5f5)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        viewTrack {
            buildJsonObject {
                put("Page", "逛店商品详情页")
                put("SourcePage", sourceFromName)
                put("SourceComponent", sourceComponent)
                put("stationCode", stationCode)
            }
        }

        onBackPressedDispatcher.addCallback(this) {
            if (shopAroundDetailViewModel.isShowBigImage.value) {
                shopAroundDetailViewModel.isShowBigImage.value = false
            } else {
                finish()
            }
        }

        setContent {
            ShopAroundMainDetailCompose()
        }
    }


    @Composable
    fun ShopAroundMainDetailCompose(
        shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel(),
        commodityMaterialViewModel: CommodityMaterialViewModel = viewModel()
    ) {
        shopAroundDetailViewModel.doProductDetailQueryTag.observeAsState()
        shopAroundDetailViewModel.getCollectFromStoreTag.observeAsState()
        shopAroundDetailViewModel.getCancelCollectFromStoreTag.observeAsState()
        shopAroundDetailViewModel.stationCode = stationCode

        val listState = rememberLazyListState()
        var isShowBigImage by remember { shopAroundDetailViewModel.isShowBigImage }
        val onLargeImageDialogVisible = remember {
            commodityMaterialViewModel.onLargeImageDialogVisible
        }

        val hasRequestData = remember {
            shopAroundDetailViewModel.hasRequestData
        }

        Box(
            modifier = Modifier
                .background(Color(0xffF7F7F7))
                .fillMaxSize()
        ) {

            if (hasRequestData.value) {
                //内容页面
                Column {

                    LazyColumn(
                        state = listState,
                    ) {

                        //用来监听滑动距离
                        item {
                            Box(
                                modifier = Modifier
                                    .height(0.1.dp)
                                    .fillMaxWidth()
                            )
                        }

                        item {
                            ShopAroundDetailHead()
                        }

                        item {
                            //店内位置
                            ShopAroundDetailInStoreLocation()
                        }

                        item {
                            //小西为你解读
                            ShopAroundDetailAiTranslate()
                        }

                        item {
                            //优惠
                            ShopAroundDetailActivity()
                        }

                        item {
                            //相关推荐
                            ShopAroundDetailRecommend()
                        }
                    }
                }
            } else {
                Image(
                    painter = painterResource(R.drawable.shop_around_detail_skeleton),
                    "", modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 88.dp)
                )
            }

            ShopAroundHeaderTabBarComponent(onNavigationClick = {
                finish()
            }) { isCollect ->
                EventBus.getDefault().post(ShopAroundCollectEvent(isCollect, spuCode))
                if (isCollect) {
                    //收藏
                    shopAroundDetailViewModel.getCollectFromStoreForCompose(
                        ShopAroundDetailCollectRequest(
                            stationCode = shopAroundDetailViewModel.stationCode,
                            spuCode = shopAroundDetailViewModel.localTopHeadData.value.spuCode.value
                        )
                    )
                } else {
                    shopAroundDetailViewModel.getCancelCollectFromStoreForCompose(
                        ShopAroundDetailCollectRequest(
                            stationCode = shopAroundDetailViewModel.stationCode,
                            spuCode = shopAroundDetailViewModel.localTopHeadData.value.spuCode.value
                        )
                    )
                }
            }

            AnimatedVisibility(
                visible = isShowBigImage,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                CommodityMaterialLargeImageDialogComponent(
                    commodityMaterialViewModel = commodityMaterialViewModel,
                )
            }
        }

        scrollListener(listState)

        LaunchedEffect(Unit) {
            shopAroundDetailViewModel.doProductDetailQueryForCompose(
                ShopAroundDetailQuery(
                    spuCode = spuCode,
                    stationCode = stationCode
                )
            )
        }

        LaunchedEffect(onLargeImageDialogVisible.value) {
            if (!onLargeImageDialogVisible.value) {
                isShowBigImage = false
            }

        }
    }


    @Composable
    fun scrollListener(
        listState: LazyListState,
        shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel(),
    ) {

        LaunchedEffect(listState.firstVisibleItemScrollOffset) {
            val scrollOffset = listState.firstVisibleItemScrollOffset
            Log.d("scrollListener", "firstVisibleItemScrollOffset=$scrollOffset")
            shopAroundDetailViewModel.verticalOffsetP.value = scrollOffset / 150f
        }
    }


    /**
     * 店内位置
     */
    @Composable
    fun ShopAroundDetailInStoreLocation(shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel()) {

        val localTopHeadData = remember {
            shopAroundDetailViewModel.localTopHeadData
        }

        if (localTopHeadData.value.storeLocation.value.isNotBlank()) {
            Row(
                modifier = Modifier
                    .padding(top = lego_design_spacing_s, start = lego_design_spacing_s, end = lego_design_spacing_s)
                    .border(
                        1.dp, shape = RoundedCornerShape(4.dp),
                        color = Color(0xff68A37D)
                    )
                    .height(40.dp)
                    .padding(
                        start = lego_design_spacing_s,
                        end = lego_design_spacing_s
                    )
                    .clickableNoInteraction {

                        clickTrack {
                            buildJsonObject {
                                put("Page", "逛店商品详情页")
                                put("Component", "逛店商品详情页—查看位置")
                            }
                        }

                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.indoorMapShowActivity)
                            .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                            .withString(CommonConstant.BundleKey.SPU_CODE, spuCode)
                            .withBoolean(CommonConstant.BundleKey.COME_FROM_INFO, true)
                            .navigation()
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Lego.Default.LocalCircular(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_brand_primary,
                    modifier = Modifier
                        .size(16.dp)
                )

                Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                LegoText(
                    "店内位置：" + localTopHeadData.value.storeLocation.value,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color(0xff046626), attribute = lego_design_label_03_400,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .padding(start = lego_design_spacing_s)
                        .background(
                            Color(0xff046626),
                            shape = RoundedCornerShape(2.dp)
                        )
                        .width(72.dp)
                        .height(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LegoText(
                        "查看位置",
                        attribute = lego_design_label_03_400, color = Color.White
                    )
                }
            }
        }
    }


    /**
     * 优惠
     */
    @Composable
    fun ShopAroundDetailActivity(shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel()) {

        val associatedRecommendList = remember {
            shopAroundDetailViewModel.associatedRecommendList
        }

        val conditionActivityList = remember {
            shopAroundDetailViewModel.conditionActivityList
        }

        if (shopAroundDetailViewModel.localTopHeadData.value.showStatus.value == "SOLD_OUT" ||
            shopAroundDetailViewModel.localTopHeadData.value.showStatus.value == "NOT_FOR_SALE"
        ) {
            return
        }

        val context = LocalContext.current

        Column(
            modifier = Modifier
                .padding(top = lego_design_spacing_s, start = lego_design_spacing_s, end = lego_design_spacing_s)
                .background(Color.White, shape = RoundedCornerShape(8.dp))
                .padding(
                    start = lego_design_spacing_s,
                    end = lego_design_spacing_s,
                    top = lego_design_spacing_s,
                    bottom = if (associatedRecommendList.size > 0 && conditionActivityList.size > 3) {
                        lego_design_spacing_s
                    } else {
                        0.dp
                    }
                )
        ) {

            LegoText("优惠", attribute = lego_design_title_04_500)

            if (LoginJumpUtils.isLoginJump(context = context, false)) {

                Spacer(modifier = Modifier.height(lego_design_spacing_s))

                val nowChooseTabIndex = remember {
                    shopAroundDetailViewModel.nowChooseTabIndex
                }

                val tabBarList = mutableListOf("商品活动", "优惠券")

                LegoTabBar(
                    chooseIndex = nowChooseTabIndex,
                    tabBarList = tabBarList,
                    tabBarType = TabBarType.LEVEL_TAG,
                    tagPaddingValues = PaddingValues(8.dp, 4.dp, 8.dp, 4.dp),
                    startPadding = 0.dp,
                    itemClick = { position ->
                        if (position == 0) {
                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店商品详情页")
                                    put("Component", "逛店商品详情页—点击商品活动")
                                }
                            }
                        } else {
                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店商品详情页")
                                    put("Component", "逛店商品详情页—点击优惠券")
                                }
                            }
                        }

                        nowChooseTabIndex.value = position
                    }
                )

                //商品活动
                if (nowChooseTabIndex.value == 0) {
                    ShopAroundDetailGoodsActivity(fragmentManager = supportFragmentManager, stationCode = stationCode)
                } else {
                    //可用优惠券
                    ShopAroundDetailGoodsCoupon(fragmentManager = supportFragmentManager, stationCode = stationCode)
                }

            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.shop_around_detail_no_login_coupon),
                        "暂无优惠券",
                        modifier = Modifier.size(130.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    LegoText(
                        "登录可查看你可使用的优惠",
                        attribute = lego_design_body_03_400,
                        color = lego_design_color_text_icon_black_4
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(40.dp)
                            .background(lego_design_color_background_brand_primary_6, shape = RoundedCornerShape(4.dp))
                            .clickableNoInteraction {
                                LoginJumpUtils.isLoginJump(context, true)
                            }, contentAlignment = Alignment.Center
                    ) {
                        LegoText(
                            "去登录",
                            attribute = lego_design_label_01_500,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    /**
     * 关联推荐
     */
    @Composable
    fun ShopAroundDetailRecommend(shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel()) {
        val associatedRecommendList = remember {
            shopAroundDetailViewModel.associatedRecommendList
        }

        if (associatedRecommendList.size > 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = lego_design_spacing_s,
                        bottom = lego_design_spacing_s,
                        start = lego_design_spacing_s,
                        end = lego_design_spacing_s
                    )
                    .background(Color.White, shape = RoundedCornerShape(8.dp))
                    .padding(lego_design_spacing_s)
            ) {
                LegoText(
                    "相关推荐",
                    attribute = lego_design_title_04_500,
                )
                LazyRow(modifier = Modifier.padding(top = lego_design_spacing_s)) {
                    items(associatedRecommendList.size) {
                        ShopAroundDetailRecommendItem(associatedRecommendList[it])
                    }
                }
            }
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }


    @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
    fun onEvent(event: Any?) {
        when (event) {

            // 登录结果通知
            is LoginResultEvent -> {
                // 是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
                val resultCode: Int = event.resultCode
                if (resultCode == 0) {
                    //刷新当前页面
                    shopAroundDetailViewModel.doProductDetailQueryForCompose(
                        ShopAroundDetailQuery(
                            spuCode = spuCode,
                            stationCode = stationCode
                        )
                    )
                }
            }
        }
    }


    @Composable
    @Preview
    fun ShopAroundMainDetailPreview() {
        ShopAroundDetailActivity()
    }


}