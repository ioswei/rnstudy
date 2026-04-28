package com.sisyphe.mobile.commodity

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.TextButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoImage
import com.lego.basic.LegoPriceText
import com.lego.basic.LegoResizeAutoFillImage
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_background_brand_tertiary_6
import com.lego.design.lego_design_color_background_gray_4
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_brand_secondary
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_06_400
import com.lego.design.lego_design_price_05_600
import com.lego.design.lego_design_price_07_600
import com.lego.design.lego_design_price_large_600
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_04_500
import com.lego.design.lego_design_title_05_400
import com.lego.design.lego_design_title_serif_01_600
import com.lego.design.lego_design_title_serif_04_600
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.framework.view.hybrid.SisypheX5WebView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.GoodsSimilarityEntity
import com.sisyphe.gaea.pojo.request.BrandDetailFilterType
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.gaea.pojo.response.CommodityAdvEntity
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity.GiftProductInfo
import com.sisyphe.gaea.pojo.response.CommodityClassifyEntity.CommodityCategoryEntity
import com.sisyphe.gaea.pojo.response.CommodityLabelType
import com.sisyphe.gaea.pojo.response.CommodityNameEntity
import com.sisyphe.gaea.pojo.response.CommodityPromiseEntity
import com.sisyphe.gaea.pojo.response.CommodityRankEntity
import com.sisyphe.gaea.pojo.response.CommodityRichTextEntity
import com.sisyphe.gaea.pojo.response.CommoditySalePropertiesEntity
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.SISWeb
import com.sisyphe.webview.x5.webclient.DefaultSISX5WebChromeClient
import com.sisyphe.webview.x5.webclient.DefaultSISX5WebViewClient
import com.sisyphe.webview.x5.webview.DefaultSISX5WebView
import com.tencent.smtt.sdk.WebView
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

/**
 * 价格&营销标签
 */
