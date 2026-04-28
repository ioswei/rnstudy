package com.sisyphe.mobile.commodity

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoAutoFillImage
import com.sisyphe.framework.actualWidth
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundDetailViewModel

@Composable
fun CommodityMaterialLargeImageDialogComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel,
    shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel()
) {
    val imageUrl by remember { commodityMaterialViewModel.productImgUrl }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(color = Color.Black)
            .clickable {
                commodityMaterialViewModel.hideOnLargeImageDialog()
                shopAroundDetailViewModel.isShowBigImage.value = false
            },
        contentAlignment = Alignment.Center
    ) {
        LegoAutoFillImage(
            model = imageUrl,
            modifier = Modifier
                .width(160.dp.actualWidth())
                .aspectRatio(160f / 240f)
                .align(Alignment.Center)
                .background(color = Color.White),
        )
    }
}