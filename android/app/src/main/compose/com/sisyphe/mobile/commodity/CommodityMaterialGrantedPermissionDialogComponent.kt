package com.sisyphe.mobile.commodity

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_background_gray_1
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_01_400
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs

@Composable
fun CommodityMaterialGrantedPermissionDialogComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    Dialog(
        onDismissRequest = {
            commodityMaterialViewModel.hideGrantPermissionDialog()
        },
        properties = DialogProperties()
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(color = Color.White, shape = RoundedCornerShape(8.dp))
                .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_m)
        ) {
            LegoText(
                text = "需要权限",
                attribute = lego_design_label_01_400,
                color = lego_design_color_text_icon_black_2,
                modifier = Modifier.align(Alignment.Start)
            )

            LegoText(
                text = "应用需要此权限才能正常工作，请前往设置页面开启权限",
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_2,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(top = lego_design_spacing_s)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = lego_design_spacing_m),
                horizontalArrangement = Arrangement.End
            ) {
                LegoText(
                    text = "取消",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                        .padding(end = lego_design_spacing_m)
                        .background(color = lego_design_color_background_gray_1, shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs)
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            commodityMaterialViewModel.hideGrantPermissionDialog()
                        }
                )

                val context = LocalContext.current
                LegoText(
                    text = "去开启",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_white_1,
                    modifier = Modifier
                        .background(color = lego_design_color_text_icon_brand_primary, shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs)
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            context.startActivity(
                                Intent().apply {
                                    setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                    val uri = Uri.fromParts("package", context.packageName, null)
                                    setData(uri)
                                }
                            )
                            commodityMaterialViewModel.hideGrantPermissionDialog()
                        }
                )
            }
        }
    }
}