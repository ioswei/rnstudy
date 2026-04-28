package com.sisyphe.culture.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_body_04_400
import com.lego.design.lego_design_color_background_gray_1
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xxxs

@Composable
internal fun CultureDetailAddressComponent(
    modifier: Modifier = Modifier,
    cultureDetailAddressViewModel: CultureDetailAddressViewModel = viewModel(),
    onNaviClick: () -> Unit
) {
    val stationName by remember { cultureDetailAddressViewModel.stationName }
    val address by remember { cultureDetailAddressViewModel.address }
//    val distance by remember { cultureDetailAddressViewModel.distance }

    Row(modifier = modifier) {
        Column(
            modifier = Modifier
                .padding(end = lego_design_spacing_m)
                .weight(1f)
                .align(Alignment.CenterVertically)
        ) {
            if (stationName.isNotEmpty()) {
                LegoText(
                    text = stationName,
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_1
                )
            }

            if ( address.isNotEmpty()) {
                LegoText(
                    text = address,
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.CenterVertically)
                .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                    onNaviClick()
                },
        ) {
            var width by remember { mutableStateOf(0.dp) }
            val density = LocalDensity.current

            Icon(
                imageVector = Lego.Line.Navigation(),
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .background(color = lego_design_color_background_gray_1, shape = CircleShape)
                    .padding(4.dp)
                    .onGloballyPositioned {
                        with(density) {
                            width = it.size.width.toDp()
                        }
                    }
            )
            LegoText(
                text = "导航",
                attribute = lego_design_body_04_400,
                color = lego_design_color_text_icon_black_4,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(start = 1.dp)
                    .padding(top = lego_design_spacing_xxxs)
            )
        }
    }
}

@Preview
@Composable
private fun CultureDetailAddressPreview() {
    CultureDetailAddressComponent(modifier = Modifier.background(color = Color.Red)) {

    }
}

internal class CultureDetailAddressViewModel() : ViewModel() {

    val distance = mutableStateOf("")

    val stationName = mutableStateOf("")

    val address = mutableStateOf("")

    fun updateDistance(distance: String) {
        this.distance.value = distance
    }

    fun updateStationName(stationName: String) {
        this.stationName.value = stationName
    }

    fun updateAddress(address: String) {
        this.address.value = address
    }
}