package com.sisyphe.order

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoText
import com.lego.button.LegoTextButton
import com.lego.button.LegoTextButtonSize
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_brand_tertiary_1
import com.lego.design.lego_design_color_line_brand_tertiary
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity.GiftProductInfo
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.shopping.view.GiftViewModel

/**
 * 购物车赠品组件
 */
@Composable
fun ShoppingCartGiftComponent(
    modifier: Modifier = Modifier,
    giftViewModel: GiftViewModel,
    onGiftClick: (GiftProductInfo) -> Unit = {}
) {
    val giftBean by remember { giftViewModel.giftBean }

    if (null != giftBean) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
            modifier = modifier
                .clip(RoundedCornerShape(4.dp))
                .background(color = lego_design_color_background_brand_tertiary_1, shape = RoundedCornerShape(4.dp))
                .padding(end = lego_design_spacing_xxs)
        ) {
            Image(
                imageVector = ImageVector.vectorResource(R.drawable.ic_gift_icon),
                contentDescription = null,
                contentScale = ContentScale.FillHeight,
                modifier = Modifier
            )

            if (1 == giftBean!!.status) {
                LegoText(
                    text = "${giftBean!!.showText} x ${giftBean!!.quantity}",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_brand_tertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            } else if (3 == giftBean!!.status) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = lego_design_spacing_xxxs)
                ) {
                    LegoText(
                        text = giftBean!!.showText,
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_brand_tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    LegoText(
                        text = "，还差${giftBean?.needSkuQuantity}件可获得赠品",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_brand_tertiary,
                        maxLines = 1,
                    )
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            if (1 == giftBean!!.status) {
                if (giftBean!!.conditionActivityType == "REACH_GIFT") {
                    LegoTextButton(
                        size = LegoTextButtonSize.SIZE_S,
                        iconRight = {
                            Icon(
                                imageVector = Lego.Default.ChevronRight(),
                                contentDescription = null,
                                tint = lego_design_color_line_brand_tertiary
                            )
                        },
                        color = lego_design_color_text_icon_brand_tertiary,
                        contentStr = "更换赠品"
                    ) {
                        giftBean?.apply {
                            onGiftClick(
                                GiftProductInfo(
                                    activityCode = this.activityCode,
                                    mainProductMinQuantity = this.quantity,
                                    showText = this.showText,
                                    conditionActivityType = this.conditionActivityType
                                )
                            )
                        }
                    }
                } else {
                    LegoTextButton(
                        size = LegoTextButtonSize.SIZE_S,
                        iconRight = {
                            Icon(
                                imageVector = Lego.Default.ChevronRight(),
                                contentDescription = null,
                                tint = lego_design_color_line_brand_tertiary
                            )
                        },
                        color = lego_design_color_text_icon_brand_tertiary,
                        contentStr = "查看赠品"
                    ) {
                        giftBean?.apply {
                            onGiftClick(
                                GiftProductInfo(
                                    activityCode = this.activityCode,
                                    mainProductMinQuantity = this.quantity,
                                    showText = this.showText,
                                    conditionActivityType = this.conditionActivityType
                                )
                            )
                        }
                    }
                }

            } else if (2 == giftBean!!.status) {
                LegoText(
                    text = "赠品已领完",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_4,
                    modifier = Modifier.padding(end = lego_design_spacing_xxs)
                )
            }
        }
    }
}