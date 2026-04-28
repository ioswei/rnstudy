package com.sisyphe.culture.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_serif_01_600
import com.sisyphe.culture.activity.view.CultureTitleViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

@Composable
internal fun CultureTitleComponent(modifier: Modifier = Modifier, cultureTitleViewModel: CultureTitleViewModel = viewModel()) {
    val city by remember { cultureTitleViewModel.city }
    val title by remember { cultureTitleViewModel.title }

    Box(modifier = modifier) {
        var indent by remember { mutableStateOf(0.sp) }

        LegoText(
            text = title,
            attribute = lego_design_title_serif_01_600,
            color = lego_design_color_text_icon_black_1,
            maxLines = 2,
            modifier = Modifier.fillMaxWidth(),
            style = LocalTextStyle.current.copy(
                textIndent = TextIndent(firstLine = indent)
            )
        )

        val density = LocalDensity.current
        Row(
            modifier = Modifier
                .padding(top = 4.dp)
                .height(22.dp)
                .background(color = lego_design_color_text_icon_brand_primary, shape = RoundedCornerShape(4.dp))
                .clickable {
                    ARouter
                        .getInstance()
                        .build(Router.ActivityScope.areaCultureList)
                        .withString(CommonConstant.BundleKey.CULTURE_ACTIVITY_CITY, city)
                        .navigation()
                }
                .onGloballyPositioned {
                    with(density) {
                        indent = (it.size.width + lego_design_spacing_xs.toPx()).toSp()
                    }
                },
        ) {
            Icon(
                imageVector = Lego.Line.Local(),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(20.dp)
                    .padding(start = lego_design_spacing_xxs)
                    .align(Alignment.CenterVertically)
            )
            LegoText(
                text = city,
                attribute = lego_design_label_03_400,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier
                    .padding(start = lego_design_spacing_xxs, end = lego_design_spacing_xs)
                    .align(Alignment.CenterVertically)
            )
        }
    }
}