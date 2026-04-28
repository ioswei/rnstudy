package com.sisyphe.mobile.activity.shop_around.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_body_03_400
import com.lego.design.lego_design_color_background_brand_tertiary_6
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_error
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_03_500
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_price_x_large_600
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_04_500
import com.lego.design.lego_design_title_serif_04_600
import com.lego.design.lego_design_title_serif_05_600
import com.lego.modifier.clickableNoInteraction
import com.poseidon.Poseidon
import com.sisyphe.comments.dialog.CommonBottomSheetForComposeDialog
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.jumpShopAroundGoodsDetails
import com.sisyphe.gaea.pojo.request.ShopAroundDetailAiRecommendReviewRequest
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.AssociatedRecommendEntity
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.ConditionActivityEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.CountdownUtils
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundCouponViewModel
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundDetailViewModel
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundDiscountsViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 优惠-商品活动
 */
@Composable
fun ShopAroundDetailGoodsActivity(
    stationCode: String,
    fragmentManager: FragmentManager,
    shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel()
) {


    val associatedRecommendList = remember {
        shopAroundDetailViewModel.associatedRecommendList
    }

    val isShowAllDataForActivity = remember {
        shopAroundDetailViewModel.isShowAllDataForActivity
    }


    val conditionActivityList = remember {
        shopAroundDetailViewModel.conditionActivityList
    }


    Column(
        modifier = Modifier
            .padding(top = lego_design_spacing_s)
    ) {
        if (conditionActivityList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.shop_around_detail_no_coupon),
                        "暂无商品活动",
                        modifier = Modifier.size(130.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    LegoText("暂无商品活动", attribute = lego_design_body_03_400, color = lego_design_color_text_icon_black_4)

                }
            }

        } else {
            val activityData = if (associatedRecommendList.size <= 0) {
                conditionActivityList.toList()
            } else {
                if (!isShowAllDataForActivity.value) conditionActivityList.take(3) else conditionActivityList.toList()
            }

            activityData.forEach {
                ShopAroundDetailGoodsActivityItem(it, stationCode = stationCode, fragmentManager, isCountdown = false)
            }

            if (associatedRecommendList.size > 0) {
                if (!isShowAllDataForActivity.value) {
                    if (conditionActivityList.size > 3) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .clickableNoInteraction {
                                    isShowAllDataForActivity.value = true
                                }
                        ) {
                            LegoText("展开更多", attribute = lego_design_label_02_400, color = Color(0x99000000))
                            Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                            Icon(
                                imageVector = Lego.Default.ChevronDown(),
                                contentDescription = "前进",
                                tint = Color.DarkGray,
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.CenterVertically)
                            )
                        }
                    }

                } else {
                    if (conditionActivityList.size > 3) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .clickableNoInteraction {
                                    isShowAllDataForActivity.value = false
                                }
                        ) {
                            LegoText("收起", attribute = lego_design_label_02_400, color = Color(0x99000000))
                            Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                            Icon(
                                imageVector = Lego.Default.ChevronUp(),
                                contentDescription = "前进",
                                tint = Color.DarkGray,
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.CenterVertically)
                            )
                        }
                    }
                }
            }
        }
    }
}


/**
 * 优惠-优惠券
 */
