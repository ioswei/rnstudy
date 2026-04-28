package com.sisyphe.mobile.commodity

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_title_serif_03_600
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.jump.HeavySelectTab
import com.sisyphe.gaea.pojo.response.CommodityBannerEntity
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 腰封
 */
@Composable
fun BoxScope.CommodityWaistSealComponent(modifier: Modifier = Modifier, commodityExclusiveEntity: CommodityBannerEntity.CommodityExclusiveEntity) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .align(Alignment.BottomCenter),
    ) {
        Image(
            painter = painterResource(R.mipmap.ic_diamond_bg),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = lego_design_spacing_m),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs)
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_diamond),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFFF7C17B)
                )

                LegoText(
                    text = commodityExclusiveEntity.title,
                    attribute = lego_design_title_serif_03_600,
                    color = Color(0xFFF7C17B)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .clickableNoInteraction {
                        ARouter.getInstance().build(Router.ActivityScope.heavyAggregateActivity)
                            .withParcelable(CommonConstant.BundleKey.SELECT_TAB, HeavySelectTab.ExclusiveSpecial)
                            .navigation()
                    }
            ) {
                LegoText(
                    text = commodityExclusiveEntity.comment,
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_white_1
                )

                Icon(
                    imageVector = Lego.Default.ChevronRight(),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = lego_design_color_text_icon_white_1
                )
            }
        }
    }
}