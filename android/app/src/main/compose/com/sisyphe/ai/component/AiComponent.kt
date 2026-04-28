package com.sisyphe.ai.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_brand_secondary_1
import com.lego.design.lego_design_color_line_brand_primary
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_brand_secondary
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_04_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse.AiSearchProductEntity.GoodsInfoEntity
import com.sisyphe.gaea.pojo.response.NearByShopResponse.NearByShopInfo
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 门店找书商品信息
 * stationCode 站点信息
 * inventoryType: 1:线上有货 2本店无货（显示附近门店） 3 本店有货（显示店内位置）
 */
@Composable
fun AiIndoorSearchProductComponent(
    modifier: Modifier = Modifier,
    emptyStock: Boolean = false,
    showLocation: Boolean = false,
    productInfo: GoodsInfoEntity,
    cardId: String = "",
    stationCode: String,
    inventoryType: Int = 0,
    storeListBySpuCode: List<NearByShopInfo>? = null,
    aiMessageDataItem: AiMessageData,
    aiIntentViewModel: AiIntentViewModel = viewModel()

) {
    Column(
        modifier = modifier
    ) {

        Box(
            modifier = Modifier
        ) {

            Row(
                modifier = modifier
                    .clickableNoInteraction {
                        val component = when (aiIntentViewModel.comeFrom.value) {
                            "STORE_VISIT_HOME" -> {
                                "逛店模式主页—AI输入框—商品卡片（含大/小)"
                            }

                            "STORE_VISIT_DETAIL" -> {
                                "逛店商品详情页—向小西问更多—商品卡片（含大/小)"
                            }

                            else -> {
                                cardId
                            }
                        }

                        val page = if (aiIntentViewModel.comeFrom.value == "AI") {
                            "AI助手"
                        } else if(aiIntentViewModel.comeFrom.value == "STORE_VISIT_HOME"){
                            "逛店模式主页"
                        }else{
                            "逛店商品详情页"
                        }

                        clickTrack {
                            buildJsonObject {
                                put("Page", page)
                                put("Component", component)
                                put("SortNo", 0)
                                put("EntityType", "商品SPU")
                                put("EntityName", productInfo.title)
                                put("EntityCode", productInfo.spuCode)
                                put("JumpType", "商品SPU")
                                put("JumpName", productInfo.title)
                                put("JumpCode", productInfo.spuCode)
                                put("taskId", aiMessageDataItem.taskId)
                                put("conversationId", aiMessageDataItem.conversationId)
                            }
                        }

                        jumpGoodsDetails(
                            spuCode = productInfo.spuCode ?: "",
                            sourceFrom = "AI助手",
                            sourceFromComponent = cardId
                        )
                    }
            ) {
                var minHeight by remember { mutableStateOf(0.dp) }
                val density = LocalDensity.current
                LegoImage(
                    model = productInfo.imgUrl,
                    error = painterResource(
                        id = if (productInfo.spuType == 1 || productInfo.spuType == 4) {
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        } else {
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                        }
                    ),
                    placeholder = painterResource(
                        id = if (productInfo.spuType == 1 || productInfo.spuType == 4) {
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        } else {
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                        }
                    ),
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .width(60.dp.actualWidth())
                        .aspectRatio(60f / 82f)
                        .border(width = .5.dp, color = lego_design_color_line_gray_2)
                        .background(color = if (productInfo.imgUrl?.isNotEmpty() == true) Color.Transparent else Color.White)
                        .onGloballyPositioned {
                            minHeight = with(density) {
                                it.size.height.toDp()
                            }
                        }
                )

                Row(
                    modifier = Modifier,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    //左边的文案
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .requiredHeightIn(min = minHeight)
                            .padding(start = lego_design_spacing_s)
                    ) {
                        if (productInfo.title?.isNotEmpty() == true) {
                            LegoText(
                                text = productInfo.title ?: "",
                                attribute = lego_design_title_04_500,
                                color = lego_design_color_text_icon_black_1,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (productInfo.goodsInfo?.isNotEmpty() == true) {
                            LegoText(
                                text = productInfo.goodsInfo ?: "",
                                attribute = lego_design_label_05_400,
                                color = lego_design_color_text_icon_black_4,
                                modifier = Modifier
                                    .padding(top = lego_design_spacing_xxs)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .padding(top = lego_design_spacing_xs)
                        ) {
                            if (productInfo.rankInfo?.isNotEmpty() == true) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .border(
                                            width = .5.dp,
                                            color = lego_design_color_text_icon_brand_secondary,
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .background(
                                            color = lego_design_color_background_brand_secondary_1,
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = lego_design_spacing_xxs, vertical = lego_design_spacing_xxxs)
                                        .clip(RoundedCornerShape(4.dp))
                                ) {
                                    Icon(
                                        imageVector = Lego.Default.Trophy(),
                                        contentDescription = null,
                                        tint = lego_design_color_text_icon_brand_secondary,
                                        modifier = Modifier.size(12.dp)
                                    )

                                    if (productInfo.rankInfo?.isNotEmpty() == true) {
                                        LegoText(
                                            text = productInfo.rankInfo ?: "",
                                            attribute = lego_design_label_05_400,
                                            color = lego_design_color_text_icon_brand_secondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    aiComponentEnd(
                        emptyStock, showLocation, productInfo, stationCode, inventoryType,
                        storeListBySpuCode, cardId
                    )
                }
            }
        }
    }
}

@Composable
fun aiComponentEnd(
    emptyStock: Boolean = false,
    showLocation: Boolean = false,
    productInfo: GoodsInfoEntity,
    stationCode: String,
    inventoryType: Int = 0,
    storeListBySpuCode: List<NearByShopInfo>? = null,
    sourceFromComponent: String,
    cardId: String = "",
    aiIntentViewModel: AiIntentViewModel = viewModel(),
    commodityMaterialViewModel: CommodityMaterialViewModel = viewModel()
) {
    //右边的文案
    Box(
        contentAlignment = Alignment.BottomEnd,
        modifier = Modifier
            .width(65.dp)
    ) {
        if (emptyStock) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.width(64.dp)) {
                LegoText(
                    text = "暂无现货",
                    attribute = lego_design_label_05_400,
                    color = lego_design_color_text_icon_black_3,
                    modifier = Modifier.clickableNoInteraction {
                        jumpGoodsDetails(
                            spuCode = productInfo.spuCode ?: "",
                            sourceFrom = "AI助手",
                            sourceFromComponent = cardId
                        )
                    }
                )
            }
        }

        if (!emptyStock && showLocation) {
            LegoText(
                text = "店内位置",
                attribute = lego_design_label_03_400,
                color = lego_design_color_text_icon_brand_primary,
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        color = lego_design_color_line_brand_primary,
                        shape = RoundedCornerShape(2.dp)
                    )
                    .padding(horizontal = lego_design_spacing_xs, vertical = lego_design_spacing_xxxs)
                    .clickable {
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.indoorMapShowActivity)
                            .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                            .withString(CommonConstant.BundleKey.SPU_CODE, productInfo.spuCode)
                            .withBoolean(CommonConstant.BundleKey.COME_FROM_INFO, true)
                            .navigation()
                    }
            )
        }

        if (inventoryType != 0) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LegoText(
                    text =
                    when (inventoryType) {
                        1 -> {
                            "线上有货"
                        }

                        2 -> {
                            "本店无货"
                        }

                        3 -> {
                            "本店有货"
                        }

                        else -> {
                            "本店有货"
                        }
                    },
                    attribute = lego_design_label_05_400,
                    color = lego_design_color_text_icon_black_3,
                    modifier = Modifier
                )

                Spacer(modifier = Modifier.height(4.dp))

                LegoText(
                    text = when (inventoryType) {
                        1 -> {
                            "线上购买"
                        }

                        2 -> {
                            "附近门店"
                        }

                        3 -> {
                            "店内位置"
                        }

                        else -> {
                            "店内位置"
                        }
                    },
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_brand_primary,
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = lego_design_color_line_brand_primary,
                            shape = RoundedCornerShape(2.dp)
                        )
                        .padding(
                            horizontal = lego_design_spacing_xs,
                            vertical = lego_design_spacing_xxxs
                        )
                        .clickable {
                            when (inventoryType) {
                                //显示店内位置
                                3 -> {
                                    ARouter
                                        .getInstance()
                                        .build(Router.ActivityScope.indoorMapShowActivity)
                                        .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                                        .withString(CommonConstant.BundleKey.SPU_CODE, productInfo.spuCode)
                                        .withBoolean(CommonConstant.BundleKey.COME_FROM_INFO, true)
                                        .navigation()
                                }

                                2 -> {
                                    storeListBySpuCode?.let {
                                        //附近门店
                                        aiIntentViewModel.insertTargetProductSpuCode(productInfo.spuCode ?: "")
                                        commodityMaterialViewModel.syncSpuType(productInfo.spuType)
                                        commodityMaterialViewModel.syncSpuCode(productInfo.spuCode ?: "")
                                        if (aiIntentViewModel.aiLocationCity.value?.provinceName?.isNotEmpty() == true || aiIntentViewModel.aiLocationCity.value?.cityName?.isNotEmpty() == true) {
                                            commodityMaterialViewModel.syncCityInfo(
                                                aiIntentViewModel.aiLocationCity.value?.provinceName!!,
                                                aiIntentViewModel.aiLocationCity.value?.cityName!!
                                            )
                                        } else {
                                            commodityMaterialViewModel.syncCityInfo(
                                                aiIntentViewModel.aiLocationCity.value?.provinceName ?: "",
                                                aiIntentViewModel.aiLocationCity.value?.cityName ?: ""
                                            )
                                        }
                                        aiIntentViewModel.updateOtherStoreList(it)
                                        aiIntentViewModel.showOtherStoreListDialog()
                                    }
                                }

                                1 -> {
                                    //线上商城，进入商详
                                    jumpGoodsDetails(
                                        spuCode = productInfo.spuCode ?: "",
                                        sourceFrom = "AI助手",
                                        sourceFromComponent = sourceFromComponent
                                    )
                                }
                            }
                        }
                )
            }
        }
    }

}

