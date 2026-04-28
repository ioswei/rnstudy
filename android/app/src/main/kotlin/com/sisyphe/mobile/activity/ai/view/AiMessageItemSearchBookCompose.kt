package com.sisyphe.mobile.activity.ai.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse.AiSearchProductEntity.ProductStationStockInfoEntity
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put


/**
 * 图书搜索
 */
@Composable
fun AiMessageItemSearchBookCompose(
    goodsInfo: AiSearchProductResponse.AiSearchProductEntity.GoodsInfoEntity,
    productStationStockInfoEntity: ProductStationStockInfoEntity?,
) {
    Row(
        modifier = Modifier
            .clickableNoInteraction {
                clickTrack {
                    buildJsonObject {
                        put("Page", "AI助手")
                        put("Component", "AI助手_聊天对话单本书商品卡片")
                        put("EntityType", "商品SPU")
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
                    sourceFrom = "AI助手",
                    storeCode = station, sourceFromComponent = "AI助手_聊天对话单本书商品卡片"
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
            modifier = Modifier
                .width(60.dp)
                .let {
                    if (goodsInfo.spuType == 1 || goodsInfo.spuType == 4) {
                        it.height(90.dp)
                    } else {
                        it.height(60.dp)
                    }
                }
                .border(1.dp, color = lego_design_color_line_gray_2),
            placeholder = painterResource(
                id = if (goodsInfo.spuType == 1 || goodsInfo.spuType == 4) {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                } else {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                }
            ),

            error = painterResource(
                id = if (goodsInfo.spuType == 1 || goodsInfo.spuType == 4) {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                } else {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                }
            ),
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
                        attribute = lego_design_label_05_400,
                        color = lego_design_color_text_icon_black_4,
                        modifier = Modifier.padding(
                            top = lego_design_spacing_xxs,
                        )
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
            }
        }
    }
}

