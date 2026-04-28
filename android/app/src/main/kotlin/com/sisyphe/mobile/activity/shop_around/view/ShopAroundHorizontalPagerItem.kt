package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.LegoTabBar
import com.lego.TabBarType
import com.lego.basic.LegoText
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.comments.dialog.CommonBottomSheetForComposeDialog
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.clickTrack
import com.sisyphe.gaea.pojo.request.ShopAroundExclusiveList
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundHeavyRecommendViewModel
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Composable
fun HorizontalPagerItem(
    pageCount: Int = 0,
    comeFrom: Int = 0,
    fragmentManager: FragmentManager,
    shopAroundHeavyRecommendViewModel: ShopAroundHeavyRecommendViewModel = viewModel()
) {

    shopAroundHeavyRecommendViewModel.doGetCategorySortSaveTag.observeAsState()

    val nowChooseTabIndex = remember {
        shopAroundHeavyRecommendViewModel.nowChooseTabIndexData[pageCount]
    }

    val nowChooseSubTabBarIndex = remember {
        shopAroundHeavyRecommendViewModel.nowChooseSubTabBarIndexData[pageCount]
    }

    val nowChooseTabSort = remember {
        shopAroundHeavyRecommendViewModel.nowChooseTabSortData[pageCount]
    }

    val subTabList = remember {
        shopAroundHeavyRecommendViewModel.subTabListData[pageCount]
    }


    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {

        if (comeFrom != 0) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (subTabList.size > 0) {

                    val isShowEndPadding = (LoginJumpUtils.isLoginJump(context, false) && comeFrom == 2
                                    && subTabList.size > 1)
                    Box(
                        modifier = Modifier.padding(
                            end = if (isShowEndPadding) {
                                48.dp
                            } else {
                                0.dp
                            }
                        )
                    ) {
                        LegoTabBar(
                            chooseIndex = nowChooseSubTabBarIndex,
                            tabBarList = subTabList,
                            tabBarType = TabBarType.LEVEL_TAG,
                            tagPaddingValues = PaddingValues(8.dp, 4.dp, 8.dp, 4.dp),
                            endPadding = 60.dp,
                            startPadding = lego_design_spacing_m,
                            itemClick = { position ->
                                if (shopAroundHeavyRecommendViewModel.sourceFrom == 2) {
                                    clickTrack {
                                        buildJsonObject {
                                            put("Page", "逛店主推商品页")
                                            put("Component", "逛店主推商品页—分类栏")
                                            put("SortNo", "${nowChooseSubTabBarIndex.value + 1}")
                                            put("EntityName", subTabList[nowChooseSubTabBarIndex.value])
                                        }
                                    }
                                } else if (shopAroundHeavyRecommendViewModel.sourceFrom == 1) {
                                    clickTrack {
                                        buildJsonObject {
                                            put("Page", "逛店独家专享页")
                                            put("Component", "逛店独家专享页—分类栏")
                                            put("SortNo", "${nowChooseSubTabBarIndex.value + 1}")
                                            put("EntityName", subTabList[nowChooseSubTabBarIndex.value])
                                        }
                                    }
                                }

                                if (nowChooseSubTabBarIndex.intValue != position) {
                                    nowChooseSubTabBarIndex.intValue = position
                                }
                            }
                        )
                    }
                }

                //排序功能
                if (LoginJumpUtils.isLoginJump(context, false) && comeFrom == 2
                    && subTabList.size > 1
                ) {
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(28.dp)

                            .clickableNoInteraction {
                                shopAroundHeavyRecommendViewModel.upDateSaveSubTabListData()
                                val dialog = CommonBottomSheetForComposeDialog()
                                dialog.open(fragmentManager) {
                                    ShopAroundDragView(shopAroundHeavyRecommendViewModel) {
                                        //保存排序数据
                                        dialog.dismiss()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(painter = painterResource(R.drawable.shop_around_sort), "")
                    }
                }
            }
        }

        Row(
            modifier = Modifier.padding(
                start = lego_design_spacing_m,
                end = lego_design_spacing_m,
                top = lego_design_spacing_s
            )
        ) {

            LegoText(
                "最新", attribute = lego_design_label_02_400,
                modifier = Modifier
                    .padding(end = 24.dp)
                    .clickableNoInteraction {
                        nowChooseTabIndex.value = 0
                    },
                color = if (nowChooseTabIndex.value == 0 || nowChooseTabIndex.value == -1) {
                    Color.White
                } else {
                    Color(0x99FFFFFF)
                }
            )

            LegoText(
                "销量", attribute = lego_design_label_02_400,
                modifier = Modifier
                    .padding(end = 24.dp)
                    .clickableNoInteraction {
                        nowChooseTabIndex.value = 1
                    },
                color = if (nowChooseTabIndex.value == 1) {
                    Color.White
                } else {
                    Color(0x99FFFFFF)
                }
            )

            Row(
                modifier = Modifier.clickableNoInteraction {
                    if (nowChooseTabIndex.value != 2) {
                        nowChooseTabIndex.value = 2
                        nowChooseTabSort.value = 0
                    } else {

                        when (nowChooseTabSort.value) {
                            0 -> {
                                nowChooseTabSort.value = 1
                            }

                            else -> {
                                nowChooseTabSort.value = 0
                            }
                        }

                    }

                }, verticalAlignment = Alignment.CenterVertically
            ) {
                LegoText(
                    "价格", attribute = lego_design_label_02_400, color = if (nowChooseTabIndex.value == 2) {
                        Color.White
                    } else {
                        Color(0x99FFFFFF)
                    }
                )

                Spacer(modifier = Modifier.width(5.dp))

                Image(
                    painter = painterResource(
                        if (nowChooseTabIndex.intValue == 2) {
                            when (nowChooseTabSort.value) {
                                0 -> {
                                    R.drawable.shop_around_sort_up_default
                                }

                                1 -> {
                                    R.drawable.shop_around_sort_down_default
                                }

                                else -> {
                                    R.drawable.shop_around_sort_default
                                }
                            }
                        } else {
                            R.drawable.shop_around_sort_default
                        },

                        ), "", modifier = Modifier
                        .size(16.dp)
                        .padding(bottom = 1.dp)
                )
            }
        }
        LazyColumnForUltraSwipe(pageCount)
    }

    LaunchedEffect(Unit) {
        //独家专享
        if (comeFrom == 1 && !shopAroundHeavyRecommendViewModel.hasRequestSubTitleData[pageCount].value) {
            val exclusiveType = shopAroundHeavyRecommendViewModel.exclusiveTypeData[pageCount].value
            shopAroundHeavyRecommendViewModel.doExclusiveRecommendCategoryTabForCompose(
                tracker = pageCount.toString(),
                ShopAroundExclusiveList(
                    exclusiveType = exclusiveType,
                    stationCode = shopAroundHeavyRecommendViewModel.stationCode
                )
            )
            //主推商品
        } else if (comeFrom == 2 && !shopAroundHeavyRecommendViewModel.hasRequestSubTitleData[pageCount].value) {
            shopAroundHeavyRecommendViewModel.doMainPromotedCategoryTabForCompose(
                tracker = pageCount.toString(),
                ShopAroundExclusiveList(
                    mainPromotedType =
                    shopAroundHeavyRecommendViewModel.mainPromotedTypeData[pageCount].value,
                    stationCode = shopAroundHeavyRecommendViewModel.stationCode
                )
            )
        }


        //默认进来就有一次埋点
        if (shopAroundHeavyRecommendViewModel.sourceFrom == 2) {
            clickTrack {
                buildJsonObject {
                    put("Page", "逛店主推商品页")
                    put("Component", "逛店主推商品页—分类栏")
                    put("SortNo", "${nowChooseSubTabBarIndex.value + 1}")
                    put("EntityName", subTabList[nowChooseSubTabBarIndex.value])
                }
            }
        } else if (shopAroundHeavyRecommendViewModel.sourceFrom == 1) {
            clickTrack {
                buildJsonObject {
                    put("Page", "逛店独家专享页")
                    put("Component", "逛店独家专享页—分类栏")
                    put("SortNo", "${nowChooseSubTabBarIndex.value + 1}")
                    put("EntityName", subTabList[nowChooseSubTabBarIndex.value])
                }
            }
        }


    }

}
