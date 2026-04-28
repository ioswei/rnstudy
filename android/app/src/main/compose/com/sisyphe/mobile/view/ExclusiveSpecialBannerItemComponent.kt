package com.sisyphe.mobile.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoImage
import com.lego.design.lego_design_spacing_s
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.ExclusiveBannerEntityResponse
import com.sisyphe.mobile.R

/**
 * 独家专享 -编辑推荐item
 */
@Composable
fun ExclusiveSpecialBannerItemComponent(exclusiveBannerEntity: ExclusiveBannerEntityResponse.ExclusiveBannerEntity) {

    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp)) {

        Spacer(modifier = Modifier.height(lego_design_spacing_s))

        LegoImage(
            model = exclusiveBannerEntity.imgUrl,
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(2f, true)
                .clip(RoundedCornerShape(8.dp))
                .clickableNoInteraction {
                    jumpNewAction(
                        linkType = exclusiveBannerEntity.linkType,
                        skipValue = exclusiveBannerEntity.skipValue,
                        subSkipValue = exclusiveBannerEntity.subSkipValue,
                        subSkipType = exclusiveBannerEntity.subSkipType.toString(),
                        skipName = exclusiveBannerEntity.skipName,
                        sourceName = "独家专享"
                    )
                },
            contentScale = ContentScale.FillBounds,
            placeholder = painterResource(id = R.mipmap.lib_framework_pld_banner_square),
            error = painterResource(id = R.mipmap.lib_framework_pld_banner_square),
        )
    }
}