@Composable
fun ShopAroundDetailGoodsCoupon(
    stationCode: String,
    fragmentManager: FragmentManager,
    shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel()
) {


    val associatedRecommendList = remember {
        shopAroundDetailViewModel.associatedRecommendList
    }

    val couponActivityList = remember {
        shopAroundDetailViewModel.couponActivityList
    }

    val isShowAllDataForCoupon = remember {
        shopAroundDetailViewModel.isShowAllDataForCoupon
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = lego_design_spacing_s)
    ) {

        val activityData = if (associatedRecommendList.size <= 0) {
            couponActivityList.toList()
        } else {
            if (!isShowAllDataForCoupon.value) couponActivityList.take(3) else couponActivityList.toList()
        }

        if (activityData.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.shop_around_detail_no_coupon),
                        "暂无优惠券",
                        modifier = Modifier.size(130.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    LegoText("暂无优惠券", attribute = lego_design_body_03_400, color = lego_design_color_text_icon_black_4)

                }
            }

        } else {
            repeat(activityData.size) {
                ShopAroundDetailGoodsCouponItem(
                    stationCode = stationCode,
                    couponActivityList[it],
                    fragmentManager,
                    isCountdown = false
                )
            }
        }


        if (associatedRecommendList.size > 0) {
            if (!isShowAllDataForCoupon.value) {
                if (couponActivityList.size > 3) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clickableNoInteraction {
                                isShowAllDataForCoupon.value = true
                            }
                    ) {
                        LegoText("展开更多", attribute = lego_design_label_02_400, color = Color(0x99000000))
                        Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                        Icon(
                            imageVector = Lego.Default.ChevronDown(),
                            contentDescription = "前进",
                            tint = Color.DarkGray,
                            modifier = Modifier
                                .size(16.dp)
                                .align(Alignment.CenterVertically)
                        )
                    }
                }

            } else {
                if (couponActivityList.size > 3) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clickableNoInteraction {
                                isShowAllDataForCoupon.value = false
                            }
                    ) {
                        LegoText("收起", attribute = lego_design_label_02_400, color = Color(0x99000000))
                        Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                        Icon(
                            imageVector = Lego.Default.ChevronUp(),
                            contentDescription = "前进",
                            tint = Color.DarkGray,
                            modifier = Modifier
                                .size(16.dp)
                                .align(Alignment.CenterVertically)
                        )
                    }
                }
            }
        }

    }
}

/**
 * isFromType 0 逛店详情
 * isFromType 1 优惠页面
 * isFromType 2 优惠详情
 */
