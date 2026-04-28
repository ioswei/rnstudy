package com.sisyphe.mobile.commodity

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.button.LegoTextButton
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_brand_primary_6
import com.lego.design.lego_design_color_background_brand_tertiary_1
import com.lego.design.lego_design_color_background_brand_tertiary_3
import com.lego.design.lego_design_color_background_brand_tertiary_6
import com.lego.design.lego_design_color_background_gray_3
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_5
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_04_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.CommodityDetailResponse.CommodityDetailEntity.CommodityActionAreaEntity.CommodityButtonType
import com.sisyphe.im.SisypheRobotUtil
import com.sisyphe.im.bean.GoodsBean
import com.sisyphe.toolkit.Router
import java.util.Locale

/**
 * 商详内容组件
 */
@Composable
fun CommodityMaterialFooterComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel,
    onAddShoppingCartClick: () -> Unit = {},
    onPurchaseClick: () -> Unit = {},
) {
    val density = LocalDensity.current
    val navigationBarHeight = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }

    Column(
        modifier = modifier
            .padding(bottom = navigationBarHeight)
    ) {
        val commodityBottomEntity by remember { commodityMaterialViewModel.commodityBottomEntity }
        commodityMaterialViewModel.preSaleRemindStateTag.observeAsState()

        val preSaleInfo = commodityBottomEntity.presaleInfo
        val onSaleInfoText = commodityBottomEntity.onSaleInfo?.showText ?: ""

        if (onSaleInfoText.isNotEmpty()) {
            /* 限制购买条幅 */
            AnimatedVisibility(
                visible = true,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .background(color = lego_design_color_background_brand_tertiary_1)
                        .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegoText(
                        text = onSaleInfoText,
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_brand_tertiary
                    )
                }
            }
        } else if (null != preSaleInfo) {
            /* 预售提示条幅 */
            AnimatedVisibility(
                visible = true,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .background(color = lego_design_color_background_brand_tertiary_1)
                        .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isPreSaleStarting by remember { commodityMaterialViewModel.isPreSaleStarting }
                    val remainingTime by remember { commodityMaterialViewModel.remainingTime }

                    LegoText(
                        text = if (isPreSaleStarting) preSaleInfo.startShowText else preSaleInfo.endShowText,
                        attribute = lego_design_label_03_400,
                        color = if (isPreSaleStarting) lego_design_color_text_icon_black_3 else lego_design_color_text_icon_brand_tertiary
                    )

                    if (isPreSaleStarting) {
                        CommodityMaterialCountDownComponent(
                            remainingTime = remainingTime,
                            modifier = Modifier.padding(start = lego_design_spacing_m)
                        ) {
                            commodityMaterialViewModel.timeRunsOut()
                        }
                    }

                    LaunchedEffect(Unit) {
                        commodityMaterialViewModel.calculateIsPreSaleStartingState(preSaleInfo.startTime)
                    }
                }
            }
        }

        if (null == preSaleInfo) {
            HorizontalDivider(
                color = lego_design_color_line_gray_2,
                thickness = 1.dp
            )
        }

        /* 底部按钮 */
        AnimatedVisibility(
            visible = commodityBottomEntity.buttonList.isNotEmpty(),
            enter = fadeIn(),
        ) {
            if (commodityBottomEntity.buttonList.any { it == CommodityButtonType.BUY_NOT_SUPPORTED }) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(color = Color.White)
                        .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = lego_design_color_background_gray_3, shape = RoundedCornerShape(4.dp)),
                    ) {
                        LegoText(
                            text = "商品不支持购买",
                            attribute = lego_design_label_01_500,
                            color = lego_design_color_text_icon_black_5,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .height(56.dp)
                        .background(color = Color.White)
                        .padding(vertical = lego_design_spacing_xs)
                        .padding(start = lego_design_spacing_xxs, end = lego_design_spacing_m),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        val context = LocalContext.current
                        commodityMaterialViewModel.collectStateTag.observeAsState()

                        /* 收藏 */
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(space = lego_design_spacing_xxxs),
                            modifier = Modifier
                                .width(48.dp)
                                .clickable {
                                    LoginJumpUtils.isLoginJump(context) {
                                        commodityMaterialViewModel.toggleCollectStatus()
                                    }
                                }
                        ) {
                            Icon(
                                imageVector = if (commodityBottomEntity.collected) Lego.Filled.Save() else Lego.Line.Save(),
                                contentDescription = null,
                                tint = if (commodityBottomEntity.collected) lego_design_color_background_brand_tertiary_6 else lego_design_color_text_icon_black_1,
                                modifier = Modifier
                                    .size(20.dp)
                            )

                            LegoText(
                                text = if (commodityBottomEntity.collected) "已收藏" else "收藏",
                                attribute = lego_design_label_05_400,
                                color = lego_design_color_text_icon_black_3,
                                modifier = Modifier
                            )
                        }

                        /* 客服 */
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(space = lego_design_spacing_xxxs),
                            modifier = Modifier
                                .clickable {
                                    LoginJumpUtils.isLoginJump(context) {
                                        val data = GoodsBean().apply {
                                            this.spuName = commodityMaterialViewModel.spuName.value
                                            this.spuCode = commodityMaterialViewModel.spuCode.value
                                            this.spuType = commodityMaterialViewModel.spuType.value
                                            this.imgUrl = commodityMaterialViewModel.productImgUrl.value
                                            this.salePrice = if (commodityMaterialViewModel.minPrice.doubleValue == commodityMaterialViewModel.maxPrice.doubleValue) {
                                                commodityMaterialViewModel.minPrice.doubleValue.toString()
                                            } else {
                                                String.format(Locale.CHINA, "%.2f~%.2f", commodityMaterialViewModel.minPrice.doubleValue, commodityMaterialViewModel.maxPrice.doubleValue)
                                            }

                                            if (1 == commodityMaterialViewModel.spuType.value) {
                                                this.describe = String.format(
                                                    Locale.CHINA,
                                                    "%s\u0020%s",
                                                    commodityMaterialViewModel.authorList.joinToString(",") { it.name },
                                                    commodityMaterialViewModel.pressName.value
                                                )
                                            }
                                        }

                                        SisypheRobotUtil().setGoodDetail(context, data)
                                    }
                                }
                        ) {
                            Icon(
                                imageVector = Lego.Default.Customer(),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = lego_design_color_text_icon_black_1
                            )

                            LegoText(
                                text = "客服",
                                attribute = lego_design_label_05_400,
                                color = lego_design_color_text_icon_black_3
                            )
                        }

                        /* 购物车 */
                        Box(
                            modifier = Modifier
                                .padding(start = lego_design_spacing_xs)
                                .onGloballyPositioned {
                                    commodityMaterialViewModel.syncShoppingCartPosition(it.positionInWindow())
                                }
                                .clickable {
                                    LoginJumpUtils.isLoginJump(context) {
                                        ARouter
                                            .getInstance()
                                            .build(Router.ActivityScope.shoppingCart)
                                            .navigation()
                                    }
                                }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(space = lego_design_spacing_xxxs),
                            ) {
                                Icon(
                                    imageVector = Lego.Default.ShoppingCart(),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = lego_design_color_text_icon_black_1
                                )

                                LegoText(
                                    text = "购物车",
                                    attribute = lego_design_label_05_400,
                                    color = lego_design_color_text_icon_black_3
                                )
                            }

                            val shoppingCartCount by remember { commodityMaterialViewModel.shoppingCartCount }

                            androidx.compose.animation.AnimatedVisibility(
                                visible = 0 < shoppingCartCount,
                                modifier = Modifier
                                    .offset(
                                        x = when (shoppingCartCount) {
                                            in 1..9 -> 4.dp
                                            in 10..99 -> 8.dp
                                            else -> 8.dp
                                        },
                                        y = (-4).dp
                                    )
                                    .align(Alignment.TopEnd),
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                LegoText(
                                    text = if (shoppingCartCount in 1..99) shoppingCartCount.toString() else "99+",
                                    attribute = lego_design_label_04_400,
                                    color = lego_design_color_text_icon_white_1,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .height(16.dp)
                                        .background(color = lego_design_color_text_icon_brand_tertiary, shape = CircleShape)
                                        .border(width = 1.dp, color = Color.White, shape = CircleShape)
                                        .padding(horizontal = lego_design_spacing_xxs)
                                )
                            }
                        }
                    }

                    /* 操作按钮 */
                    Row(
                        modifier = Modifier
                            .padding(start = lego_design_spacing_m)
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        val context = LocalContext.current
                        commodityBottomEntity.buttonList.forEach {
                            when (it) {
                                CommodityButtonType.CART -> {
                                    CommodityMaterialAddShoppingCartComponent(
                                        enable = true,
                                        modifier = Modifier
                                    ) {
                                        LoginJumpUtils.isLoginJump(context) {
                                            onAddShoppingCartClick()
                                        }
                                    }
                                }

                                CommodityButtonType.SUBSCRIBE_PRESALE -> {
                                    CommodityMaterialSubscribePreSaleComponent(
                                        modifier = Modifier
                                    ) {
                                        LoginJumpUtils.isLoginJump(context) {
                                            commodityMaterialViewModel.showOnSubscribedDialog()
                                        }
                                    }
                                }

                                CommodityButtonType.SUBSCRIBED_PRESALE -> {
                                    CommodityMaterialSubscribedPreSaleComponent(
                                        modifier = Modifier
                                    ) {
                                        LoginJumpUtils.isLoginJump(context) {
                                            commodityMaterialViewModel.showOnCancelSubscribedDialog()
                                        }
                                    }
                                }

                                CommodityButtonType.BUY_PRESALE -> {
                                    CommodityMaterialBuyPreSaleComponent(
                                        modifier = Modifier
                                    ) {
                                        LoginJumpUtils.isLoginJump(context) {
                                            onPurchaseClick()
                                        }
                                    }
                                }

                                CommodityButtonType.PRESALE_SOLD_OUT -> {
                                    CommodityMaterialPreSaleSoldOutComponent()
                                }

                                CommodityButtonType.ARRIVAL_REMINDER -> {
                                    commodityMaterialViewModel.remindReplenishStockTag.observeAsState()
                                    CommodityMaterialArrivalReminderComponent(modifier = Modifier) {
                                        LoginJumpUtils.isLoginJump(context) {
                                            commodityMaterialViewModel.doRemindReplenishStock()
                                        }
                                    }
                                }

                                CommodityButtonType.BUY_NOW -> {
                                    CommodityMaterialBuyNowComponent(
                                        enable = true,
                                        modifier = Modifier
                                    ) {
                                        LoginJumpUtils.isLoginJump(context) {
                                            onPurchaseClick()
                                        }
                                    }
                                }

                                CommodityButtonType.BUY_NOT_SUPPORTED -> {}

                                CommodityButtonType.SECKILL_IN_PROGRESS -> {
                                    CommodityMaterialSecKillInProgressComponent(modifier = Modifier) {
                                        val secKillInfo = commodityBottomEntity.secKillInfo
                                        if (null != secKillInfo) {
                                            jumpNewAction(
                                                linkType = secKillInfo.linkType,
                                                skipValue = secKillInfo.skipValue,
                                                sourceName = "商品详情",
                                            )
                                        }
                                    }
                                }

                                CommodityButtonType.CART_DISABLED -> {
                                    CommodityMaterialAddShoppingCartComponent(
                                        enable = false,
                                        modifier = Modifier
                                    )
                                }

                                CommodityButtonType.BUY_NOW_DISABLED -> {
                                    CommodityMaterialBuyNowComponent(
                                        enable = false,
                                        modifier = Modifier
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 加入购物车按钮组件
 */
@Composable
private fun RowScope.CommodityMaterialAddShoppingCartComponent(
    modifier: Modifier = Modifier,
    enable: Boolean,
    onAddCartClick: () -> Unit = {}
) {
    LegoTextButton(
        contentStr = "加入购物车",
        color = if (enable) lego_design_color_text_icon_brand_tertiary else lego_design_color_background_brand_tertiary_3,
        align = Alignment.Center,
        attribute = lego_design_label_02_500,
        modifier = modifier
            .weight(1f)
            .height(40.dp)
            .background(
                color = if (enable) lego_design_color_background_brand_tertiary_1 else lego_design_color_background_brand_tertiary_1,
                shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
            )
    ) {
        onAddCartClick()
    }
}

/**
 * 立即购买
 */
@Composable
private fun RowScope.CommodityMaterialBuyNowComponent(
    modifier: Modifier = Modifier,
    enable: Boolean,
    onBuyClick: () -> Unit = {}
) {
    LegoTextButton(
        contentStr = "立即购买",
        color = Color.White,
        align = Alignment.Center,
        attribute = lego_design_label_02_500,
        modifier = modifier
            .weight(1f)
            .height(40.dp)
            .background(
                color = if (enable) lego_design_color_text_icon_brand_tertiary else lego_design_color_background_brand_tertiary_3,
                shape = RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)
            )
    ) {
        onBuyClick()
    }
}

/**
 * 预售购买
 */
@Composable
private fun RowScope.CommodityMaterialBuyPreSaleComponent(
    modifier: Modifier = Modifier,
    onPreSaleClick: () -> Unit
) {
    LegoTextButton(
        contentStr = "预售购买",
        color = Color.White,
        align = Alignment.Center,
        attribute = lego_design_label_02_500,
        modifier = modifier
            .weight(1f)
            .height(40.dp)
            .background(color = lego_design_color_text_icon_brand_tertiary, shape = RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
    ) {
        onPreSaleClick()
    }
}

/**
 * 预售未订阅开售通知组件
 */
@Composable
private fun CommodityMaterialSubscribePreSaleComponent(
    modifier: Modifier = Modifier,
    onSubscribeClick: () -> Unit
) {
    LegoTextButton(
        contentStr = "订阅开售通知",
        color = Color.White,
        align = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(color = lego_design_color_text_icon_brand_primary, shape = RoundedCornerShape(4.dp))
    ) {
        onSubscribeClick()
    }
}

/**
 * 预售已订阅开售通知组件
 */
@Composable
private fun CommodityMaterialSubscribedPreSaleComponent(
    modifier: Modifier = Modifier,
    onSubscribeClick: () -> Unit
) {
    LegoTextButton(
        contentStr = "已订阅",
        color = lego_design_color_text_icon_black_5,
        align = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(color = lego_design_color_background_gray_3, shape = RoundedCornerShape(4.dp))
    ) {
        onSubscribeClick()
    }
}

/**
 * 预售售罄
 */
@Composable
private fun CommodityMaterialPreSaleSoldOutComponent() {
    LegoTextButton(
        contentStr = "预售已售罄",
        color = lego_design_color_text_icon_black_5,
        align = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(color = lego_design_color_background_gray_3, shape = RoundedCornerShape(4.dp))
    ) {

    }
}

/**
 * 到货提醒
 */
@Composable
private fun CommodityMaterialArrivalReminderComponent(
    modifier: Modifier = Modifier,
    doRemindReplenishStock: () -> Unit
) {
    LegoTextButton(
        contentStr = "到货提醒",
        color = Color.White,
        align = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(color = lego_design_color_background_brand_primary_6, shape = RoundedCornerShape(4.dp))
    ) {
        doRemindReplenishStock()
    }
}

/**
 * 秒杀中
 */
@Composable
private fun CommodityMaterialSecKillInProgressComponent(
    modifier: Modifier = Modifier,
    onSecKill: () -> Unit
) {
    LegoTextButton(
        contentStr = "商品正在秒杀，去看看",
        color = Color.White,
        align = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(color = lego_design_color_background_brand_primary_6, shape = RoundedCornerShape(4.dp))
    ) {
        onSecKill()
    }
}