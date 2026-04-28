package com.sisyphe.mobile.activity.ai.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastAny
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_brand_secondary_1
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_secondary
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_04_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.R
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse.AiSearchProductEntity.GoodsInfoEntity
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 图书推荐商品
 */
@Composable
fun AiMessageItemRecommendBookCompose(
    goodsInfo: GoodsInfoEntity,
    productStationStockInfoEntity: AiSearchProductResponse.AiSearchProductEntity.ProductStationStockInfoEntity?,
    index: Int,
    aiIntentViewModel: AiIntentViewModel = viewModel(),
    commodityMaterialViewModel: CommodityMaterialViewModel = viewModel()
) {
    Row(
        modifier = Modifier
            .clickableNoInteraction {
                clickTrack {
                    buildJsonObject {
                        put("Page", "AI助手")
                        put("Component", "AI助手_聊天对话多本书商品卡片")
                        put("EntityType", "商品SPU")
                        put("SortNo", (index + 1).toString())
                        put("EntityName", goodsInfo.title)
                        put("EntityCode", goodsInfo.spuCode)
                        put("JumpType", "商品SPU")
                        put("JumpName", goodsInfo.title)
                        put("JumpCode", goodsInfo.spuCode)
                    }
                }

                val station =
                    if (true == productStationStockInfoEntity?.stationInfoList?.isNotEmpty()) {
                        productStationStockInfoEntity.stationInfoList[0].stationInfo.stationCode
                    } else {
                        ""
                    }
                jumpGoodsDetails(
                    spuCode = goodsInfo.spuCode?:"",
                    storeCode = station,
                    sourceFromComponent = "AI助手_聊天对话多本书商品卡片"
                )
            }
            .padding(
                start = lego_design_spacing_m,
                bottom = lego_design_spacing_m,
                end = lego_design_spacing_m
            )

    ) {
        LegoImage(
            model = goodsInfo.imgUrl,
            placeholder = painterResource(
                id = if (goodsInfo.spuType == 1 || goodsInfo.spuType == 4) {
                    R.mipmap.lib_framework_pld_product_article_corner
                } else {
                    R.mipmap.lib_framework_pld_banner_square
                }
            ),
            error = painterResource(
                id = if (goodsInfo.spuType == 1 || goodsInfo.spuType == 4) {
                    R.mipmap.lib_framework_pld_product_article_corner
                } else {
                    R.mipmap.lib_framework_pld_banner_square
                }
            ),
            modifier = Modifier
                .width(60.dp)
                .let {
                    if (goodsInfo.spuType == 1 || goodsInfo.spuType == 4) {
                        it.height(90.dp)
                    } else {
                        it.height(60.dp)
                    }
                }
                .border(1.dp, color = lego_design_color_line_gray_2)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .let {
                    if (goodsInfo.spuType == 1 || goodsInfo.spuType == 4) {
                        it.height(90.dp)
                    } else {
                        it.height(60.dp)
                    }
                }
                .padding(start = lego_design_spacing_s),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                LegoText(
                    text = goodsInfo.title?:"",
                    attribute = lego_design_title_04_500,
                    color = lego_design_color_text_icon_black_1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (goodsInfo.goodsInfo?.isNotBlank()==true) {
                    LegoText(
                        text = goodsInfo.goodsInfo?:"",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        attribute = lego_design_label_05_400,
                        color = lego_design_color_text_icon_black_4,
                        modifier = Modifier.padding(top = lego_design_spacing_xxs)
                    )
                }

                Row(modifier = Modifier.padding(top = lego_design_spacing_xs)) {
                    if (goodsInfo.rankInfo?.isNotEmpty()==true) {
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
                                .padding(
                                    horizontal = lego_design_spacing_xxs,
                                    vertical = lego_design_spacing_xxxs
                                )
                                .clip(RoundedCornerShape(4.dp))
                        ) {
                            Icon(
                                imageVector = Lego.Default.Trophy(),
                                contentDescription = null,
                                tint = lego_design_color_text_icon_brand_secondary,
                                modifier = Modifier.size(12.dp)
                            )
                            LegoText(
                                text = goodsInfo.rankInfo?:"",
                                attribute = lego_design_label_05_400,
                                color = lego_design_color_text_icon_brand_secondary
                            )
                        }
                    }
                }
            }

            if (null == productStationStockInfoEntity) {
                Box {
                    LegoText(
                        "暂无现货",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_3
                    )
                }
            } else {
                if (productStationStockInfoEntity.stationInfoList.fastAny { AiSearchProductResponse.AiSearchProductEntity.StationInfoEntity.StockType.ONLINE_STATION != it.stockType }) {

                    if (productStationStockInfoEntity.stationInfoList.fastAny { AiSearchProductResponse.AiSearchProductEntity.StationInfoEntity.StockType.NON_CURRENT_STATION != it.stockType }) {
                        Box(
                            modifier = Modifier
                                .border(1.dp, color = Color(0xff046626), RoundedCornerShape(2.dp))
                                .padding(
                                    start = lego_design_spacing_xs,
                                    end = lego_design_spacing_xs,
                                    top = 5.dp,
                                    bottom = 5.dp
                                )
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }) {
                                    //店内位置
                                    ARouter
                                        .getInstance()
                                        .build(Router.ActivityScope.indoorMapShowActivity)
                                        .withString(
                                            CommonConstant.BundleKey.STATION_CODE,
                                            productStationStockInfoEntity.stationInfoList.getOrNull(
                                                0
                                            )?.stationInfo?.stationCode
                                                ?: ""
                                        )
                                        .withString(
                                            CommonConstant.BundleKey.SPU_CODE,
                                            goodsInfo.spuCode
                                        )
                                        .navigation()
                                }
                        ) {
                            LegoText(
                                "店内位置",
                                attribute = lego_design_label_03_400,
                                color = Color(0xff046626)
                            )
                        }

                    } else {
                        Row(
                            modifier = Modifier.clickableNoInteraction {
                                aiIntentViewModel.insertTargetProductSpuCode(goodsInfo.spuCode?:"")
                                commodityMaterialViewModel.syncSpuType(goodsInfo.spuType)
                                commodityMaterialViewModel.syncSpuCode(goodsInfo.spuCode?:"")
                                commodityMaterialViewModel.syncCityInfo(
                                    aiIntentViewModel.aiLocationCity.value?.provinceName ?: "",
                                    aiIntentViewModel.aiLocationCity.value?.cityName ?: ""
                                )
                                aiIntentViewModel.showOtherStoreListDialog()
                            },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegoText(
                                "本店无货，查看其他门店",
                                attribute = lego_design_label_03_400,
                                color = Color(0x99000000)
                            )

                            Spacer(modifier = Modifier.width(5.dp))

                            Image(
                                painter = painterResource(id = R.drawable.lib_fargment_ic_more_gray),
                                contentDescription = null,
                                modifier = Modifier
                                    .width(10.dp)
                                    .height(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