@Composable
fun P(
    modifier: Modifier = Modifier,
    commodityBasicEntity: CommodityBasicEntity,
    commodityMaterialViewModel: CommodityMaterialViewModel,
) {
    Column(modifier = modifier) {
        /* 价格 */
        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            LegoPriceText(
                price = commodityBasicEntity.productPrice.minSalePrice,
                symbolAttribute = lego_design_price_05_600,
                integerAttribute = lego_design_price_large_600,
                decimalAttribute = lego_design_price_05_600,
                color = lego_design_color_text_icon_brand_tertiary,
                symbolBottomDp = 3.dp,
                decimalBottomDp = 3.dp
            )

            if (commodityBasicEntity.productPrice.minSalePrice != commodityBasicEntity.productPrice.maxSalePrice) {
                LegoText(
                    text = "~",
                    attribute = lego_design_price_05_600,
                    color = lego_design_color_text_icon_brand_tertiary,
                    modifier = Modifier
                        .padding(bottom = 3.dp)
                        .padding(horizontal = lego_design_spacing_xxs)
                        .align(Alignment.Bottom)
                )

                LegoPriceText(
                    price = commodityBasicEntity.productPrice.maxSalePrice,
                    symbolAttribute = lego_design_price_05_600,
                    integerAttribute = lego_design_price_large_600,
                    decimalAttribute = lego_design_price_05_600,
                    color = lego_design_color_text_icon_brand_tertiary,
                    symbolBottomDp = 3.dp,
                    decimalBottomDp = 3.dp
                )
            }

            val guideTextList = commodityBasicEntity.rollingCopyList
            if (guideTextList.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .padding(start = lego_design_spacing_xs)
                        .align(Alignment.Bottom)
                        .padding(bottom = 3.dp)
                ) {
                    var currentIndex by remember { mutableIntStateOf(0) }

                    /* 大于 1 条时才轮播 */
                    if (1 < guideTextList.size) {
                        LaunchedEffect(Unit) {
                            while (true) {
                                delay(5000L)
                                currentIndex = (currentIndex + 1) % guideTextList.size
                            }
                        }
                    }

                    guideTextList.forEachIndexed { index, guideText ->
                        androidx.compose.animation.AnimatedVisibility(
                            visible = index == currentIndex,
                            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it })
                        ) {
                            LegoText(
                                text = guideText,
                                attribute = lego_design_label_03_400,
                                color = lego_design_color_text_icon_black_1,
                                modifier = Modifier
                            )
                        }
                    }
                }
            }
        }

        /* 营销标签 */
        val labelList = remember { commodityMaterialViewModel.labelList }
        val context = LocalContext.current
        AnimatedVisibility(
            visible = labelList.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LazyRow(
                modifier = Modifier
                    .padding(top = lego_design_spacing_xxs, bottom = lego_design_spacing_xxs)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs)
            ) {
                items(items = labelList) { labelEntity ->
                    when (labelEntity.type) {
                        CommodityLabelType.PRESALE -> {
                            LegoText(
                                text = labelEntity.showText,
                                attribute = lego_design_label_03_400,
                                color = Color.White,
                                modifier = Modifier
                                    .background(
                                        color = lego_design_color_text_icon_brand_tertiary,
                                        shape = RoundedCornerShape(2.dp)
                                    )
                                    .padding(horizontal = lego_design_spacing_xxs)
                            )
                        }

                        CommodityLabelType.COUPON -> {
                            commodityMaterialViewModel.receiveCouponTag.observeAsState()

                            Row(
                                horizontalArrangement = Arrangement.Start,
                                modifier = Modifier
                                    .alpha(alpha = if (labelEntity.receive) .5f else 1f)
                                    .clickable {
                                        LoginJumpUtils.isLoginJump(context) {
                                            if (!labelEntity.receive) {
                                                commodityMaterialViewModel.receiveCoupon(labelEntity.code)
                                            }

                                            ARouter
                                                .getInstance()
                                                .build(Router.ActivityScope.goodsPreferentialDetailActivity)
                                                .withString(CommonConstant.BundleKey.GOODS_ACTIVITY_CODE, labelEntity.code)
                                                .navigation()
                                        }
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(18.dp)
                                        .background(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color(0xFFFF6D43),
                                                    Color(0xFFF91313),
                                                ),
                                            ),
                                            shape = RoundedCornerShape(topStart = 2.dp, bottomStart = 2.dp)
                                        ),
                                ) {
                                    LegoText(
                                        text = labelEntity.showText,
                                        attribute = lego_design_label_03_400,
                                        color = Color(0xFFFBE3BD),
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .padding(horizontal = lego_design_spacing_xxs)
                                    )
                                }

                                Image(
                                    imageVector = ImageVector.vectorResource(R.drawable.ic_commodity_receive_right),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(18.dp),
                                    contentScale = ContentScale.FillBounds,
                                )

                                /* 领取按钮 */
                                Box(
                                    modifier = Modifier
                                        .height(18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        imageVector = ImageVector.vectorResource(id = if (labelEntity.receive) R.drawable.ic_commodity_received else R.drawable.ic_commodity_receive),
                                        contentDescription = null,
                                        contentScale = ContentScale.FillBounds,
                                        modifier = Modifier
                                            .fillMaxSize(),
                                    )
                                    LegoText(
                                        text = if (labelEntity.receive) "已领" else "领",
                                        attribute = lego_design_label_03_400,
                                        color = if (labelEntity.receive) Color(0xFFFA1916) else Color(0xFFFA1916),
                                        modifier = Modifier
                                            .fillMaxSize()
                                    )
                                }
                            }
                        }

                        CommodityLabelType.CONDITION -> {
                            LegoText(
                                text = labelEntity.showText,
                                attribute = lego_design_label_03_400,
                                color = lego_design_color_text_icon_brand_tertiary,
                                modifier = Modifier
                                    .background(color = Color.White, shape = RoundedCornerShape(2.dp))
                                    .border(
                                        width = 1.dp,
                                        color = lego_design_color_background_brand_tertiary_6,
                                        shape = RoundedCornerShape(2.dp)
                                    )
                                    .padding(horizontal = lego_design_spacing_xxs)
                                    .clickable {
                                        LoginJumpUtils.isLoginJump(context) {
                                            ARouter
                                                .getInstance()
                                                .build(Router.ActivityScope.goodsPreferentialDetailActivity)
//                                        .withParcelable(CommonConstant.BundleKey.GOODS_ACTIVITY, goodsActivityEntity)
                                                .withString(CommonConstant.BundleKey.GOODS_ACTIVITY_CODE, labelEntity.code)
                                                .navigation()
                                        }
                                    }
                            )
                        }

                        CommodityLabelType.UNDEFINED -> {}
                    }
                }
            }
        }
    }
}