@Composable
fun ShopAroundDetailGoodsCouponItem(
    stationCode: String,
    couponActivityEntity: ShopAroundDetailQueryEntity.CouponActivityEntity,
    fragmentManager: FragmentManager? = null,
    isCountdown: Boolean = true,
    isFromType: Int = 0,
    shopAroundCouponViewModel: ShopAroundCouponViewModel = viewModel()
) {

    //倒计时专用
    val nowCount = remember {
        shopAroundCouponViewModel.nowCount
    }

    val endDate = remember {
        mutableStateOf("")
    }

    val countTimeColor = remember {
        mutableStateOf(false)
    }


    Box(
        modifier = Modifier.padding(
            bottom = if (isFromType != 0) {
                lego_design_spacing_s
            } else {
                lego_design_spacing_s
            }
        )
    ) {

        Image(
            painter = painterResource(R.mipmap.shop_around_detail_coupon),
            "",
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4.17f),
            contentScale = ContentScale.FillBounds,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickableNoInteraction {
                    fragmentManager?.let {
                        CommonBottomSheetForComposeDialog().open(it) {
                            ShopAroundCouponView(couponActivityEntity = couponActivityEntity, stationCode = stationCode)
                        }
                    }
                }
                .aspectRatio(4.17f)
        ) {
            Row(
                modifier = Modifier
                    .weight(26f)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    val activityCategory = couponActivityEntity.activityCategory
                    if (activityCategory != "EXCHANGE") {
                        LegoText(
                            couponActivityEntity.discount, attribute = lego_design_price_x_large_600, color = Color(0xffC50000)
                        )
                    }

                    /**
                     *        NORMAL_DISCOUNT 普通折扣券
                     *        FULL_PRICE_MINUS_CASH  满金额减现金券
                     *        FULL_QUANTITY_DISCOUNT  满数量折扣券
                     *        CASH_VOUCHER   代金券
                     *        EXCHANGE  兑换券
                     *        FIXED_QUANTITY_DISCOUNT  固定数量折扣券
                     *        FULL_QUANTITY_FREE  满免券"
                     */
                    LegoText(
                        text = when (activityCategory) {
                            // 普通折扣券
                            "NORMAL_DISCOUNT" ->
                                "折"

                            // 满金额减现金券
                            "FULL_PRICE_MINUS_CASH" ->
                                "元"

                            // 满数量折扣券
                            "FULL_QUANTITY_DISCOUNT" ->
                                "折"

                            //代金券
                            "CASH_VOUCHER" ->
                                "元"

                            //兑换券
                            "EXCHANGE" ->
                                "兑换券"

                            //固定数量折扣券
                            "FIXED_QUANTITY_DISCOUNT" ->
                                "折"

                            //满免券
                            "FULL_QUANTITY_FREE" ->
                                "折"

                            else ->
                                ""
                        }, attribute = lego_design_title_serif_05_600,
                        color = lego_design_color_background_brand_tertiary_6,
                        modifier = Modifier.padding(bottom = 5.dp, start = 2.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .weight(73f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = lego_design_spacing_s, end = lego_design_spacing_s)
                        .fillMaxHeight(), verticalArrangement = Arrangement.Center
                ) {
                    LegoText(
                        couponActivityEntity.activityName,
                        attribute = lego_design_title_04_500,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )


                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LegoText(
                            if (isCountdown) {
                                endDate.value
                            } else {
                                couponActivityEntity.endDate + "过期"
                            },
                            attribute = lego_design_label_03_400,
                            color =
                            if (countTimeColor.value) {
                                lego_design_color_text_icon_error
                            } else {
                                Color(0x66000000)
                            },
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (isFromType != 2) {
                            Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                            Icon(
                                imageVector = Lego.Default.ChevronRight(),
                                contentDescription = null,
                                tint = lego_design_color_text_icon_black_4,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                if (isFromType != 2) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .padding(end = lego_design_spacing_s)
                            .width(60.dp)
                            .height(25.dp)
                            .background(
                                color = Color(0xffc50000),
                                shape = RoundedCornerShape(2.dp)
                            )
                            .clickable {

                                if (isFromType == 0) {

                                    clickTrack {
                                        buildJsonObject {
                                            put("Page", "逛店商品详情页")
                                            put("Component", "逛店商品详情页—点击优惠券（商品范围）")
                                        }
                                    }
                                }

                                ARouter
                                    .getInstance()
                                    .build(Router.ActivityScope.storeAroundDetailSearch)
                                    .withString(CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE, stationCode)
                                    .withParcelable(
                                        CommonConstant.BundleKey.SHOP_AROUND_SEARCH_DATA, ConditionActivityEntity(
                                            activityName = couponActivityEntity.activityName,
                                            startDate = couponActivityEntity.startDate,
                                            endDate = couponActivityEntity.endDate,
                                            activityCode = couponActivityEntity.activityCode,
                                            couponInfoCode = couponActivityEntity.couponInfoCode,
                                            visibleDescription = couponActivityEntity.visibleDescription,
                                        )
                                    )
                                    .navigation()

                            },
                        contentAlignment = Alignment.Center
                    ) {
                        LegoText("去使用", attribute = lego_design_label_03_400, color = Color(0xffffffff))
                    }
                }
            }
        }
    }

    if (isCountdown) {
        LaunchedEffect(nowCount.value) {
            Log.d("nowCount", "nowCount.value=" + nowCount.value)
            val endTime = couponActivityEntity.endDate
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
                endDate.value = couponActivityEntity.endDate + "过期"
                countTimeColor.value = false
            } else {
                countTimeColor.value = true
                endDate.value = showTime + "结束"
            }
        }
    }

}

/**
 * 商品详情书封
 */
@Composable
fun ShopAroundDetailRecommendItem(
    associatedRecommendEntity: AssociatedRecommendEntity,
    shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel()
) {
    Column(
        modifier = Modifier
            .padding(end = lego_design_spacing_s)
            .width(100.dp)
            .clickableNoInteraction {

                clickTrack {
                    buildJsonObject {
                        put("Page", "逛店商品详情页")
                        put("Component", "逛店商品详情页—点击相关推荐")
                    }
                }

                jumpShopAroundGoodsDetails(
                    spuCode = associatedRecommendEntity.spuCode,
                    stationCode = shopAroundDetailViewModel.stationCode
                )
            }
    ) {
        LegoImage(
            model = associatedRecommendEntity.appImageUrl,
            error = painterResource(
                R.mipmap.lib_framework_pld_product_article_corner
            ),
            placeholder = painterResource(
                R.mipmap.lib_framework_pld_product_article_corner
            ),
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .height(150.dp)
                .width(100.dp)
                .border(1.dp, color = Color(0xffF0F0F0))
        )

        Spacer(modifier = Modifier.height(lego_design_spacing_xs))

        LegoText(
            associatedRecommendEntity.title,
            attribute = lego_design_title_serif_04_600,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

    }
}


/**
 * ai 翻译
 */
@Composable
fun ShopAroundDetailAiTranslate(shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel()) {

    val localProductIntro = remember {
        shopAroundDetailViewModel.localProductIntro
    }

    Box(modifier = Modifier.padding(start = lego_design_spacing_s, end = lego_design_spacing_s)) {
        if (localProductIntro.value.productIntroType.value == "AI") {
            ShopAroundDetailAiTranslateType1()
        } else {
            ShopAroundDetailAiTranslateType2()
        }
    }


}

/**
 * ai助手类型1
 */
@Composable
fun ShopAroundDetailAiTranslateType1(shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel()) {

    shopAroundDetailViewModel.getAiRecommendTextReviewTag.observeAsState()

    val localProductIntro = remember {
        shopAroundDetailViewModel.localProductIntro
    }


    val aiRecommendTextReviewType = remember {
        shopAroundDetailViewModel.localProductIntro.value.aiRecommendTextReviewType
    }

    val aiModelName = remember {
        shopAroundDetailViewModel.localProductIntro.value.aiModelName
    }

    val aiChatEnable = remember {
        shopAroundDetailViewModel.localProductIntro.value.aiChatEnable
    }


    if (localProductIntro.value.aiRecommendText.value.isNotBlank()) {
        Column(
            modifier = Modifier
                .padding(top = lego_design_spacing_s, start = 1.dp, end = 1.dp, bottom = 1.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xffD3FFE2), Color(0xffFDEEED))
                    ), shape = RoundedCornerShape(8.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .height(32.dp)
                    .padding(start = lego_design_spacing_s, end = lego_design_spacing_s),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegoText("AI助手小西为你解读", attribute = lego_design_title_04_500)
                Spacer(modifier = Modifier.weight(1f))

                if (aiChatEnable.value) {
                    Image(
                        painter = painterResource(R.drawable.ic_ai_actionbar_logo),
                        "",
                        modifier = Modifier
                            .padding(bottom = 1.5.dp)
                            .size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                    // 使用示例
                    GradientText(
                        text = "向小西了解更多",
                    )
                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                    Icon(
                        imageVector = Lego.Default.ChevronRight(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_3,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            val context = LocalContext.current
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 1.dp, end = 1.dp, bottom = 1.dp)
                    .background(Color.White, shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                    .padding(
                        start = lego_design_spacing_s,
                        end = lego_design_spacing_s,
                        top = lego_design_spacing_xs,
                        bottom = lego_design_spacing_xs
                    )
            ) {
                LegoText(
                    localProductIntro.value.aiRecommendText.value,
                    attribute = lego_design_body_02_400
                )

                Row(modifier = Modifier.padding(top = 5.dp), verticalAlignment = Alignment.Bottom) {

                    Icon(
                        imageVector = if (aiRecommendTextReviewType.value == "LIKE") {
                            ImageVector.vectorResource(R.drawable.thumbs_up_filled)
                        } else {
                            ImageVector.vectorResource(R.drawable.shop_around_detail_thumbs_up_line)
                        },
                        contentDescription = null,
                        tint = if (aiRecommendTextReviewType.value == "LIKE") {
                            lego_design_color_text_icon_brand_primary
                        } else {
                            lego_design_color_text_icon_black_3
                        },
                        modifier = Modifier
                            .size(15.dp)
                            .clickableNoInteraction {
                                if (LoginJumpUtils.isLoginJump(context, true)) {
                                    if (aiRecommendTextReviewType.value == "LIKE") {
                                        aiRecommendTextReviewType.value = "NONE"
                                    } else {
                                        aiRecommendTextReviewType.value = "LIKE"
                                    }
                                    shopAroundDetailViewModel.getAiRecommendTextReviewForCompose(
                                        ShopAroundDetailAiRecommendReviewRequest(
                                            aiRecommendTextReviewType = aiRecommendTextReviewType.value,
                                            spuCode = shopAroundDetailViewModel.localTopHeadData.value.spuCode.value,
                                            aiRecommendTextVersionId = localProductIntro.value.aiRecommendTextVersionId
                                        )
                                    )
                                }
                            }
                    )

                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))

                    LegoText("点赞", attribute = lego_design_label_05_400, color = lego_design_color_text_icon_black_3)

                    Spacer(modifier = Modifier.width(lego_design_spacing_m))



                    Icon(
                        imageVector = if (aiRecommendTextReviewType.value == "DISLIKE") {
                            ImageVector.vectorResource(R.drawable.thumbs_down_line2)
                        } else {
                            ImageVector.vectorResource(R.drawable.thumbs_down_line)
                        },
                        contentDescription = null,
                        tint = if (aiRecommendTextReviewType.value == "DISLIKE") {
                            lego_design_color_text_icon_brand_primary
                        } else {
                            lego_design_color_text_icon_black_3
                        },
                        modifier = Modifier
                            .size(15.dp)
                            .clickableNoInteraction {
                                if (LoginJumpUtils.isLoginJump(context, true)) {
                                    if (aiRecommendTextReviewType.value == "DISLIKE") {
                                        aiRecommendTextReviewType.value = "NONE"
                                    } else {
                                        aiRecommendTextReviewType.value = "DISLIKE"
                                    }
                                    shopAroundDetailViewModel.getAiRecommendTextReviewForCompose(
                                        ShopAroundDetailAiRecommendReviewRequest(
                                            aiRecommendTextReviewType = aiRecommendTextReviewType.value,
                                            spuCode = shopAroundDetailViewModel.localTopHeadData.value.spuCode.value,
                                            aiRecommendTextVersionId = localProductIntro.value.aiRecommendTextVersionId
                                        )
                                    )
                                }
                            }
                    )

                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))

                    LegoText("回答不准", attribute = lego_design_label_05_400, color = lego_design_color_text_icon_black_3)

                    Spacer(modifier = Modifier.weight(1f))

                    LegoText(
                        aiModelName.value,
                        attribute = lego_design_label_05_400, color = lego_design_color_text_icon_black_4
                    )
                }
            }
        }
    }


}

