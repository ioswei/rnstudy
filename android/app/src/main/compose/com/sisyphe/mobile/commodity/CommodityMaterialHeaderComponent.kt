package com.sisyphe.mobile.commodity

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_spacing_xs

/**
 * 商详头部组件
 */
@Composable
fun CommodityMaterialHeaderComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel,
    onNavigationClick: () -> Unit = {},
    onShareClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .padding(horizontal = lego_design_spacing_xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val pageScrollOffsetHeightPercent by remember { commodityMaterialViewModel.pageScrollOffsetHeightPercent }

        IconButton(
            onClick = { onNavigationClick() },
            modifier = Modifier
                .background(
                    color = Color.Black.copy(alpha = (1F - pageScrollOffsetHeightPercent).coerceIn(0F..0.3F)),
                    shape = CircleShape
                )
                .width(36.dp)
                .aspectRatio(1f)
        ) {
            Image(
                imageVector = Lego.Default.ArrowLeft(),
                contentDescription = null,
                modifier = Modifier,
                contentScale = ContentScale.Crop,
                colorFilter = if (pageScrollOffsetHeightPercent in 0F..0.8F) ColorFilter.tint(Color.White) else ColorFilter.tint(Color.Black)
            )
        }

        val spuName by remember { commodityMaterialViewModel.spuName }

        LegoText(
            text = spuName,
            attribute = lego_design_label_01_500,
            color = lego_design_color_text_icon_black_1.copy(alpha = pageScrollOffsetHeightPercent),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = lego_design_spacing_xs)
                .align(Alignment.CenterVertically),
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )

        val isPPTModel by remember { commodityMaterialViewModel.isPPTModel }
        if (!isPPTModel) {
            IconButton(
                onClick = { onShareClick() },
                modifier = Modifier
                    .background(
                        color = Color.Black.copy(alpha = (1F - pageScrollOffsetHeightPercent).coerceIn(0F..0.3F)),
                        shape = CircleShape
                    )
                    .width(36.dp)
                    .aspectRatio(1f)
            ) {
                Image(
                    imageVector = Lego.Default.Share(),
                    contentDescription = null,
                    modifier = Modifier,
                    contentScale = ContentScale.Crop,
                    colorFilter = if (pageScrollOffsetHeightPercent in 0F..0.8F) ColorFilter.tint(Color.White) else ColorFilter.tint(Color.Black)
                )
            }
        } else {
            Spacer(modifier = Modifier.size(36.dp))
        }
    }
}
