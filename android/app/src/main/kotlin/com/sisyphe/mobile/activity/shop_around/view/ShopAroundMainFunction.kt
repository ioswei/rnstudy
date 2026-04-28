package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.comments.dialog.CommonBottomSheetForComposeDialog
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.clickTrack
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundHomeViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 方法item
 */
@Composable
fun ShopAroundMainFunction(
    fragmentManager: FragmentManager,
    stationCode: String,
    shopAroundHomeViewModel: ShopAroundHomeViewModel = viewModel()
) {

    val functionList = remember {
        shopAroundHomeViewModel.functionList
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_s)
    ) {
        items(functionList.size) { index ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                )
            ) {
                ShopAroundOtherFunctionItem(functionList[index], fragmentManager, stationCode = stationCode)
            }
        }
    }
}

@Composable
fun ShopAroundOtherFunctionItem(item: String, fragmentManager: FragmentManager, stationCode: String) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(Color(0x90ffffff), shape = RoundedCornerShape(4.dp))
            .clickableNoInteraction {
                when (item) {

                    //会员码
                    "MEMBERSHIP_CODE" -> {
                        if (LoginJumpUtils.isLoginJump(context, true)) {

                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店模式主页")
                                    put("Component", "逛店模式主页—会员码")
                                }
                            }

                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.storeAroundMemberShipActivity)
                                .navigation()
                        }
                    }


                    //卡包
                    "CARD_PACKS" -> {
                        if (LoginJumpUtils.isLoginJump(context, true)) {

                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店模式主页")
                                    put("Component", "逛店模式主页—卡包")
                                }
                            }

                            CommonBottomSheetForComposeDialog().open(fragmentManager) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.81f).clickableNoInteraction {

                                        }
                                ) {
                                    ShopAroundCardBagCompose()
                                }
                            }
                        }
                    }

                    //积分
                    "POINTS" -> {
                        if (LoginJumpUtils.isLoginJump(context, true)) {

                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店模式主页")
                                    put("Component", "逛店模式主页—积分")
                                }
                            }

                            CommonBottomSheetForComposeDialog().open(fragmentManager) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.81f).clickableNoInteraction {

                                        }
                                ) {
                                    ShopAroundIntegralCompose()
                                }
                            }
                        }
                    }

                    //优惠券
                    "COUPONS" -> {
                        if (LoginJumpUtils.isLoginJump(context, true)) {

                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店模式主页")
                                    put("Component", "逛店模式主页—优惠券")
                                }
                            }

                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.storeAroundCouponActivity)
                                .withString(CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE, stationCode)
                                .navigation()
                        }
                    }

                    //活动报名
                    "STATION_CULTURAL_ACTIVITY" -> {

                        clickTrack {
                            buildJsonObject {
                                put("Page", "逛店模式主页")
                                put("Component", "逛店模式主页—活动报名")
                            }
                        }

                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.cultureList)
                            .withString(CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE, stationCode)
                            .navigation()
                    }

                    //我的收藏
                    "COLLECTION" -> {
                        if (LoginJumpUtils.isLoginJump(context, true)) {

                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店模式主页")
                                    put("Component", "逛店模式主页—我的收藏")
                                }
                            }

                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.myFavoritesList)
                                .withString(CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE, Cache.userInfo?.userCode)
                                .withInt(CommonConstant.BundleKey.SET_CURRENT_ITEM_INDEX, 0)
                                .navigation()
                        }
                    }
                }
            },

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Icon(
            imageVector =
            when (item) {
                "CARD_PACKS" -> {
                    Lego.Default.Card()
                }

                "POINTS" -> {
                    Lego.Default.Points()
                }

                "COUPONS" -> {
                    Lego.Default.Coupon()
                }

                "STATION_CULTURAL_ACTIVITY" -> {
                    Lego.Default.Crowd()
                }

                "COLLECTION" -> {
                    Lego.Line.Save()
                }

                "MEMBERSHIP_CODE" -> {
                    Lego.Default.VipCode()
                }

                else -> {
                    Lego.Default.Points()
                }
            },
            contentDescription = null,
            tint = Color.White,
        )

        Spacer(modifier = Modifier.height(lego_design_spacing_xs))

        LegoText(
            when (item) {

                "CARD_PACKS" -> {
                    "卡包"
                }

                "POINTS" -> {
                    "积分"
                }

                "COUPONS" -> {
                    "优惠券"
                }

                "STATION_CULTURAL_ACTIVITY" -> {
                    "活动报名"
                }

                "COLLECTION" -> {
                    "我的收藏"
                }


                "MEMBERSHIP_CODE" -> {
                    "会员码"
                }

                else -> {
                    ""
                }
            }, attribute = lego_design_label_03_400, color = Color.White
        )
    }
}