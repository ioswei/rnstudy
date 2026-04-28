package com.sisyphe.mobile.commodity

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_03_500
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_title_03_500
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 作者弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommodityMaterialAuthorDialogComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    ModalBottomSheet(
        shape = RoundedCornerShape(12.dp),
        onDismissRequest = {
            commodityMaterialViewModel.hideAuthorDialog()
        },
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(color = Color.White, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .padding(horizontal = lego_design_spacing_m)
            ) {
                LegoText(
                    text = "作者",
                    attribute = lego_design_title_03_500,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier.align(Alignment.Center)
                )

                IconButton(
                    onClick = {
                        commodityMaterialViewModel.hideAuthorDialog()
                    },
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Lego.Default.CloseRegular(),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                    )
                }
            }
        },
        modifier = modifier
            .fillMaxWidth()
    ) {
        val authorList = remember { commodityMaterialViewModel.authorList }
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Color.White)
                .padding(horizontal = lego_design_spacing_m),
            contentPadding = PaddingValues(vertical = lego_design_spacing_s),
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_m)
        ) {
            items(authorList) { commodityAuthorEntity ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.authorDetail)
                                .withString(CommonConstant.BundleKey.AUTHOR_CODE, commodityAuthorEntity.code)
                                .navigation()
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegoText(
                        text = commodityAuthorEntity.name,
                        attribute = lego_design_label_03_500,
                        color = lego_design_color_text_icon_black_1
                    )

                    Icon(
                        imageVector = Lego.Default.ArrowRight(),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = lego_design_color_text_icon_black_4
                    )
                }
            }

            item {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                )
            }
        }
    }
}