/**
 * ai助手类型2
 */
@Composable
fun ShopAroundDetailAiTranslateType2(shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel()) {

    val localProductIntro = remember {
        shopAroundDetailViewModel.localProductIntro
    }

    val isShowFold = remember {
        shopAroundDetailViewModel.isShowFold
    }

    //没数据不显示
    if (localProductIntro.value.authorBrief.value.isBlank() && localProductIntro.value.contentBrief.value.isBlank() &&
        localProductIntro.value.editorRecommend.value.isBlank()
    ) {
        return
    }

    val isExpendGoodsIntroduce = remember {
        shopAroundDetailViewModel.isExpendGoodsIntroduce
    }

    val aiChatEnable = remember {
        shopAroundDetailViewModel.localProductIntro.value.aiChatEnable
    }

    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var firstHeight by remember { mutableStateOf(0) }

    val density = LocalDensity.current

    Box(
        modifier = Modifier.onSizeChanged { size ->
            boxSize = size
        },
        contentAlignment = Alignment.BottomCenter,
    ) {


        // 只在首次变化时记录高度
        LaunchedEffect(Unit) {
            snapshotFlow { boxSize }
                .filter { it != IntSize.Zero }
                .first() // 只取第一个有效值
                .also { firstHeight = it.height }
                .let {
                    val heightDp: Dp = with(density) { it.height.toDp() }
                    if (heightDp >= 240.dp) {
                        isExpendGoodsIntroduce.value = false
                    } else {
                        isShowFold.value = false
                    }
                    Log.d("FirstHeight", "heightDp: $heightDp")
                }
        }

        Column(
            modifier = if (isExpendGoodsIntroduce.value) {
                Modifier.fillMaxHeight()
            } else {
                Modifier.height(240.dp)
            }
                .padding(top = lego_design_spacing_s)
                .background(Color.White, shape = RoundedCornerShape(8.dp))
                .padding(start = lego_design_spacing_s, end = lego_design_spacing_s),
        ) {

            Row(
                modifier = Modifier.height(32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegoText("商品介绍", attribute = lego_design_title_04_500)
                Spacer(modifier = Modifier.weight(1f))

                if(aiChatEnable.value){
                    Image(
                        painter = painterResource(R.drawable.ic_ai_actionbar_logo),
                        "",
                        modifier = Modifier
                            .padding(bottom = 1.5.dp)
                            .size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                    GradientText("向小西了解更多")
                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                    Icon(
                        imageVector = Lego.Default.ChevronRight(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_3,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(
                modifier = Modifier
                    .height(1.dp)
                    .background(Color.DarkGray)
            )

            if (localProductIntro.value.contentBrief.value.isNotBlank()) {
                Spacer(modifier = Modifier.height(lego_design_spacing_m))
                LegoText("内容简介", attribute = lego_design_label_03_500)

                Spacer(modifier = Modifier.height(lego_design_spacing_xxs))

                LegoText(
                    localProductIntro.value.contentBrief.value,
                    attribute = lego_design_body_02_400,
                    color = Color(0x99000000)
                )

            }

            if (localProductIntro.value.editorRecommend.value.isNotBlank()) {
                Spacer(modifier = Modifier.height(lego_design_spacing_m))
                LegoText("编辑推荐", attribute = lego_design_label_03_500)

                Spacer(modifier = Modifier.height(lego_design_spacing_xxs))

                LegoText(
                    localProductIntro.value.editorRecommend.value,
                    attribute = lego_design_body_02_400,
                    color = Color(0x99000000)
                )
            }

            if (localProductIntro.value.authorBrief.value.isNotBlank()) {
                Spacer(modifier = Modifier.height(lego_design_spacing_m))
                LegoText("作者介绍", attribute = lego_design_label_03_500)

                Spacer(modifier = Modifier.height(lego_design_spacing_xxs))

                LegoText(
                    localProductIntro.value.authorBrief.value,
                    attribute = lego_design_body_02_400,
                    color = Color(0x99000000)
                )
            }

            if (isExpendGoodsIntroduce.value && isShowFold.value) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = lego_design_spacing_s, bottom = lego_design_spacing_s)
                        .clickableNoInteraction {
                            isExpendGoodsIntroduce.value = false
                        }
                ) {
                    LegoText("收起内容", attribute = lego_design_label_02_400, color = Color(0x99000000))
                    Icon(
                        imageVector = Lego.Default.ChevronUp(),
                        contentDescription = "前进",
                        tint = Color.DarkGray,
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.CenterVertically)
                    )
                }
            }
        }

        if (!isExpendGoodsIntroduce.value && isShowFold.value) {
            Row(
                modifier = Modifier
                    .height(52.dp)
                    .fillMaxWidth()

                    .clickableNoInteraction {
                        isExpendGoodsIntroduce.value = true
                    }
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xffffffff), Color.White)
                        ), shape = RoundedCornerShape(8.dp)
                    )
                    .padding(top = lego_design_spacing_s, bottom = lego_design_spacing_xs),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    LegoText("展开更多", attribute = lego_design_label_02_400, color = Color(0x99000000))

                    Icon(
                        imageVector = Lego.Default.ChevronDown(),
                        contentDescription = "前进",
                        tint = Color.DarkGray,
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.CenterVertically)
                    )
                }

            }
        }
    }
}


