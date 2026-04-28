package com.sisyphe.mobile.activity.ai.function

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_500
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_02_500
import com.lego.design.lego_design_title_03_500
import com.lego.design.lego_design_title_05_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.Cache
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.pojo.request.CouponListsRequest
import com.sisyphe.gaea.pojo.response.CouponResponseX.ListBean
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router


/**
 * 我的优惠券
 */
@Composable
fun AiCouponCompose(
    aiMessageDataItem: AiMessageData,
    aiMessageViewModel: AiMessageViewModel = viewModel()
) {

    aiMessageViewModel.storeCouponTag.observeAsState()

    val storeCouponCode = aiMessageDataItem.couponListBean

    if (storeCouponCode.isNotEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(8.dp)
                )
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFFEDFDF2)
                        ),
                    ),
                    shape = RoundedCornerShape(8.dp),
                )
                .clickableNoInteraction {
                    ARouter
                        .getInstance()
                        .build(Router.ActivityScope.couponListActivity)
                        .navigation()
                }
        ) {
            Image(
                imageVector = ImageVector.vectorResource(R.drawable.ic_ai_coupon_bg),
                contentDescription = "页面背景",
                modifier = Modifier
                    .width(80.dp)
                    .height(80.dp)
                    .align(Alignment.TopEnd)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
                modifier = Modifier
                    .padding(top = lego_design_spacing_s, bottom = lego_design_spacing_m)
                    .padding(horizontal = lego_design_spacing_m)
                    .fillMaxWidth()
            ) {
                LegoText(
                    text = "我的优惠券",
                    attribute = lego_design_title_03_500,
                    color = Color.Black,
                    modifier = Modifier
                )

                for (item in storeCouponCode.take(4)) {
                    AiCouponComposeItem(listBean = item)
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .border(
                            width = 1.dp,
                            color = lego_design_color_line_gray_2,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .clip(RoundedCornerShape(4.dp))
                        .clickable {
                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.couponListActivity)
                                .withString(
                                    CommonConstant.BundleKey.MEMBERCODE,
                                    Cache.userInfo?.userCode
                                )
                                .navigation()
                        }
                ) {
                    LegoText(
                        text = "查看更多优惠券",
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_1,
                    )
                }
            }
        }
    } else {
        Box(
            modifier = Modifier
                .heightIn(min = 40.dp)
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(
                        topStart = 0.dp,
                        topEnd = 8.dp,
                        bottomStart = 8.dp,
                        bottomEnd = 8.dp
                    )
                )
                .border(
                    width = 1.dp,
                    shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
                    color = lego_design_color_line_gray_2
                )
                .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs)
        ) {
            LegoText(
                text = "你还没有任何优惠券哟",
                attribute = lego_design_body_02_400,
                color = lego_design_color_text_icon_black_2
            )
        }
    }

    LaunchedEffect(Unit) {
        if (aiMessageDataItem.couponListBean.size == 0 && !aiMessageDataItem.isRequestCoupon.value) {
            aiMessageDataItem.isRequestCoupon.value = true
            aiMessageViewModel.couponListForCompose(
                aiMessageDataItem.itemIndex.toString(),
                CouponListsRequest(
                    memberCode = Cache.userInfo?.userCode ?: "",
                    couponStatus = 1,
                )
            )
        }
    }
}

/**
 * 优惠券item
 */
@Composable
fun AiCouponComposeItem(
    modifier: Modifier = Modifier,
    listBean: ListBean
) {
    val couponType = listBean.couponShowType
    val contentSrt =
        if ((listBean.startTime?.length ?: 0) > 10 && (listBean.endTime?.length ?: 0) > 10) {
            "${listBean.startTime?.replace("-", ".")}至${listBean.endTime?.replace("-", ".")}"
        } else {
            ""
        }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                ARouter
                    .getInstance()
                    .build(Router.ActivityScope.couponListActivity)
                    .withString(CommonConstant.BundleKey.MEMBERCODE, Cache.userInfo?.userCode)
                    .navigation()
            },
    ) {
        Image(
            imageVector = ImageVector.vectorResource(R.drawable.ic_ai_coupon_bg_item),
            contentDescription = "优惠券",
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center)
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .width(94.dp)
            ) {
                val discount = listBean.discount
                val showDiscount =
                    discount.replace(Regex("(\\.\\d*?)0+$"), "\$1").replace(Regex("\\.$"), "")
                when (couponType) {
                    GoodsActivityEntity.CouponShowType.TYPE_CASH -> {
                        //代金券
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "¥",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = lego_design_color_text_icon_brand_primary,
                                modifier = Modifier.padding(bottom = 5.dp),
                            )

                            Text(
                                text = showDiscount,
                                style = TextStyle(
                                    fontSize = 32.sp,
                                    fontStyle = FontStyle.Italic
                                ),
                                fontWeight = FontWeight.Bold,
                                color = lego_design_color_text_icon_brand_primary
                            )
                        }
                    }

                    GoodsActivityEntity.CouponShowType.TYPE_DISCOUNT -> {
                        Row(verticalAlignment = Alignment.Bottom) {
                            //折扣券
                            Text(
                                text = showDiscount,
                                style = TextStyle(
                                    fontSize = 32.sp,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = lego_design_color_text_icon_brand_primary
                            )

                            LegoText(
                                text = "折",
                                attribute = lego_design_label_03_500,
                                color = lego_design_color_text_icon_brand_primary,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                    }

                    GoodsActivityEntity.CouponShowType.FULL_QUANTITY_FREE -> {
                        //满免券
                    }

                    else -> {
                        LegoText(
                            text = "兑换券",
                            attribute = lego_design_title_02_500,
                            color = lego_design_color_text_icon_brand_primary
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs),
                modifier = Modifier
                    .padding(start = lego_design_spacing_s)
            ) {
                LegoText(
                    text = listBean.visibleName ?: "",
                    attribute = lego_design_title_05_500,
                    color = lego_design_color_text_icon_black_2
                )
                LegoText(
                    text = contentSrt,
                    attribute = lego_design_label_05_400,
                    color = lego_design_color_text_icon_black_4
                )
            }
        }
    }
}