/**
 * 标题&副标题
 */
@Composable
fun T(
    modifier: Modifier = Modifier,
    commodityNameEntity: CommodityNameEntity
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs)
    ) {
        val title = commodityNameEntity.title
        if (title.isNotEmpty()) {
            LegoText(
                text = title,
                attribute = lego_design_title_serif_01_600,
                color = lego_design_color_text_icon_black_1,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier,
            )
        }

        val subTitle = commodityNameEntity.recommendText
        if (subTitle.isNotEmpty()) {
            LegoText(
                text = subTitle,
                attribute = lego_design_body_02_400,
                color = lego_design_color_text_icon_black_3,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 排行榜
 */
@Composable
fun B(
    modifier: Modifier = Modifier,
    commodityRankEntity: CommodityRankEntity
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .clickable {
                when (val rankType = commodityRankEntity.rankType) {
                    //实时趋势榜
                    BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL -> {
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.hotBrandDetailActivity)
                            .withSerializable(CommonConstant.BundleKey.RANK_TYPE, rankType)
                            .navigation()
                    }

                    //一周趋势榜
                    BookDetailBrandResponse.BookDetailBrandEntity.RankType.WEEK -> {
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.hotBrandDetailActivity)
                            .withSerializable(CommonConstant.BundleKey.RANK_TYPE, rankType)
                            .navigation()
                    }

                    //新书榜
                    BookDetailBrandResponse.BookDetailBrandEntity.RankType.NEW -> {
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.newBookBrandDetailActivity)
                            .withBoolean(CommonConstant.BundleKey.CATEGORY_RANK_FROM_STORE_DETAIL, true)
                            .apply {
                                if (commodityRankEntity.categoryCode.isNotEmpty()) {
                                    withString(CommonConstant.BundleKey.CATEGORY_CODE, commodityRankEntity.categoryCode)
                                }
                            }
                            .navigation()
                    }

                    //分类-畅销总榜（category code = BR 为文创）
                    BookDetailBrandResponse.BookDetailBrandEntity.RankType.CATEGORY -> {
                        if ("BR" == commodityRankEntity.categoryCode) {
                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.culturalMuseumBrandDetailActivity)
                                .withSerializable(CommonConstant.BundleKey.CATEGORY_CURRENT_FILTER, BrandDetailFilterType.WEEK)
                                .navigation()
                        } else {
                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.categoryBrandDetailActivity)
                                .withBoolean(CommonConstant.BundleKey.CATEGORY_RANK_FROM_STORE_DETAIL, true)
                                .withString(CommonConstant.BundleKey.CATEGORY_CODE, commodityRankEntity.categoryCode)
                                .navigation()
                        }
                    }

                    //文创榜
                    BookDetailBrandResponse.BookDetailBrandEntity.RankType.CULTURAL -> {
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.culturalMuseumBrandDetailActivity)
                            .withSerializable(CommonConstant.BundleKey.CATEGORY_CURRENT_FILTER, BrandDetailFilterType.WEEK)
                            .navigation()
                    }

                    else -> {}
                }
            }
    ) {
        Image(
            painter = painterResource(R.mipmap.ic_bank_bg),
            contentDescription = null,
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(4.dp))
        )

        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = lego_design_spacing_xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_commodity_material_brand_left),
                contentDescription = null,
                tint = lego_design_color_text_icon_brand_secondary,
                modifier = Modifier
            )
            LegoText(
                text = commodityRankEntity.name,
                attribute = lego_design_label_02_500,
                color = lego_design_color_text_icon_brand_secondary,
                modifier = Modifier
            )
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_commodity_material_brand_right),
                contentDescription = null,
                tint = lego_design_color_text_icon_brand_secondary,
                modifier = Modifier
            )
            LegoText(
                text = "第${commodityRankEntity.ranking}名",
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_brand_secondary,
                modifier = Modifier.padding(start = lego_design_spacing_xxs)
            )
        }

        Icon(
            imageVector = Lego.Default.ArrowRight(),
            contentDescription = null,
            tint = lego_design_color_text_icon_black_4,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = lego_design_spacing_s)
                .size(16.dp)
        )
    }
}

/**
 * 规格&作者&出版社
 */