@Composable
fun GradientText(text: String, isCanJump: Boolean = true, shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel()) {
    // 定义渐变颜色
    val gradientColors = listOf(
        Color(0xff0BAC44),
        Color(0xffE84241)
    )
    // 创建线性渐变
    val gradientBrush = Brush.linearGradient(
        colors = gradientColors
    )
    Text(
        text = text,
        style = TextStyle(
            brush = gradientBrush
        ),
        fontSize = 12.sp,
        modifier = Modifier.clickableNoInteraction {

            if (isCanJump) {
                clickTrack {
                    buildJsonObject {
                        put("Page", "逛店商品详情页")
                        put("Component", "逛店商品详情页—向小西问更多")
                    }
                }

                val stationCode = shopAroundDetailViewModel.stationCode

                ARouter.getInstance()
                    .build(Router.ActivityScope.storeAroundAiActivity)

                    .withString(
                        CommonConstant.BundleKey.SHOP_AROUND_DETAIL_FROM_BOOK_NAME,
                        shopAroundDetailViewModel.localTopHeadData.value.title.value
                    )
                    .withString(
                        CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_SPU_CODE,
                        shopAroundDetailViewModel.localTopHeadData.value.spuCode.value
                    )
                    .withString(
                        CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_NAME,
                        shopAroundDetailViewModel.stationName
                    )
                    .withString(
                        CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE,
                        stationCode
                    )
                    .withInt(CommonConstant.BundleKey.SHOP_AROUND_DETAIL_FROM, 1)
                    .navigation()
            }

        }
    )
}

