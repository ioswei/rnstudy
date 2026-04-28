package com.sisyphe.culture.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoResizeAutoFillImage
import com.lego.basic.LegoText
import com.lego.basic.shiftShadow
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_radius_xs
import com.lego.design.lego_design_shadow_l_ongray
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_title_serif_03_600
import com.lego.design.lego_design_title_serif_04_600
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.pojo.response.CultureProductListResponse.CultureProductListEntity
import com.sisyphe.gaea.pojo.response.CultureProductListResponse.CultureProductListEntity.VipProductType
import com.sisyphe.toolkit.toast

@Composable
internal fun VipsProductListComponent(
    modifier: Modifier = Modifier,
    cultureVipProductLocalViewModel: CultureVipProductLocalViewModel = viewModel(),
    oneKeyPurchaseClick: (List<CultureProductListEntity>) -> Unit
) {
    val vipProductList by cultureVipProductLocalViewModel.vipProductList.observeAsState(initial = arrayListOf())

    Column(
        modifier = modifier
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
            .padding(vertical = lego_design_spacing_s)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = lego_design_spacing_s),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LegoText(
                text = "相关作品",
                attribute = lego_design_title_serif_03_600,
                color = lego_design_color_text_icon_black_1,
            )

            AnimatedVisibility(
                visible = vipProductList.any { VipProductType.STATION_PRODUCT == it.type },
                enter = fadeIn() + scaleIn()
            ) {
                val context = LocalContext.current
                Box(
                    modifier = Modifier
                        .height(24.dp)
                        .border(
                            width = 1.dp,
                            color = lego_design_color_line_gray_2,
                            shape = RoundedCornerShape(lego_design_radius_xs)
                        )
                        .padding(horizontal = lego_design_spacing_s)
                        .clickable {
                            LoginJumpUtils.isLoginJump(context) {
                                oneKeyPurchaseClick(vipProductList.filter { VipProductType.STATION_PRODUCT == it.type })
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    LegoText(
                        text = "一键加购",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_1,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        val context = LocalContext.current
        LazyRow(
            modifier = Modifier
                .padding(top = lego_design_spacing_s)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = lego_design_spacing_s),
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_m)
        ) {
            itemsIndexed(vipProductList) { _, item ->
                Column(
                    modifier = Modifier
                        .width(100.dp.actualWidth())
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            if (VipProductType.STATION_PRODUCT == item.type) {
                                jumpGoodsDetails(spuCode = item.spuCode)
                            } else {
                                context.toast("非西西弗商品，无法查看更多详情")
                            }
                        }
                ) {
                    LegoResizeAutoFillImage(
                        model = item.imgUrl,
                        modifier = Modifier
                            .width(100.dp.actualWidth())
                            .aspectRatio(100f / 150f)
                            .shiftShadow(
                                attribute = lego_design_shadow_l_ongray,
                            ),
                        resize = 100.dp.actualWidth(),
                        quality = 70
                    )
                    LegoText(
                        text = item.spuName,
                        attribute = lego_design_title_serif_04_600,
                        color = lego_design_color_text_icon_black_1,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .width(100.dp.actualWidth())
                            .padding(top = lego_design_spacing_xs)
                    )
                }
            }
        }
    }
}

internal class CultureVipProductLocalViewModel : ViewModel() {

    var vipProductList = MutableLiveData<ArrayList<CultureProductListEntity>>()

    fun insertVipProductList(vipsList: List<CultureProductListEntity>) {
        val currentList = this.vipProductList.value ?: arrayListOf()
        currentList.clear()
        vipsList.forEach {
            currentList.add(it)
        }

        this.vipProductList.value = currentList
    }
}

@Preview
@Composable
private fun VipsProductListComponentPreview() {
    VipsProductListComponent(modifier = Modifier.fillMaxWidth()) {

    }
}