@Composable
fun A(
    modifier: Modifier = Modifier,
    commoditySalePropertiesEntity: CommoditySalePropertiesEntity,
    commodityMaterialViewModel: CommodityMaterialViewModel,
    onSwitchProperties: () -> Unit = {},
    onGiftClick: (GiftProductInfo) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
        modifier = modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
            .padding(lego_design_spacing_s)
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                onSwitchProperties()
            }
    ) {
        var maxWidth by remember { mutableStateOf(0.dp) }
        var secondAnchorWidth by remember { mutableStateOf(0.dp) }

        val giftProductInfo by remember { commodityMaterialViewModel.giftProductInfo }
        giftProductInfo?.apply {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = arrayListOf(
                                Color(0xFFFCF2F2),
                                Color(0x29F2F2F2),
                            )
                        ),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .clickable {
                        giftProductInfo?.apply {
                            onGiftClick(this)
                        }
                    }
            ) {
                Image(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_gift_icon),
                    contentDescription = null,
                    contentScale = ContentScale.FillHeight,
                    modifier = Modifier
                )

                LegoText(
                    text = showText,
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_brand_tertiary,
                    modifier = Modifier
                )

                Icon(
                    imageVector = Lego.Default.ChevronRight(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_brand_tertiary,
                    modifier = Modifier
                        .size(12.dp)
                )
            }
        }

        /* 规格 */
        if (1 < commoditySalePropertiesEntity.skuInfo.count) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val density = LocalDensity.current
                    LegoText(
                        text = "选择",
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_4,
                        modifier = if (0.dp == maxWidth) {
                            Modifier
                                .onGloballyPositioned {
                                    with(density) {
                                        secondAnchorWidth = it.size.width.toDp()
                                    }
                                }
                        } else {
                            Modifier
                                .width(maxWidth)
                        }
                    )

                    LegoText(
                        text = "已选\u0020${commoditySalePropertiesEntity.skuInfo.checkedSkuName}",
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(start = lego_design_spacing_xs)
                            .weight(1f)
                    )

                    LegoText(
                        text = "共${commoditySalePropertiesEntity.skuInfo.count}个规格可选",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_4,
                        modifier = Modifier
                            .padding(end = lego_design_spacing_xs)
                    )
                }

                Icon(
                    imageVector = Lego.Default.ArrowRight(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_black_4,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (commoditySalePropertiesEntity.skuInfo.imageList.isNotEmpty() && 1 < commoditySalePropertiesEntity.skuInfo.count) {
            /* 规格列表 */
            LazyRow(
                modifier = Modifier
                    .padding(start = if (0.dp == maxWidth) secondAnchorWidth + lego_design_spacing_xs else maxWidth + lego_design_spacing_xs)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs)
            ) {
                items(commoditySalePropertiesEntity.skuInfo.imageList) {
                    LegoImage(
                        model = it,
                        modifier = Modifier
                            .width(24.dp.actualWidth())
                            .aspectRatio(24f / 36f),
                        placeholder = painterResource(
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        ),

                        error = painterResource(
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        ),
                    )
                }
            }
        }

        /* 作者和出版社都没有的情况下不出现分割线 */
        if (1 < commoditySalePropertiesEntity.skuInfo.count && (commoditySalePropertiesEntity.authorList.isNotEmpty() || null != commoditySalePropertiesEntity.pressInfo)) {
            HorizontalDivider(
                thickness = .5.dp,
                color = lego_design_color_line_gray_2,
            )
        }

        /* 作者 */
        if (commoditySalePropertiesEntity.authorList.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (1 == commoditySalePropertiesEntity.authorList.size) {
                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.authorDetail)
                                .withString(
                                    CommonConstant.BundleKey.AUTHOR_CODE,
                                    commoditySalePropertiesEntity.authorList[0].code
                                )
                                .navigation()
                        } else if (1 < commoditySalePropertiesEntity.authorList.size) {
                            commodityMaterialViewModel.showAuthorDialog()
                        }
                    },
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegoText(
                        text = "作者",
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_4,
                        modifier = if (0.dp == maxWidth) {
                            Modifier
                        } else {
                            Modifier
                                .width(maxWidth)
                        }
                    )

                    LegoText(
                        text = commoditySalePropertiesEntity.authorList.joinToString("，") { it.name },
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_2,
                        modifier = Modifier.padding(start = lego_design_spacing_xs),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    LaunchedEffect(Unit) {
                        commodityMaterialViewModel.syncAuthorList(commoditySalePropertiesEntity.authorList)
                    }
                }

                Icon(
                    imageVector = Lego.Default.ArrowRight(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_black_4,
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.CenterVertically)
                )
            }
        }

        /* 出版社 */
        if (null != commoditySalePropertiesEntity.pressInfo) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        commodityMaterialViewModel.showPressDialog()
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                ) {
                    val density = LocalDensity.current
                    LegoText(
                        text = "出版社",
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_4,
                        modifier = Modifier.onGloballyPositioned {
                            with(density) {
                                maxWidth = it.size.width.toDp()
                            }
                        }
                    )

                    LegoText(
                        text = commoditySalePropertiesEntity.pressInfo?.name ?: "",
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(start = lego_design_spacing_xs)
                            .weight(1f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                ) {
                    LegoText(
                        text = "更多出版信息",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_4,
                        modifier = Modifier
                            .padding(end = lego_design_spacing_xs)
                            .align(Alignment.CenterVertically)
                    )

                    Icon(
                        imageVector = Lego.Default.ArrowRight(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_4,
                        modifier = Modifier.size(16.dp)
                    )
                }

                SideEffect {
                    commodityMaterialViewModel.syncPressUrl(commoditySalePropertiesEntity.pressInfo?.h5Url ?: "")
                    commodityMaterialViewModel.syncPressName(commoditySalePropertiesEntity.pressInfo?.name ?: "")
                }
            }
        }
    }
}

