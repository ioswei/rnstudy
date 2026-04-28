package com.sisyphe.order

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_brand_primary_2
import com.lego.design.lego_design_color_background_brand_primary_7
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_title_04_500
import com.lego.design.lego_design_title_05_500
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.mobile.tool.PhoneNumUtils

@Composable
internal fun IntegralOrderConfirmAddressComponent(
    modifier: Modifier = Modifier,
    viewModel: IntegralOrderConfirmAddressViewModel = viewModel(),
    onAddressClick: (UserAddressListResponseX.DataBean?) -> Unit
) {
    val addressBean by remember { viewModel.addressBean }

    Row(
        modifier = modifier
            .requiredHeightIn(min = 96.dp)
            .background(color = Color.White)
            .padding(lego_design_spacing_m)
            .clickable {
                onAddressClick(addressBean)
            },
    ) {
        addressBean.let {
            if (null != it) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .align(Alignment.CenterVertically)
                ) {
                    Row(modifier = Modifier) {
                        LegoText(
                            text = it.addressee,
                            attribute = lego_design_title_04_500,
                            color = lego_design_color_text_icon_black_1
                        )

                        val areaCodeVal = PhoneNumUtils.switchAreaCode(it.areaCode)

                        LegoText(
                            text = String.format(
                                "%s %s****%s",
                                areaCodeVal,
                                it.telephone.substring(0, 3),
                                it.telephone.substring(7, it.telephone.length)
                            ),
                            attribute = lego_design_title_04_500,
                            color = lego_design_color_text_icon_black_1,
                            modifier = Modifier.padding(start = lego_design_spacing_s)
                        )
                    }

                    Row(modifier = Modifier.padding(top = lego_design_spacing_xs)) {
                        if (1 == it.isDefault) {
                            LegoText(
                                text = "默认",
                                attribute = lego_design_title_05_500,
                                color = lego_design_color_text_icon_brand_primary,
                                modifier = Modifier
                                    .padding(end = lego_design_spacing_xs)
                                    .height(18.dp)
                                    .border(width = .5.dp, color = lego_design_color_background_brand_primary_7, shape = CircleShape)
                                    .background(color = lego_design_color_background_brand_primary_2, shape = CircleShape)
                                    .padding(horizontal = 8.dp)
                            )
                        }

                        LegoText(
                            text = "${it.provinceName}${it.cityName}${it.areaName}\u0020${it.address}",
                            attribute = lego_design_title_04_500,
                            color = lego_design_color_text_icon_black_3,
                            modifier = Modifier
                        )
                    }
                }
            } else {
                LegoText(
                    text = "新增收货地址",
                    attribute = lego_design_title_04_500,
                    color = lego_design_color_text_icon_black_3,
                    modifier = Modifier
                        .weight(1f)
                        .align(Alignment.CenterVertically)
                )
            }
        }

        Icon(
            imageVector = Lego.Default.ArrowRight(),
            contentDescription = null,
            tint = lego_design_color_text_icon_black_4,
            modifier = Modifier
                .align(Alignment.CenterVertically)
        )
    }
}

internal class IntegralOrderConfirmAddressViewModel() : ViewModel() {

    val addressBean = mutableStateOf<UserAddressListResponseX.DataBean?>(null)

    fun updateAddressBean(addressBean: UserAddressListResponseX.DataBean) {
        this.addressBean.value = addressBean
    }
}

@Preview
@Composable
private fun IntegralOrderConfirmAddressPreview() {
    IntegralOrderConfirmAddressComponent {

    }
}