package com.sisyphe.mobile.activity.shop_around.view

import android.annotation.SuppressLint
import android.app.Application
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_body_04_400
import com.lego.design.lego_design_color_background_gray_1
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_brand_secondary
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_price_04_600
import com.lego.design.lego_design_price_05_400
import com.lego.design.lego_design_price_05_600
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_serif_02_600
import com.lego.design.lego_design_title_serif_04_600
import com.lego.design.lego_design_title_serif_05_600
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.VibratorUtils
import com.sisyphe.gaea.pojo.request.BrandDetailFilterType
import com.sisyphe.gaea.pojo.request.ShopAroundDetailCollectRequest
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.gaea.pojo.response.ShopAroundResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.TextureShader
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundDetailViewModel
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundHomeViewModel
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel
import com.sisyphe.mobile.commodity.MediaEntity
import com.sisyphe.mobile.commodity.MediaEntity.MediaTypeEnum
import com.sisyphe.mobile.commodity.TextureShaderViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 逛店首页重磅推荐书封
 */
@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun ShopAroundHeavyRecommendHead(
    application: Application,
    shopAroundHomeViewModel: ShopAroundHomeViewModel = viewModel()
) {

    val heavyRecommend = remember {
        shopAroundHomeViewModel.heavyRecommend
    }

    val title = remember {
        heavyRecommend.value.title
    }

    if (title.value.isNotBlank()) {
        Box(
            modifier = Modifier
        ) {
            Row {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(80f / 120f)
                        .padding(bottom = lego_design_spacing_xxs)
                ) {

                    val backGround = remember {
                        shopAroundHomeViewModel.heavyRecommendHead
                    }

                    val imgUrl = heavyRecommend.value.appImageUrl
                    val scope = rememberCoroutineScope()
                    val type = heavyRecommend.value.spuType
                    if (!(type == 1 || type == 4)) {
                        scope.launch {
                            val textureShader = TextureShader(application) {
                                backGround.value = it
                            }
                            textureShader.calculateThemeColor(imgUrl)
                        }
                    }

                    var minHeight by remember { mutableStateOf(0.dp) }
                    val density = LocalDensity.current
                    LegoImage(
                        model = heavyRecommend.value.appImageUrl,
                        error = painterResource(
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        ),
                        placeholder = painterResource(
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                        ),
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(width = .5.dp, color = lego_design_color_line_gray_2)
                            .background(color = backGround.value)
                            .onGloballyPositioned {
                                minHeight = with(density) {
                                    it.size.height.toDp()
                                }
                            }
                    )
                }


                Row(
                    modifier = Modifier,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    //左边的文案
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = lego_design_spacing_xs)
                    ) {
                        LegoText(
                            text = title.value,
                            attribute = lego_design_title_serif_05_600,
                            color = lego_design_color_text_icon_black_1,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        LegoText(
                            text = heavyRecommend.value.author,
                            attribute = lego_design_label_05_400,
                            color = lego_design_color_text_icon_black_4,
                            modifier = Modifier
                                .padding(top = lego_design_spacing_xxs)
                        )

                        LegoText(
                            text = heavyRecommend.value.label,
                            attribute = lego_design_body_04_400,
                            color =
                            if (heavyRecommend.value.labelType.isNotBlank() && heavyRecommend.value.labelType == "RANK") {
                                lego_design_color_text_icon_brand_secondary
                            } else {
                                lego_design_color_text_icon_black_2
                            }
                        )
                    }
                }
            }
        }
    }
}


/**
 * 商品详情页书封
 */
