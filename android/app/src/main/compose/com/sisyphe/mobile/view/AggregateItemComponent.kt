package com.sisyphe.mobile.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowOverflow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoResizeAutoFillImage
import com.lego.basic.LegoText
import com.lego.basic.shiftShadow
import com.lego.design.lego_design_body_03_400
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_shadow_l_onwhite
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_serif_03_600
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.pojo.response.IndexPagerEntityResponse
import com.sisyphe.mobile.R

/**
 * 超高人气、独家专享商品卡片
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AggregateItemComponent(
    modifier: Modifier = Modifier,
    indexPagerEntity: IndexPagerEntityResponse.IndexPagerEntity
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
        verticalAlignment = Alignment.Top,
        modifier = modifier
            .fillMaxWidth()
            .clickableNoInteraction {
                jumpGoodsDetails(spuCode = indexPagerEntity.spuCode)
            }
    ) {
        LegoResizeAutoFillImage(
            model = indexPagerEntity.appImage,
            resize = 100.dp.actualWidth(),
            placeholder = painterResource(if (3 == indexPagerEntity.spuType) R.mipmap.lib_framework_ic_book_default_two else R.mipmap.lib_framework_pld_product),
            error = painterResource(if (3 == indexPagerEntity.spuType) R.mipmap.lib_framework_ic_book_default_two else R.mipmap.lib_framework_pld_product),
            modifier = Modifier
                .width(100.dp.actualWidth())
                .aspectRatio(if (3 == indexPagerEntity.spuType) 1f else 100f / 150f)
                .shiftShadow(attribute = lego_design_shadow_l_onwhite, cornersRadius = if (3 == indexPagerEntity.spuType) 4.dp else 0.dp)
                .background(color = Color.White, shape = RoundedCornerShape(size = if (3 == indexPagerEntity.spuType) 4.dp else 0.dp))
                .clip(shape = RoundedCornerShape(if (3 == indexPagerEntity.spuType) 4.dp else 0.dp))
        )

        Column(
            modifier = Modifier
                .weight(1f)
        ) {
            LegoText(
                text = indexPagerEntity.spuName,
                attribute = lego_design_title_serif_03_600,
                color = lego_design_color_text_icon_black_1,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
            )

            val authorName = indexPagerEntity.authorName
            if (authorName.isNotEmpty()) {
                LegoText(
                    text = authorName,
                    attribute = lego_design_body_03_400,
                    color = lego_design_color_text_icon_black_4,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(top = lego_design_spacing_xs)
                        .fillMaxWidth()
                )
            }

            val pressName = indexPagerEntity.pressName
            if (pressName.isNotEmpty()) {
                LegoText(
                    text = indexPagerEntity.pressName,
                    attribute = lego_design_body_03_400,
                    color = lego_design_color_text_icon_black_4,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(top = lego_design_spacing_xxxs)
                        .fillMaxWidth()
                )
            }

            val recommendContent = indexPagerEntity.recommendation9w
            if (recommendContent.isNotEmpty()) {
                LegoText(
                    text = recommendContent,
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(top = lego_design_spacing_s)
                        .fillMaxWidth()
                )
            }

            FlowRow(
                overflow = FlowRowOverflow.Clip,
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                modifier = Modifier,
            ) {
                indexPagerEntity.exclusiveInfo.apply {
                    if (this.isNotEmpty()) {
                        LegoText(
                            text = this,
                            attribute = lego_design_label_05_400,
                            color = lego_design_color_text_icon_brand_primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .padding(top = lego_design_spacing_xxxs)
                        )
                    }
                }

                indexPagerEntity.sellWellInfo.apply {
                    if (this.isNotEmpty()) {
                        LegoText(
                            text = this,
                            attribute = lego_design_label_05_400,
                            color = Color(0xFFE59A37),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .padding(top = lego_design_spacing_xxxs)
                        )
                    }
                }

                indexPagerEntity.popularityInfo.apply {
                    if (this.isNotEmpty()) {
                        LegoText(
                            text = this,
                            attribute = lego_design_label_05_400,
                            color = Color(0xFFE59A37),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .padding(top = lego_design_spacing_xxxs)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun AggregateItemComponentPreview() {
    AggregateItemComponent(
        indexPagerEntity = IndexPagerEntityResponse.IndexPagerEntity(
            spuName = "《小满即是圆满，中秋即是团圆》",
            authorName = "鲁迅",
            pressName = "重庆出版社123",
            exclusiveInfo = "我是独家信息",
            popularityInfo = "我是人气信息",
            sellWellInfo = "我是畅销信息",
            recommendation9w = "测试是否崩溃"
        ),
        modifier = Modifier.background(color = Color.White)
    )
}