/**
 * 门店组件
 */
@Composable
fun S(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    val onLocationPermission by remember { commodityMaterialViewModel.onLocationPermissionGranted }

    if (onLocationPermission) {
        val latAndLng by remember { commodityMaterialViewModel.latAndLng }
        if (0.0 < latAndLng.first && 0.0 < latAndLng.second) {
            /* 定位成功 */
            LocationSuccessComponent(
                modifier = modifier,
                commodityMaterialViewModel = commodityMaterialViewModel
            )
        } else if (0.0 == latAndLng.first && 0.0 == latAndLng.second) {
            /* 定位中 */
            InLocationComponent(modifier = modifier)
        } else {
            /* 定位失败 */
            LocationFailureComponent(
                modifier = modifier,
                commodityMaterialViewModel = commodityMaterialViewModel
            )
        }
    } else {
        /* 未获取到权限 */
        NoPermissionComponent(
            modifier = modifier,
            commodityMaterialViewModel = commodityMaterialViewModel
        )
    }

    LaunchedEffect(onLocationPermission) {
        snapshotFlow { onLocationPermission }
            .distinctUntilChanged()
            .filter { it }
            .collect {
                commodityMaterialViewModel.requestLocation()
            }
    }
}

/**
 * 定位成功展示门店信息组件
 */
@Composable
private fun LocationSuccessComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    commodityMaterialViewModel.tag.observeAsState()

    Box(
        modifier = modifier
            .padding(top = lego_design_spacing_s)
            .background(color = Color.White, shape = RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        /* 门店信息 */
        Column(
            modifier = modifier
                .padding(top = lego_design_spacing_s)
                .fillMaxSize()
        ) {
            /* 标题 */
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegoText(
                    text = "附近有货门店",
                    attribute = lego_design_title_04_500,
                    color = lego_design_color_text_icon_black_1
                )

                val storeList = remember { commodityMaterialViewModel.storeList }
                if (storeList.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            commodityMaterialViewModel.showMoreStoreDialog()
                        }
                    ) {
                        LegoText(
                            text = "更多门店",
                            attribute = lego_design_title_05_400,
                            color = lego_design_color_text_icon_black_3
                        )

                        Icon(
                            imageVector = Lego.Default.ArrowRight(),
                            contentDescription = null,
                            tint = lego_design_color_text_icon_black_4,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            val nearestStoreEntity by remember { commodityMaterialViewModel.nearestStoreEntity }
            if (null != nearestStoreEntity) {
                CommodityMaterialStoreComponent(
                    commodityMaterialViewModel = commodityMaterialViewModel,
                    storeEntity = nearestStoreEntity!!,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = lego_design_spacing_s)
                )
            } else {
                LegoText(
                    text = "附近门店暂无库存",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_4,
                    modifier = Modifier.padding(vertical = lego_design_spacing_xs)
                )
            }
        }
    }

    /* 请求门店信息 */
    LaunchedEffect(Unit) {
        commodityMaterialViewModel.requestStore()
    }
}

