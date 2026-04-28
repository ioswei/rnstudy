package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_title_05_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.clickTrack
import com.sisyphe.gaea.pojo.response.ShopAroundResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundHeavyRecommendViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put


/**
 * 重磅推荐详情
 */
@Composable
fun ShopAroundHeavyRecommendItem(
    shopAroundEntity: ShopAroundResponse.LocalShopAroundEntity,
    stationCode: String,
    sortNo: Int = 0,
    shopAroundHeavyRecommendViewModel: ShopAroundHeavyRecommendViewModel = viewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = lego_design_spacing_s)
            .background(color = Color.White, shape = RoundedCornerShape(8.dp))
            .padding(lego_design_spacing_s)
    ) {

        val from = when (shopAroundHeavyRecommendViewModel.sourceFrom) {
            0 -> {
                "重磅商品"
            }

            1 -> {
                "独家推荐"
            }

            else -> {
                "主推商品"
            }
        }

        val sourceComponent = when (shopAroundHeavyRecommendViewModel.sourceFrom) {
            0 -> {
                "逛店重磅推荐页-商品列表卡片"
            }

            1 -> {
                "逛店独家专享页-商品列表卡片"
            }

            else -> {
                "逛店主推商品页-商品列表卡片"
            }
        }


        ShopAroundHeavyRecommendDetailHead(
            shopAroundEntity,
            stationCode = stationCode,
            sortNo = sortNo,
            type = shopAroundHeavyRecommendViewModel.sourceFrom,
        )

        val marketingActivityList = shopAroundEntity.marketingActivityList
        if (marketingActivityList.size > 0) {
            //商品活动,整个商品都跳转到商品详情
            Row(
                modifier = Modifier
                    .padding(top = lego_design_spacing_s)
                    .clickableNoInteraction {
                        when (shopAroundHeavyRecommendViewModel.sourceFrom) {
                            0 -> {
                                clickTrack {
                                    buildJsonObject {
                                        put("Page", "逛店重磅推荐页")
                                        put("Component", "逛店重磅推荐页—商品列表卡片")
                                        put("SortNo", "${sortNo + 1}")
                                        put("EntityType", "商品SPU")
                                        put("EntityName", shopAroundEntity.title)
                                        put("EntityCode", shopAroundEntity.spuCode)
                                        put("JumpType", "商品SPU")
                                        put("JumpName", shopAroundEntity.title)
                                        put("JumpCode", shopAroundEntity.spuCode)
                                    }
                                }
                            }

                            1 -> {
                                clickTrack {
                                    buildJsonObject {
                                        put("Page", "逛店独家专享页")
                                        put("Component", "逛店独家专享页—商品列表卡片")
                                        put("SortNo", "${sortNo + 1}")
                                        put("EntityType", "商品SPU")
                                        put("EntityName", shopAroundEntity.title)
                                        put("EntityCode", shopAroundEntity.spuCode)
                                        put("JumpType", "商品SPU")
                                        put("JumpName", shopAroundEntity.title)
                                        put("JumpCode", shopAroundEntity.spuCode)
                                    }
                                }

                            }

                            2 -> {
                                clickTrack {
                                    buildJsonObject {
                                        put("Page", "逛店主推商品页")
                                        put("Component", "逛店主推商品页—商品列表卡片")
                                        put("SortNo", "${sortNo + 1}")
                                        put("EntityType", "商品SPU")
                                        put("EntityName", shopAroundEntity.title)
                                        put("EntityCode", shopAroundEntity.spuCode)
                                        put("JumpType", "商品SPU")
                                        put("JumpName", shopAroundEntity.title)
                                        put("JumpCode", shopAroundEntity.spuCode)

                                    }
                                }
                            }
                        }

                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.storeAroundDetailActivity)
                            .withString(CommonConstant.BundleKey.SHOP_AROUND_SPU_CODE, shopAroundEntity.spuCode)
                            .withString(CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE, stationCode)
                            .withString(CommonConstant.BundleKey.SHOP_AROUND_DETAIL_FROM_PAGE, from)
                            .withString(CommonConstant.BundleKey.SHOP_AROUND_DETAIL_FROM_SOURCE_COMPONENT, sourceComponent)
                            .navigation()
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegoText("商品活动", modifier = Modifier.weight(1f), attribute = lego_design_label_03_400)
                LegoText("更多活动", attribute = lego_design_label_05_400, color = lego_design_color_text_icon_black_3)
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.lib_account_ic_go_black),
                    contentDescription = "前进",
                    tint = lego_design_color_text_icon_black_4,
                    modifier = Modifier
                        .size(10.dp)
                        .align(Alignment.CenterVertically)
                )
            }


            //活动列表
            Column(modifier = Modifier.clickableNoInteraction {
                ARouter
                    .getInstance()
                    .build(Router.ActivityScope.storeAroundDetailActivity)
                    .withString(CommonConstant.BundleKey.SHOP_AROUND_SPU_CODE, shopAroundEntity.spuCode)
                    .withString(CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE, stationCode)
                    .withString(CommonConstant.BundleKey.SHOP_AROUND_DETAIL_FROM_PAGE, from)
                    .withString(CommonConstant.BundleKey.SHOP_AROUND_DETAIL_FROM_SOURCE_COMPONENT, sourceComponent)
                    .navigation()
            }) {
                marketingActivityList.forEach {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .padding(top = lego_design_spacing_xs)
                            .border(
                                1.dp, color = Color(0xffF3CCCC),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.BottomStart
                    ) {

                        //背景
                        Image(
                            painter = painterResource(R.drawable.shop_around_discounts_bg),
                            "",
                            modifier = Modifier
                                .fillMaxWidth(),
                            contentScale = ContentScale.FillWidth
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = lego_design_spacing_s),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            LegoText(
                                it, attribute = lego_design_title_05_500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = lego_design_color_text_icon_black_2
                            )
                        }

                    }
                }
            }
        }
    }
}