/**
 * isFromType 0 逛店详情
 * isFromType 1 优惠页面
 * isFromType 2 优惠详情
 */
@Composable
fun ShopAroundDetailGoodsActivityItem(
    conditionActivityEntity: ConditionActivityEntity,
    stationCode: String,
    fragmentManager: FragmentManager? = null,
    isCountdown: Boolean = true,
    isFromType: Int = 0,
    isShowCommodityCoverage: Boolean = true,
    sortNo: Int = 0,
    shopAroundDiscountsViewModel: ShopAroundDiscountsViewModel = viewModel()
) {

    //倒计时专用
    val nowCount = remember {
        shopAroundDiscountsViewModel.nowCount
    }


    val endDate = remember {
        mutableStateOf("")
    }

    val countTimeColor = remember {
        mutableStateOf(false)
    }

    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .padding(
                bottom =
                if (isFromType == 0) {
                    lego_design_spacing_s
                } else {
                    lego_design_spacing_s
                }
            )
            .height(72.dp), contentAlignment = Alignment.BottomStart
    ) {
        var boxWidth by remember { mutableStateOf(0.dp) }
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
                .fillMaxSize()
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
                    .fillMaxHeight()
                    .clickableNoInteraction {

                        if (isFromType == 1) {
                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店本店优惠")
                                    put("Component", "逛店本店优惠—活动列表卡片")
                                    put("SortNo", "${sortNo + 1}")
                                    put("EntityType", "营销活动")
                                    put("EntityName", conditionActivityEntity.activityName)
                                    put("EntityCode", conditionActivityEntity.activityCode)
                                }
                            }
                        }

                        fragmentManager?.let {
                            CommonBottomSheetForComposeDialog().open(it) {
                                ShopAroundCouponView(conditionActivityEntity = conditionActivityEntity, stationCode = stationCode)
                            }
                        }
                    },
                verticalArrangement = Arrangement.Center
            ) {

                Box(modifier = Modifier, contentAlignment = Alignment.TopStart) {
                    if (conditionActivityEntity.activityCategoryName.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .border(
                                    1.dp, color = Color(0xffcf0000),
                                    shape = RoundedCornerShape(2.dp)
                                )
                                .padding(start = lego_design_spacing_xxxs, end = lego_design_spacing_xxxs, top = 1.dp)
                                .onSizeChanged { size ->
                                    boxWidth = with(density) { size.width.toDp() }
                                }
                        ) {
                            LegoText(
                                conditionActivityEntity.activityCategoryName, attribute = lego_design_label_05_400,
                                color = Color(0xffC50000),
                            )
                        }
                    }

                    val firstLine = if (conditionActivityEntity.activityCategoryName.isNotBlank()) {
                        (boxWidth + 12.dp).value.sp
                    } else {
                        0.sp
                    }

                    Text(
                        text = conditionActivityEntity.activityName,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 14.sp,
                        style = TextStyle(
                            textIndent = TextIndent(
                                firstLine = firstLine,  //首行缩进
                                restLine = 0.sp     // 后续行不缩进
                            )
                        ),
                    )
                }

                Row(modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    LegoText(
                        if (isCountdown) {
                            endDate.value
                        } else {
                            conditionActivityEntity.endDate + "结束"
                        },
                        attribute = lego_design_label_03_400,
                        color =
                        if (countTimeColor.value) {
                            lego_design_color_text_icon_error
                        } else {
                            Color(0x66000000)
                        }
                    )

                    if (isFromType != 2) {
                        Icon(
                            imageVector = Lego.Default.ChevronRight(),
                            contentDescription = null,
                            tint = lego_design_color_text_icon_black_4,
                            modifier = Modifier.size(12.dp)
                        )
                    }

                }
            }

            //如果是咖啡也不显示
            if (isShowCommodityCoverage) {
                if (isFromType != 2) {
                    Box(
                        modifier = Modifier
                            .padding(start = lego_design_spacing_s)
                            .width(72.dp)
                            .height(24.dp)
                            .background(
                                color = if (isFromType == 1) {
                                    lego_design_color_background_brand_tertiary_6
                                } else {
                                    Color(0xffFCF2F2)
                                },
                                shape = RoundedCornerShape(2.dp)
                            )
                            .align(Alignment.CenterVertically),
                        contentAlignment = Alignment.Center,

                        ) {
                        LegoText(
                            "商品范围",
                            attribute = lego_design_label_03_400,
                            color = if (isFromType == 1) {
                                Color.White
                            } else {
                                Color(0xffC50000)
                            },
                            modifier = Modifier.clickableNoInteraction {
                                if (isFromType == 1) {
                                    clickTrack {
                                        buildJsonObject {
                                            put("Page", "逛店本店优惠")
                                            put("Component", "逛店本店优惠—活动商品范围")
                                        }
                                    }
                                } else if (isFromType == 0) {
                                    clickTrack {
                                        buildJsonObject {
                                            put("Page", "逛店商品详情页")
                                            put("Component", "逛店商品详情页—点击商品活动（商品范围）")
                                        }
                                    }
                                }


                                ARouter
                                    .getInstance()
                                    .build(Router.ActivityScope.storeAroundDetailSearch)
                                    .withString(CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE, stationCode)
                                    .withParcelable(CommonConstant.BundleKey.SHOP_AROUND_SEARCH_DATA, conditionActivityEntity)
                                    .navigation()
                            })
                    }
                }
            }


        }


        if (isCountdown) {
            LaunchedEffect(nowCount.value) {
                Log.d("nowCount", "nowCount.value=" + nowCount.value)
                val endTime = conditionActivityEntity.endDate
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
                    endDate.value = conditionActivityEntity.endDate + "结束"
                    countTimeColor.value = false
                } else {
                    countTimeColor.value = true
                    endDate.value = showTime + "结束"
                }
            }
        }

    }
}


@Preview
@Composable
fun ShopAroundBookHeadViewPreview() {
    ShopAroundDetailAiTranslateType1()
}