/**
 * 定位失败组件
 */
@Composable
private fun LocationFailureComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    Column(
        modifier = modifier
            .padding(top = lego_design_spacing_s)
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
            .padding(start = lego_design_spacing_s, end = lego_design_spacing_s, bottom = lego_design_spacing_s)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegoText(
                text = "附近有货门店",
                attribute = lego_design_title_04_500,
                color = lego_design_color_text_icon_black_1
            )

            TextButton(
                onClick = {
                    commodityMaterialViewModel.syncLatAndLng(0.0, 0.0)
                    commodityMaterialViewModel.requestLocation()
                },
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = Lego.Default.Refresh(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(end = lego_design_spacing_xxxs),
                    tint = lego_design_color_text_icon_brand_primary
                )
                LegoText(
                    text = "重新定位",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_brand_primary
                )
            }
        }

        Image(
            imageVector = ImageVector.vectorResource(R.drawable.ic_commodity_material_location_failure_icon),
            contentDescription = null,
            modifier = Modifier
                .width(72.dp.actualWidth())
                .aspectRatio(1f)
                .align(Alignment.CenterHorizontally)
        )

        LegoText(
            text = "定位失败",
            attribute = lego_design_label_03_400,
            color = lego_design_color_text_icon_black_4,
            modifier = Modifier
                .padding(top = 2.dp)
                .align(Alignment.CenterHorizontally)
        )
    }
}

/**
 * 定位中组件
 */
@Composable
private fun InLocationComponent(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .padding(top = lego_design_spacing_s)
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
            .padding(lego_design_spacing_s)
    ) {
        LegoText(
            text = "附近有货门店",
            attribute = lego_design_title_04_500,
            color = lego_design_color_text_icon_black_1
        )

        Image(
            imageVector = ImageVector.vectorResource(R.drawable.ic_commodity_material_location_failure_icon),
            contentDescription = null,
            modifier = Modifier
                .width(72.dp.actualWidth())
                .aspectRatio(1f)
                .align(Alignment.CenterHorizontally)
        )

        LegoText(
            text = "定位中",
            attribute = lego_design_label_03_400,
            color = lego_design_color_text_icon_black_4,
            modifier = Modifier
                .padding(top = 2.dp)
                .align(Alignment.CenterHorizontally)
        )
    }
}

/**
 * 未授权组件
 */
@Composable
private fun NoPermissionComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    Box(
        modifier = modifier
            .padding(top = lego_design_spacing_s)
            .background(color = Color.White, shape = RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.mipmap.ic_commodify_material_location_no_permission_bg),
            contentDescription = null,
            modifier = Modifier
                .matchParentSize(),
            contentScale = ContentScale.FillBounds
        )

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .padding(lego_design_spacing_s)
        ) {
            Column(
                modifier = Modifier
                    .padding(end = lego_design_spacing_xs)
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
            ) {
                LegoText(
                    text = "附近有货门店",
                    attribute = lego_design_title_04_500,
                    color = lego_design_color_text_icon_black_1
                )

                LegoText(
                    text = "授权位置信息可为您提供门店服务",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_4,
                    modifier = Modifier,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            TextButton(
                onClick = {
                    commodityMaterialViewModel.requestGrantLocationPermission()
                },
                contentPadding = PaddingValues(horizontal = 0.dp),
                modifier = Modifier
                    .align(Alignment.CenterVertically)
            ) {
                LegoText(
                    text = "去授权",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_brand_primary
                )

                Icon(
                    imageVector = Lego.Default.ArrowRight(),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = lego_design_spacing_xxs)
                        .size(16.dp),
                    tint = lego_design_color_text_icon_brand_primary
                )
            }
        }
    }
}

/**
 * 售后保障
 */
