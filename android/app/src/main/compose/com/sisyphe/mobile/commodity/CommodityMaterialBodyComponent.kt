package com.sisyphe.mobile.commodity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.sisyphe.gaea.pojo.response.CommodityAdvEntity
import com.sisyphe.gaea.pojo.response.CommodityBannerEntity
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity
import com.sisyphe.gaea.pojo.response.CommodityClassifyEntity
import com.sisyphe.gaea.pojo.response.CommodityNameEntity
import com.sisyphe.gaea.pojo.response.CommodityPromiseEntity
import com.sisyphe.gaea.pojo.response.CommodityRankEntity
import com.sisyphe.gaea.pojo.response.CommodityRecommendEntity
import com.sisyphe.gaea.pojo.response.CommodityRichTextEntity
import com.sisyphe.gaea.pojo.response.CommoditySalePropertiesEntity
import com.sisyphe.gaea.pojo.response.CommodityStoreEntity
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * 商详内容组件
 */
@Composable
fun CommodityMaterialBodyComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel,
    onSwitchProperties: () -> Unit = {},
    onGiftClick: (CommodityBasicEntity.GiftProductInfo) -> Unit
) {
    val density = LocalDensity.current
    val statusBarHeight = with(density) { WindowInsets.systemBars.getTop(density).toDp() }
    val lazyColumnState = rememberScrollState()
    val commodityStructList = remember { commodityMaterialViewModel.commodityStructList }
    /* 记录腰封是否存在，用于控制腰封与下一个模块的间距 */
    var isWaistSealVisible by remember { mutableStateOf(false) }
    val isPPTModel by remember { commodityMaterialViewModel.isPPTModel }

    Column(
        modifier = modifier
            .verticalScroll(state = lazyColumnState, enabled = !isPPTModel)
            .padding(bottom = lego_design_spacing_m),
    ) {
        commodityStructList.forEach { item ->
            when (item) {
                is CommodityBannerEntity -> {
                    val localConfiguration = LocalConfiguration.current
                    Box(
                        modifier = if (isPPTModel) {
                            Modifier
                                .fillMaxWidth()
                                .height(localConfiguration.screenHeightDp.dp + 42.dp)
                        } else {
                            Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .onGloballyPositioned {
                                    with(density) {
                                        /* 此处将首行模块的高度减去状态栏和ActionBar的高度是为了当页面滚动时首行刚好被ActionBar完全遮盖时ActionBar的背景透明度刚好为1，12dp 是全网独家条幅和Banner的重叠高度 */
//                                        commodityMaterialViewModel.syncFirstItemHeight(it.size.height - 44.dp.roundToPx() - statusBarHeight.roundToPx() - 12.dp.roundToPx())

                                        commodityMaterialViewModel.syncFirstItemHeight(
                                            80.dp
                                                .toPx()
                                                .roundToInt()
                                        )
                                    }
                                }
                        }
                    ) {
                        CommodityMaterialBannerComponent(
                            commodityMaterialViewModel = commodityMaterialViewModel,
                            commodityBannerEntity = item,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(color = Color.Black)
                        )

                        if (!isPPTModel) {
                            item.exclusive?.let {
                                isWaistSealVisible = true
                                CommodityWaistSealComponent(
                                    modifier = Modifier
                                        .offset(y = 30.dp),
                                    commodityExclusiveEntity = it
                                )
                            }
                        }
                    }
                }

                is CommodityBasicEntity -> {
                    P(
                        commodityMaterialViewModel = commodityMaterialViewModel,
                        commodityBasicEntity = item,
                        modifier = Modifier
                            .padding(top = if (isWaistSealVisible) 30.dp else 12.dp)
                            .padding(horizontal = lego_design_spacing_s)
                    )
                }

                is CommodityPromiseEntity -> {
                    Assure(
                        commodityMaterialViewModel = commodityMaterialViewModel,
                        commodityPromiseEntity = item,
                        modifier = Modifier
                            .padding(horizontal = lego_design_spacing_s)
                            .padding(top = lego_design_spacing_s)
                    )
                }

                is CommodityNameEntity -> {
                    T(
                        commodityNameEntity = item,
                        modifier = Modifier
                            .padding(horizontal = lego_design_spacing_s)
                            .padding(top = lego_design_spacing_xs)
                    )
                }

                is CommodityRankEntity -> {
                    B(
                        commodityRankEntity = item,
                        modifier = Modifier
                            .padding(horizontal = lego_design_spacing_s)
                            .padding(top = lego_design_spacing_s)
                    )
                }

                is CommoditySalePropertiesEntity -> {
                    if (item.authorList.isNotEmpty() || null != item.pressInfo || 1 < item.skuInfo.count) {
                        A(
                            commodityMaterialViewModel = commodityMaterialViewModel,
                            commoditySalePropertiesEntity = item,
                            modifier = Modifier
                                .padding(horizontal = lego_design_spacing_s)
                                .padding(top = lego_design_spacing_s),
                            onSwitchProperties = { onSwitchProperties() },
                            onGiftClick= { onGiftClick(it) }
                        )
                    }
                }

                is CommodityStoreEntity -> {
                    val isStoreModuleVisible by remember { commodityMaterialViewModel.isStoreModuleVisible }
                    if (isStoreModuleVisible) {
                        S(
                            commodityMaterialViewModel = commodityMaterialViewModel,
                            modifier = Modifier
                                .padding(horizontal = lego_design_spacing_s)
                                .fillMaxWidth()
                        )
                    }
                }

                is CommodityAdvEntity -> {
                    Adv(
                        commodityAdvEntity = item,
                        modifier = Modifier
                            .padding(horizontal = lego_design_spacing_s)
                            .padding(top = lego_design_spacing_s)
                    )
                }

                is CommodityRichTextEntity -> {
                    W(
                        commodityMaterialViewModel = commodityMaterialViewModel,
                        commodityRichTextEntity = item,
                        modifier = Modifier
                            .padding(horizontal = lego_design_spacing_s)
                            .padding(top = lego_design_spacing_s)
                    )
                }

                is CommodityRecommendEntity -> {
                    Recommend(
                        commodityMaterialViewModel = commodityMaterialViewModel,
                        modifier = Modifier
                            .padding(horizontal = lego_design_spacing_s)
                            .padding(top = lego_design_spacing_s)
                    )
                }

                is CommodityClassifyEntity -> {
                    C(
                        commodityMaterialViewModel = commodityMaterialViewModel,
                        commodityCategoryEntityList = item.frontCategoryTree,
                        modifier = Modifier
                            .padding(horizontal = lego_design_spacing_s)
                            .padding(top = lego_design_spacing_s)
                    )
                }
            }
        }
    }

    val firstItemHeight by remember { commodityMaterialViewModel.firstItemHeight }

    /* 监听滚动偏移量，处理ActionBar背景透明度 */
    LaunchedEffect(lazyColumnState.value) {
        val scrollOffset = lazyColumnState.value
        commodityMaterialViewModel.syncPageScrollOffsetHeight(scrollOffset)

        if (scrollOffset in 0..firstItemHeight) {
            commodityMaterialViewModel.changePageScrollOffsetHeight(scrollOffset)
        } else {
            commodityMaterialViewModel.changePageScrollOffsetHeight(firstItemHeight)
        }
    }

    val isScrollToTop by remember { commodityMaterialViewModel.isScrollToTop }

    /* 监听变量，将页面滚动到顶部 */
    LaunchedEffect(isScrollToTop) {
        if (isScrollToTop) {
            commodityMaterialViewModel.resetScrollStatus()
            launch {
                lazyColumnState.scrollTo(0)
            }
        }
    }

    LaunchedEffect(isPPTModel) {
        if (isPPTModel) {
            lazyColumnState.scrollTo(0)
        }
    }
}
