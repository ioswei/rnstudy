package com.sisyphe.mobile.activity.shop_around.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_03_400
import com.lego.design.lego_design_color_background_brand_tertiary_6
import com.lego.design.lego_design_color_line_gray_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_error
import com.lego.design.lego_design_label_01_400
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.modifier.clickableNoInteraction
import com.poseidon.Poseidon
import com.sisyphe.comments.dialog.CommonBottomSheetForComposeDialog
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.ConditionActivityEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.CountdownUtils
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundDiscountsViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 优惠-商品活动
 * 0 :商品活动
 * 2 :优惠券
 */
@Composable
fun ShopAroundCouponView(
    conditionActivityEntity: ConditionActivityEntity? = null,
    couponActivityEntity: ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.CouponActivityEntity? = null,
    stationCode: String = "",
    shopAroundDiscountsViewModel: ShopAroundDiscountsViewModel = viewModel()
) {


    Box {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 348.dp)
                .background(
                    Color.White,
                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                )
                .padding(
                    bottom = 88.dp,
                    start = lego_design_spacing_m,
                    end = lego_design_spacing_m
                )
        ) {

            var usableData = ""
            BottomSheetIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            conditionActivityEntity?.let {
                shopAroundDiscountsViewModel.startGlobalTimer()
                usableData = "使用时间" + it.startDate + "~" + it.endDate
                ShopAroundCouponViewActivityDetail(conditionActivityEntity, stationCode = stationCode)
            }

            couponActivityEntity?.let {
                usableData = "使用时间" + it.startDate + "~" + it.endDate
                ShopAroundDetailGoodsCouponItem(stationCode = stationCode, it, isFromType = 2)
            }


            //优惠券展示条形码
            val memberCode = couponActivityEntity?.couponInfoCode ?: ""

            if (memberCode.isNotBlank()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    val landscapeQrBitmap = QRCodeCreate.createBarCode(memberCode)
                    val landscapePainter = BitmapPainter(landscapeQrBitmap.asImageBitmap())

                    Image(
                        painter = landscapePainter, "横向二维码",
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.FillWidth
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    LegoText(
                        memberCode, attribute = lego_design_label_01_400, color = Color.Black,
                    )
                }
            }

            LegoText(
                "使用须知",
                attribute = lego_design_label_03_400,
                color = lego_design_color_text_icon_black_3,
                modifier = Modifier.padding(top = 16.dp)
            )

            if (usableData.isNotBlank()) {
                Row(
                    modifier = Modifier.padding(top = lego_design_spacing_xs),
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .width(5.dp)
                            .height(5.dp)
                            .background(lego_design_color_text_icon_black_2, shape = RoundedCornerShape(5.dp))
                    )

                    LegoText(
                        usableData,
                        attribute = lego_design_body_03_400,
                        modifier = Modifier.padding(start = lego_design_spacing_m)
                    )
                }

            }

            val visibleDescription = conditionActivityEntity?.visibleDescription
                ?: (couponActivityEntity?.visibleDescription ?: "")
            if (visibleDescription.isNotBlank()) {
                Row(
                    modifier = Modifier.padding(top = lego_design_spacing_xxs),
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .width(5.dp)
                            .height(5.dp)
                            .background(lego_design_color_text_icon_black_2, shape = RoundedCornerShape(5.dp))
                    )
                    LegoText(
                        visibleDescription,
                        attribute = lego_design_body_03_400,
                        modifier = Modifier.padding(start = lego_design_spacing_m)
                    )
                }
            }


        }

        couponActivityEntity?.let {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(
                        bottom = 32.dp, start = lego_design_spacing_m,
                        end = lego_design_spacing_m
                    )
                    .height(40.dp)
                    .background(color = lego_design_color_background_brand_tertiary_6, shape = RoundedCornerShape(4.dp))
                    .clickableNoInteraction {
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.storeAroundDetailSearch)
                            .withString(CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE, stationCode)
                            .withParcelable(
                                CommonConstant.BundleKey.SHOP_AROUND_SEARCH_DATA, ConditionActivityEntity(
                                    activityName = couponActivityEntity.activityName,
                                    startDate = couponActivityEntity.startDate,
                                    endDate = couponActivityEntity.endDate,
                                    activityCode = couponActivityEntity.activityCode
                                )
                            )
                            .navigation()
                    },
                contentAlignment = Alignment.Center
            ) {
                LegoText("去使用", attribute = lego_design_label_01_500, color = Color.White)
            }
        }
    }


}


/**
 * 弹窗活动详情
 */
@Composable
fun ShopAroundCouponViewActivityDetail(
    conditionActivityEntity: ConditionActivityEntity,
    stationCode: String,
    fragmentManager: FragmentManager? = null,
    isCountdown: Boolean = true,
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
            .padding(bottom = lego_design_spacing_s)
            .heightIn(min = 72.dp), contentAlignment = Alignment.BottomStart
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

//        Row(
//            modifier = Modifier
//                .fillMaxWidth().heightIn(min = 72.dp)
//                .border(1.dp, color = Color(0xffF3CCCC), shape = RoundedCornerShape(8.dp))
//                .padding(
//                    start = lego_design_spacing_m,
//                    end = lego_design_spacing_m,
//                    top = lego_design_spacing_xs,
//                    bottom = lego_design_spacing_xs
//                )
//        ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .border(1.dp, color = Color(0xffF3CCCC), shape = RoundedCornerShape(8.dp))
                .padding(
                    start = lego_design_spacing_m,
                    end = lego_design_spacing_m,
                    top = lego_design_spacing_xs,
                    bottom = lego_design_spacing_xs
                )
                .clickableNoInteraction {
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
                            .padding(start = lego_design_spacing_xxxs, end = lego_design_spacing_xxxs)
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
                    (boxWidth + 16.dp).value.sp
                } else {
                    0.sp
                }

                Text(
                    text = conditionActivityEntity.activityName,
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


            }
        }
//        }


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

@Composable
fun BottomSheetIndicator(modifier: Modifier) {
    Box(
        modifier = modifier
            .padding(top = 10.dp, bottom = 10.dp)
            .width(36.dp)
            .height(5.dp)
            .background(color = lego_design_color_line_gray_1, shape = RoundedCornerShape(5.dp))
    )
}