@Composable
fun Assure(
    modifier: Modifier = Modifier,
    commodityPromiseEntity: CommodityPromiseEntity,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                commodityMaterialViewModel.showPromiseDialog()
            },
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        itemsIndexed(commodityPromiseEntity.promiseInfoList) { index, item ->
            Row(
                modifier = Modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs)
            ) {
                if (0 != index) {
                    LegoText(
                        text = "·",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_3
                    )
                }

                if (item.support) {
                    Icon(
                        imageVector = Lego.Line.CheckCircle(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_3,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(
                        imageVector = Lego.Line.Report(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_3,
                        modifier = Modifier.size(16.dp)
                    )
                }

                LegoText(
                    text = item.title,
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        commodityMaterialViewModel.syncPromiseList(commodityPromiseEntity.promiseInfoList)
    }
}

/**
 * 广告位
 */
@Composable
fun Adv(
    modifier: Modifier = Modifier,
    commodityAdvEntity: CommodityAdvEntity
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(366f / 91f)
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
            .clip(RoundedCornerShape(4.dp))
            .clickable {
                jumpNewAction(
                    linkType = commodityAdvEntity.linkType,
                    skipValue = commodityAdvEntity.skipValue,
                    skipName = commodityAdvEntity.skipName,
                    subSkipType = commodityAdvEntity.subSkipType.toString(),
                    subSkipValue = commodityAdvEntity.subSkipValue
                )
            }
    ) {
        LegoImage(
            model = commodityAdvEntity.imgUrl,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillWidth
        )
    }
}

/**
 * 内嵌网页
 */
@Composable
fun W(
    modifier: Modifier = Modifier,
    commodityRichTextEntity: CommodityRichTextEntity,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    val localContext = LocalContext.current
    val webViewHeight by remember { commodityMaterialViewModel.webViewHeight }
    val density = LocalDensity.current

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .height(
                with(density) {
                    webViewHeight.toDp()
                }
            )
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
            .clip(RoundedCornerShape(4.dp)),
        factory = { context ->
            SisypheX5WebView(context)
        },
    ) { webView ->
        if (localContext is AppCompatActivity) {
            wrapWebContainer(activity = localContext, webView = webView)
        }
        webView.loadUrl(commodityRichTextEntity.h5Url.urlDecode())
    }
}

/**
 * 将 WebView 放入 Web 容器
 */
private fun wrapWebContainer(activity: AppCompatActivity, webView: SisypheX5WebView) {
    SISWeb.withX5(activity)
        .setWebView(DefaultSISX5WebView(webView))
        .setWebViewClient(webView.webViewClient as DefaultSISX5WebViewClient)
        .setWebChromeClient(webView.webChromeClient as DefaultSISX5WebChromeClient)
        .build().webViewHolder.webView as WebView
}

/**
 * 本书所属分类
 */
@Composable
fun C(
    commodityCategoryEntityList: List<CommodityCategoryEntity>,
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
            .padding(vertical = lego_design_spacing_s)
    ) {
        commodityMaterialViewModel.classifyProductListTag.observeAsState()
        val classifyProductList = remember { commodityMaterialViewModel.classifyProductList }

        if (classifyProductList.isNotEmpty()) {
            if (commodityCategoryEntityList.isNotEmpty()) {
                val spuType by remember { commodityMaterialViewModel.spuType }

                LegoText(
                    text = if (3 == spuType) "商品所属分类" else "本书所属分类",
                    attribute = lego_design_title_04_500,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier.padding(start = lego_design_spacing_s)
                )

                val categoryTree = commodityCategoryEntityList.joinToString(separator = "/") { it.categoryName }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable {
                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.productCategoryList)
                                .withString(
                                    CommonConstant.BundleKey.CATEGORY_CODE,
                                    commodityCategoryEntityList.last().categoryCode
                                )
                                .navigation()
                        }
                ) {
                    LegoText(
                        text = categoryTree,
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_1,
                        modifier = Modifier.padding(start = lego_design_spacing_s, top = lego_design_spacing_xxxs),
                    )

                    Icon(
                        imageVector = Lego.Default.ArrowRight(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_4,
                        modifier = Modifier
                            .padding(start = lego_design_spacing_xxs)
                            .size(16.dp)
                    )
                }
            }

            LazyRow(
                modifier = Modifier
                    .padding(top = lego_design_spacing_s)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
                contentPadding = PaddingValues(horizontal = lego_design_spacing_s)
            ) {
                items(classifyProductList) {
                    CommodityMaterialProductComponent(goodsEntity = it, commodityMaterialViewModel = commodityMaterialViewModel)
                }
            }
        }

        LaunchedEffect(Unit) {
            commodityMaterialViewModel.doRequestClassifyProductList(commodityCategoryEntityList)
        }
    }
}

/**
 * 相关推荐
 */