@Composable
fun ShopAroundDetailHead(
    shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel(),
    commodityMaterialViewModel: CommodityMaterialViewModel = viewModel()
) {

    val localTopHeadData = remember {
        shopAroundDetailViewModel.localTopHeadData
    }

    val localLabelEntity = remember {
        shopAroundDetailViewModel.localLabelEntity
    }

    Box(modifier = Modifier) {

        //顶部背景
        if (localTopHeadData.value.appImageUrl.value.isNotBlank()) {
            TextureShaderComponent(
                modifier = Modifier.fillMaxWidth(),
                mediaEntity = MediaEntity(
                    mediaTypeEnum = MediaTypeEnum.IMAGE,
                    mediaUrl = localTopHeadData.value.appImageUrl.value
                )
            )
        }

        //流出导航栏和tabBar 的控件
        Row(
            modifier = Modifier
                .padding(
                    top = 88.dp, start = lego_design_spacing_s, end = lego_design_spacing_s
                )
        ) {

            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(
                        if (localTopHeadData.value.spuType == 1 || localTopHeadData.value.spuType == 4) {
                            150.dp
                        } else {
                            100.dp
                        }
                    )
            ) {

                val showStatus = remember {
                    localTopHeadData.value.showStatus
                }

                var minHeight by remember { mutableStateOf(0.dp) }
                val density = LocalDensity.current
                LegoImage(
                    model = localTopHeadData.value.appImageUrl.value,
                    error = painterResource(
                        id = if (localTopHeadData.value.spuType == 1 || localTopHeadData.value.spuType == 4) {
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        } else {
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                        }
                    ),
                    placeholder = painterResource(
                        id = if (localTopHeadData.value.spuType == 1 || localTopHeadData.value.spuType == 4) {
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        } else {
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                        }
                    ),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(100.dp)
                        .height(
                            if (localTopHeadData.value.spuType == 1 || localTopHeadData.value.spuType == 4) {
                                150.dp
                            } else {
                                100.dp
                            }
                        )
                        .border(width = .5.dp, color = lego_design_color_line_gray_2)
                        .background(color = Color.White)
                        .onGloballyPositioned {
                            minHeight = with(density) {
                                it.size.height.toDp()
                            }
                        }
                        .clickableNoInteraction {
                            //查看大图
                            shopAroundDetailViewModel.isShowBigImage.value = true
                            commodityMaterialViewModel.productImgUrl.value = localTopHeadData.value.appImageUrl.value
                        }
                )

                if (showStatus.value.isNotBlank()) {

                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(28.dp)
                            .background(color = Color(0x80000000))
                            .align(Alignment.BottomCenter),
                        contentAlignment = Alignment.Center
                    ) {
                        LegoText(
                            if (showStatus.value == "NOT_FOR_SALE") {
                                "不可销售"
                            } else {
                                "暂无库存"
                            }, color = Color.White, attribute = lego_design_label_02_400
                        )
                    }
                }
            }


            //左边的文案
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(
                        if (localTopHeadData.value.spuType == 1 || localTopHeadData.value.spuType == 4) {
                            150.dp
                        } else {
                            100.dp
                        }
                    )
                    .padding(start = lego_design_spacing_s)
            ) {

                Row {
                    LegoText(
                        text = localTopHeadData.value.title.value,
                        attribute = lego_design_title_serif_02_600,
                        color = lego_design_color_text_icon_black_1,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }


                var showName = ""
                val pressName = localTopHeadData.value.pressName.value
                val author = localTopHeadData.value.author.value
                showName = if (pressName.isNotBlank() && author.isNotBlank()) {
                    "$author | $pressName"
                } else if (pressName.isBlank() && showName.isBlank()) {
                    ""
                } else if (pressName.isNotBlank()) {
                    pressName
                } else {
                    author
                }
                if (showName.isNotBlank()) {
                    LegoText(
                        text = showName,
                        attribute = lego_design_label_05_400,
                        color = lego_design_color_text_icon_black_4,
                        modifier = Modifier
                            .padding(top = lego_design_spacing_xxs)
                    )
                }

                Row(
                    modifier = Modifier
                        .padding(top = lego_design_spacing_xxs)
                        .background(
                            shape = if (localLabelEntity.value.labelType.value.isNotBlank() && localLabelEntity.value.labelType.value == "RANK") {
                                RoundedCornerShape(4.dp)
                            } else {
                                RoundedCornerShape(0.dp)
                            },

                            color = if (localLabelEntity.value.labelType.value.isNotBlank() && localLabelEntity.value.labelType.value == "RANK") {
                                Color(0xffF7EDE0)
                            } else {
                                Color.Transparent
                            }
                        )
                        .padding(
                            top = if (localLabelEntity.value.labelType.value.isNotBlank() && localLabelEntity.value.labelType.value == "RANK") {
                                2.dp
                            } else {
                                0.dp
                            },
                            bottom = if (localLabelEntity.value.labelType.value.isNotBlank() && localLabelEntity.value.labelType.value == "RANK") {
                                2.dp
                            } else {
                                0.dp
                            },
                            start = if (localLabelEntity.value.labelType.value.isNotBlank() && localLabelEntity.value.labelType.value == "RANK") {
                                lego_design_spacing_xs
                            } else {
                                0.dp
                            },

                            end = if (localLabelEntity.value.labelType.value.isNotBlank() && localLabelEntity.value.labelType.value == "RANK") {
                                lego_design_spacing_xxs
                            } else {
                                0.dp
                            },
                        )
                        .clickableNoInteraction {
                            if (localLabelEntity.value.labelType.value.isNotBlank() && localLabelEntity.value.labelType.value == "RANK") {
                                when (localLabelEntity.value.rankType.value) {
                                    //实时趋势榜
                                    "REAL" -> {
                                        ARouter
                                            .getInstance()
                                            .build(Router.ActivityScope.hotBrandDetailActivity)
                                            .withSerializable(
                                                CommonConstant.BundleKey.RANK_TYPE,
                                                BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL
                                            )
                                            .navigation()
                                    }

                                    //一周趋势榜
                                    "WEEK" -> {
                                        ARouter
                                            .getInstance()
                                            .build(Router.ActivityScope.hotBrandDetailActivity)
                                            .withSerializable(
                                                CommonConstant.BundleKey.RANK_TYPE,
                                                BookDetailBrandResponse.BookDetailBrandEntity.RankType.WEEK
                                            )
                                            .navigation()
                                    }

                                    //新书榜
                                    "NEW" -> {
                                        ARouter
                                            .getInstance()
                                            .build(Router.ActivityScope.newBookBrandDetailActivity)
                                            .withBoolean(CommonConstant.BundleKey.CATEGORY_RANK_FROM_STORE_DETAIL, true)
                                            .apply {
                                                if (localLabelEntity.value.categoryCode.value.isNotEmpty()) {
                                                    withString(
                                                        CommonConstant.BundleKey.CATEGORY_CODE,
                                                        localLabelEntity.value.categoryCode.value
                                                    )
                                                }
                                            }
                                            .navigation()
                                    }

                                    //分类-畅销总榜（category code = BR 为文创）
                                    "CATEGORY" -> {
                                        if ("BR" == localLabelEntity.value.categoryCode.value) {
                                            ARouter
                                                .getInstance()
                                                .build(Router.ActivityScope.culturalMuseumBrandDetailActivity)
                                                .withSerializable(
                                                    CommonConstant.BundleKey.CATEGORY_CURRENT_FILTER,
                                                    BrandDetailFilterType.WEEK
                                                )
                                                .navigation()
                                        } else {
                                            ARouter
                                                .getInstance()
                                                .build(Router.ActivityScope.categoryBrandDetailActivity)
                                                .withBoolean(CommonConstant.BundleKey.CATEGORY_RANK_FROM_STORE_DETAIL, true)
                                                .withString(
                                                    CommonConstant.BundleKey.CATEGORY_CODE,
                                                    localLabelEntity.value.categoryCode.value
                                                )
                                                .navigation()
                                        }
                                    }

                                    //文创榜
                                    "CULTURAL" -> {
                                        ARouter
                                            .getInstance()
                                            .build(Router.ActivityScope.culturalMuseumBrandDetailActivity)
                                            .withSerializable(
                                                CommonConstant.BundleKey.CATEGORY_CURRENT_FILTER,
                                                BrandDetailFilterType.WEEK
                                            )
                                            .navigation()
                                    }

                                    else -> {}
                                }
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (localLabelEntity.value.labelType.value.isNotBlank() && localLabelEntity.value.labelType.value == "RANK") {
                        Image(
                            painter = painterResource(com.sisyphe.framework.R.drawable.lib_framework_search_result_rank),
                            ""
                        )
                        Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                    }



                    LegoText(
                        localLabelEntity.value.label.value,
                        attribute = lego_design_label_03_400,
                        color = if (localLabelEntity.value.labelType.value.isNotBlank() && localLabelEntity.value.labelType.value == "RANK") {
                            Color(0xFFD7A462)
                        } else {
                            Color(0xff000000)
                        }
                    )

                    if (localLabelEntity.value.labelType.value.isNotBlank() && localLabelEntity.value.labelType.value == "RANK") {


                        Spacer(modifier = Modifier.width(lego_design_spacing_xxs))

                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.lib_account_ic_go_black),
                            contentDescription = "前进",
                            tint = Color(0xFFD7A462),
                            modifier = Modifier
                                .size(12.dp)
                                .align(Alignment.CenterVertically)
                        )
                    }


                }

                Row(
                    modifier = Modifier.fillMaxHeight(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(
                        modifier = Modifier.wrapContentHeight(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .wrapContentHeight()
                                .weight(1f),
                            verticalArrangement = Arrangement.Bottom
                        ) {

                            Row(verticalAlignment = Alignment.Bottom) {
                                val amount = localTopHeadData.value.salePrice.value
                                val parts = amount.split(".")
                                val wholePart = parts[0]
                                val decimalPart = if (parts.size > 1) parts[1] else "00"

                                LegoText(
                                    "￥", attribute = lego_design_price_05_400, color = Color(0XFFC50000)
                                )

                                LegoText(
                                    wholePart, attribute = lego_design_price_04_600, color = Color(0XFFC50000)
                                )

                                LegoText(
                                    ".", attribute = lego_design_price_04_600, color = Color(0XFFC50000)
                                )

                                LegoText(
                                    decimalPart, attribute = lego_design_price_05_600, color = Color(0XFFC50000)
                                )

                                Spacer(modifier = Modifier.weight(1f))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clickableNoInteraction {

                                            clickTrack {
                                                buildJsonObject {
                                                    put("Page", "逛店商品详情页")
                                                    put("Component", "逛店商品详情页—去线上商城查看商品")
                                                }
                                            }

                                            jumpGoodsDetails(
                                                spuCode = localTopHeadData.value.spuCode.value,
                                                sourceFrom = "逛店详情",
                                                sourceFromComponent = ""
                                            )
                                        }
                                ) {
                                    LegoText(
                                        "去线上商城查看商品",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = lego_design_color_text_icon_black_3, attribute = lego_design_label_03_400
                                    )
                                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                                    Icon(
                                        imageVector = ImageVector.vectorResource(R.drawable.lib_account_ic_go_black),
                                        contentDescription = "前进",
                                        tint = lego_design_color_text_icon_black_3,
                                        modifier = Modifier
                                            .size(10.dp)
                                            .align(Alignment.CenterVertically)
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
 * 逛店详情列表item书封
 * type 0:重磅，1独家，2主推
 * type 4:活动范围
 */
@Composable
fun ShopAroundHeavyRecommendDetailHead(
    shopAroundEntity: ShopAroundResponse.LocalShopAroundEntity,
    stationCode: String,
    type: Int = 0,
    sortNo: Int = 0,
    shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel()
) {

    shopAroundDetailViewModel.getCollectFromStoreTag.observeAsState()
    shopAroundDetailViewModel.getCancelCollectFromStoreTag.observeAsState()

    Box {

        Row(
            modifier = Modifier
                .clickableNoInteraction {

                    when (type) {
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


                    val from = when (type) {
                        0 -> {
                            "重磅商品"
                        }

                        1 -> {
                            "独家推荐"
                        }

                        2 -> {
                            "主推商品"
                        }

                        else -> {
                            "本店优惠（商品范围）"
                        }
                    }

                    val sourceComponent = when (type) {
                        0 -> {
                            "逛店重磅推荐页-商品列表卡片"
                        }

                        1 -> {
                            "逛店独家专享页-商品列表卡片"
                        }

                        2 -> {
                            "逛店主推商品页-商品列表卡片"
                        }

                        else -> {
                            "逛店本店优惠—活动列表卡片"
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
                }
        ) {
            var minHeight by remember { mutableStateOf(0.dp) }
            val density = LocalDensity.current
            LegoImage(
                model = shopAroundEntity.appImageUrl,
                error = painterResource(
                    id = if (shopAroundEntity.spuType == 1 || shopAroundEntity.spuType == 4) {
                        com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                    } else {
                        com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                    }
                ),
                placeholder = painterResource(
                    id = if (shopAroundEntity.spuType == 1 || shopAroundEntity.spuType == 4) {
                        com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                    } else {
                        com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                    }
                ),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(80.dp)
                    .height(
                        if (shopAroundEntity.spuType == 1 || shopAroundEntity.spuType == 4) {
                            120.dp
                        } else {
                            80.dp
                        }
                    )
                    .border(width = .5.dp, color = lego_design_color_line_gray_2)
                    .background(color = Color.White)
                    .onGloballyPositioned {
                        minHeight = with(density) {
                            it.size.height.toDp()
                        }
                    }
            )


            //右边的文案
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .height(
                        if (shopAroundEntity.spuType == 1 || shopAroundEntity.spuType == 4) {
                            120.dp
                        } else {
                            if (shopAroundEntity.label.isNotBlank()) {
                                98.dp
                            } else {
                                80.dp
                            }
                        }
                    )
                    .padding(start = lego_design_spacing_s)
            ) {

                val context = LocalContext.current
                Row {
                    LegoText(
                        text = shopAroundEntity.title,
                        attribute = lego_design_title_serif_04_600,
                        color = lego_design_color_text_icon_black_1,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )


                    Icon(
                        imageVector =
                        if (!shopAroundEntity.collected.value) {
                            Lego.Line.Save()
                        } else {
                            Lego.Filled.Save()
                        },
                        contentDescription = null,
                        tint = if (!shopAroundEntity.collected.value) {
                            lego_design_color_text_icon_black_3
                        } else {
                            lego_design_color_text_icon_brand_tertiary
                        },
                        modifier = Modifier
                            .size(20.dp)
                            .clickableNoInteraction {
                                if (LoginJumpUtils.isLoginJump(context, true)) {

                                    VibratorUtils.showSoftVibrator(context)

                                    if (!shopAroundEntity.collected.value) {
                                        shopAroundDetailViewModel.getCollectFromStoreForCompose(
                                            ShopAroundDetailCollectRequest(
                                                stationCode = stationCode,
                                                spuCode = shopAroundEntity.spuCode
                                            )
                                        )
                                    } else {
                                        shopAroundDetailViewModel.getCancelCollectFromStoreForCompose(
                                            ShopAroundDetailCollectRequest(
                                                stationCode = stationCode,
                                                spuCode = shopAroundEntity.spuCode
                                            )
                                        )
                                    }

                                    shopAroundEntity.collected.value = !shopAroundEntity.collected.value
                                    if (shopAroundEntity.collected.value) {
                                        Toast
                                            .makeText(context, "收藏成功", Toast.LENGTH_SHORT)
                                            .show()
                                    }else{
                                        Toast
                                            .makeText(context, "取消收藏成功", Toast.LENGTH_SHORT)
                                            .show()
                                    }
                                }
                            }
                    )
                }

                var showName = ""
                val pressName = shopAroundEntity.pressName
                val author = shopAroundEntity.author
                showName = if (pressName.isNotBlank() && author.isNotBlank()) {
                    "$author | $pressName"
                } else if (pressName.isBlank() && showName.isBlank()) {
                    ""
                } else if (pressName.isNotBlank()) {
                    pressName
                } else {
                    author
                }

                if (showName.isNotBlank()) {
                    LegoText(
                        text = showName,
                        attribute = lego_design_label_05_400,
                        color = lego_design_color_text_icon_black_4,
                        modifier = Modifier
                            .padding(top = lego_design_spacing_xxs, bottom = lego_design_spacing_xxs)
                    )
                }

                if(shopAroundEntity.label.isNotBlank()){
                    //排行榜
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        LegoText(
                            shopAroundEntity.label,
                            attribute = lego_design_label_03_400,
                            color =

                            if (shopAroundEntity.labelType.isNotBlank() && shopAroundEntity.labelType == "RANK") {
                                Color(0xFFD7A462)
                            } else {
                                lego_design_color_text_icon_black_2
                            }
                        )
                    }
                }




                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.Bottom
                ) {

                    //价格显示
                    Row(verticalAlignment = Alignment.Bottom) {

                        val amount = shopAroundEntity.salePrice
                        val parts = amount.split(".")
                        val wholePart = parts[0]
                        val decimalPart = if (parts.size > 1) parts[1] else "00"

                        LegoText(
                            "￥", attribute = lego_design_price_05_400, color = Color(0XFFC50000)
                        )

                        LegoText(
                            wholePart, attribute = lego_design_price_04_600, color = Color(0XFFC50000)
                        )

                        LegoText(
                            ".", attribute = lego_design_price_04_600, color = Color(0XFFC50000)
                        )

                        LegoText(
                            decimalPart, attribute = lego_design_price_05_600, color = Color(0XFFC50000)
                        )
                    }

                    Spacer(modifier = Modifier.height(lego_design_spacing_xxxs))
                    //店内位置
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xffffffff),
                                        if (type != 4) {
                                            Color(0xffCDE0D4)
                                        } else {
                                            lego_design_color_background_gray_1
                                        }
                                    )
                                ),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(lego_design_spacing_xxs)
                            .clickableNoInteraction {
                                ARouter
                                    .getInstance()
                                    .build(Router.ActivityScope.indoorMapShowActivity)
                                    .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                                    .withString(CommonConstant.BundleKey.SPU_CODE, shopAroundEntity.spuCode)
                                    .withBoolean(CommonConstant.BundleKey.COME_FROM_INFO, true)
                                    .navigation()
                            }
                    ) {
                        Icon(
                            imageVector = Lego.Default.LocalCircular(),
                            contentDescription = "前进",
                            tint = if (type != 4) {
                                lego_design_color_text_icon_brand_primary
                            } else {
                                lego_design_color_text_icon_black_2
                            },
                            modifier = Modifier
                                .size(12.dp)
                                .align(Alignment.CenterVertically)
                        )

                        Spacer(modifier = Modifier.width(lego_design_spacing_xxs))

                        val storeLocationName = shopAroundEntity.storeLocation.ifBlank {
                            "请咨询店员"
                        }

                        LegoText(
                            "店内位置：$storeLocationName",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                            color = if (type != 4) {
                                lego_design_color_text_icon_brand_primary
                            } else {
                                lego_design_color_text_icon_black_2
                            },
                            attribute = lego_design_label_03_400,
                        )
                        Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                        Icon(
                            imageVector = Lego.Default.ChevronRight(),
                            contentDescription = "前进",
                            tint = lego_design_color_text_icon_black_4,
                            modifier = Modifier
                                .size(12.dp)
                                .align(Alignment.CenterVertically)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 来自商品详情的纹理
 */
@Composable
private fun TextureShaderComponent(
    modifier: Modifier = Modifier,
    mediaEntity: MediaEntity,
    shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel(),
    textureShaderViewModel: TextureShaderViewModel = viewModel(),
) {

    val localTopHeadData = remember {
        shopAroundDetailViewModel.localTopHeadData
    }

    Box(
        modifier = modifier
            .fillMaxSize(),
        contentAlignment = Alignment.TopStart
    ) {
        LaunchedEffect(Unit) {
            textureShaderViewModel.calculateThemeColor(mediaEntity.mediaUrl)
        }

        val themeColor by remember { textureShaderViewModel.themeColor }

        /* 背景纹理 */
        Box(
            Modifier
                .fillMaxWidth()
                .height(
//                    200.dp
                    if (localTopHeadData.value.spuType == 1 || localTopHeadData.value.spuType == 4) {
                        238.dp
                    } else {
                        188.dp
                    }
                )
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            themeColor,
                            Color(0xffF7F7F7)
                        )
                    )
                )
        ) {
            Image(
                painter = painterResource(R.mipmap.shop_around_detail_head_bg), "",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.TopCenter)
            )

//            LegoImage(
//                model = "https://fts.sisyphe.cn/resources/image/goods_detail_book_bg.png",
//                contentScale = ContentScale.Crop,
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .wrapContentHeight()
//                    .align(Alignment.TopCenter),
//            )
        }
    }
}

