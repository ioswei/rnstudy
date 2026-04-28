package com.sisyphe.mobile.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.sisyphe.mobile.view.HeavySwitchBar


/**
 * 执行动画的副标题
 */
@Composable
internal fun HeavyDetailHighValueSubTabBar(
    isChooseSmallImage: MutableState<Boolean>,
    isNewHot: MutableState<Boolean>,
) {
    Row(
        modifier = Modifier.padding(
            start = lego_design_spacing_m,
            top = lego_design_spacing_xs,
            bottom = lego_design_spacing_xs,
            end = lego_design_spacing_m
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "最新",
            color = if (isNewHot.value) {
                lego_design_color_text_icon_black_3
            } else {
                lego_design_color_text_icon_brand_primary
            },
            modifier = Modifier.clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }) {
                isNewHot.value = false
            }

        )
        Text(
            text = "最热",
            modifier = Modifier
                .padding(start = 24.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }) {
                    isNewHot.value = true
                },
            color = if (isNewHot.value) {
                lego_design_color_text_icon_brand_primary
            } else {
                lego_design_color_text_icon_black_3
            },
        )

        Spacer(
            modifier = Modifier
                .width(0.dp)
                .weight(1f)
                .padding(end = lego_design_spacing_s),
        )

        HeavySwitchBar(
            block = { isCheck ->
                isChooseSmallImage.value = !isCheck
            },
            width = 64.dp,
            height = 24.dp,
            switchIsOpen = !isChooseSmallImage.value
        )
    }
}