@Composable
fun Recommend(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    commodityMaterialViewModel.recommendProductListTag.observeAsState()
    val recommendProductList = remember { commodityMaterialViewModel.recommendProductList }

    if (recommendProductList.isNotEmpty()) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                .padding(vertical = lego_design_spacing_s)
        ) {
            LegoText(
                text = "相关推荐",
                attribute = lego_design_title_04_500,
                color = lego_design_color_text_icon_black_1,
                modifier = Modifier.padding(start = lego_design_spacing_s)
            )

            LazyRow(
                modifier = Modifier
                    .padding(top = lego_design_spacing_s)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
                contentPadding = PaddingValues(horizontal = lego_design_spacing_s)
            ) {
                items(recommendProductList) {
                    CommodityMaterialProductComponent(goodsEntity = it, commodityMaterialViewModel = commodityMaterialViewModel)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        commodityMaterialViewModel.doRequestRecommendProductList()
    }
}

@Composable
private fun CommodityMaterialProductComponent(
    modifier: Modifier = Modifier,
    goodsEntity: GoodsEntity,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    val spuType by remember { commodityMaterialViewModel.spuType }
    Column(
        modifier = modifier
            .width(100.dp.actualWidth())
            .clickable {
                jumpGoodsDetails(spuCode = goodsEntity.spuCode)
            }
    ) {
        LegoResizeAutoFillImage(
            model = goodsEntity.appImgUrl,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (3 == spuType) 1f else 100f / 150f)
                .background(color = Color.White)
                .border(
                    width = 1.dp,
                    color = lego_design_color_background_gray_4.copy(alpha = .5f)
                ),
            resize = 100.dp.actualWidth(),
            placeholder = painterResource(if (3 == spuType) R.mipmap.lib_framework_ic_book_default_two else R.mipmap.lib_framework_pld_product),
            error = painterResource(if (3 == spuType) R.mipmap.lib_framework_ic_book_default_two else R.mipmap.lib_framework_pld_product),
        )

        LegoText(
            text = goodsEntity.appShowName ?: goodsEntity.spuName,
            attribute = lego_design_title_serif_04_600,
            color = lego_design_color_text_icon_black_1,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            modifier = Modifier.padding(top = lego_design_spacing_xs)
        )

        Row(
            modifier = Modifier
                .padding(top = lego_design_spacing_xxxs),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegoPriceText(
                price = goodsEntity.salePrice,
                symbolAttribute = lego_design_price_07_600,
                integerAttribute = lego_design_price_05_600,
                decimalAttribute = lego_design_price_07_600,
                color = lego_design_color_text_icon_brand_tertiary,
                symbolBottomDp = 0.5.dp,
                decimalBottomDp = 0.5.dp
            )

            if (goodsEntity.salePrice < goodsEntity.standardPrice) {
                LegoText(
                    text = "¥${goodsEntity.standardPrice}",
                    attribute = lego_design_label_06_400,
                    color = lego_design_color_text_icon_black_4,
                    modifier = Modifier.padding(start = lego_design_spacing_xxs),
                    textDecoration = TextDecoration.LineThrough
                )
            }
        }
    }
}

@Composable
private fun CommodityMaterialProductComponent(
    modifier: Modifier = Modifier,
    goodsEntity: GoodsSimilarityEntity,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    Column(
        modifier = modifier
            .width(100.dp.actualWidth())
            .clickable {
                jumpGoodsDetails(spuCode = goodsEntity.spuCode)
            }
    ) {
        val spuType by remember { commodityMaterialViewModel.spuType }
        LegoResizeAutoFillImage(
            model = goodsEntity.appImgUrl,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (3 == spuType) 1f else 100f / 150f)
                .background(color = Color.White)
                .border(
                    width = 1.dp,
                    color = lego_design_color_background_gray_4.copy(alpha = .5f)
                ),
            resize = 100.dp.actualWidth(),
            placeholder = painterResource(if (3 == spuType) R.mipmap.lib_framework_ic_book_default_two else R.mipmap.lib_framework_pld_product),
            error = painterResource(if (3 == spuType) R.mipmap.lib_framework_ic_book_default_two else R.mipmap.lib_framework_pld_product),
        )

        LegoText(
            text = goodsEntity.appShowName,
            attribute = lego_design_title_serif_04_600,
            color = lego_design_color_text_icon_black_1,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            modifier = Modifier.padding(top = lego_design_spacing_xs)
        )
    }
}