package com.sisyphe.mobile.components

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.LegoTabBar
import com.lego.TabBarType
import com.lego.basic.LegoResizeAutoFillImage
import com.lego.basic.LegoText
import com.lego.basic.dpToPx
import com.lego.basic.shiftShadow
import com.lego.button.LegoTextButton
import com.lego.button.LegoTextButtonSize
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_shadow_home_book_onwhite
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_title_serif_02_600
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.GuideLongClickComponent
import com.sisyphe.framework.utils.JumpSimilarityUtil
import com.sisyphe.gaea.pojo.response.CategoryEntity
import com.sisyphe.gaea.pojo.response.IndexModulePagerEntityByIdRequest
import com.sisyphe.gaea.pojo.response.RecommendCategoryModuleEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.viewModel.IndexViewModel
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.pick
import com.sisyphe.toolkit.slice
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 畅销推荐
 */
@ExperimentalFoundationApi
@Composable
internal fun RecommendComponent(
    indexViewModel: IndexViewModel, refreshDataBlock: (
        title: String?,
        categoryLabelList: List<CategoryEntity>?,
        categoryFirstPageList: List<RecommendCategoryModuleEntity.RecommendCategoryPageEntity>?
    ) -> Unit
) {
    //标题列表
    val categoryList by indexViewModel.categoryList.observeAsState(initial = arrayListOf())
    //内容列表
    val categoryProductList by indexViewModel.categoryProductList.observeAsState(initial = arrayListOf())
    //请求type
    val categoryCardType by indexViewModel.categoryCardType.observeAsState(initial = "")
    //标题
    val recommendTitle by indexViewModel.categoryBestsellingTitle.observeAsState("")
    val bestSellingType by indexViewModel.bestSellingType.observeAsState("")

    val animDuration = remember {
        mutableIntStateOf(0)
    }

    // 数据变化时回调adapter修改
    if (recommendTitle != null) {
        refreshDataBlock.invoke(recommendTitle, null, null)
    }
    if (categoryList != null) {
        refreshDataBlock.invoke(null, categoryList, null)
    }
    if (categoryProductList != null) {
        refreshDataBlock.invoke(null, null, categoryProductList)
    }

    val listState = rememberLazyListState()

    //tabBar定位
    val chooseIndex = indexViewModel.getCategoryBestSellingPosition().intValue
    LaunchedEffect(key1 = chooseIndex) {
        listState.scrollToItem(index = indexViewModel.getCategoryBestSellingItemPosition().value)
    }

    //位置主动滚动
    LaunchedEffect(categoryProductList) {
        listState.scrollToItem(index = indexViewModel.getCategoryBestSellingItemPosition().value)
    }

    //滑动位置记录
    LaunchedEffect(listState.firstVisibleItemIndex) {
        Handler(Looper.getMainLooper()).postDelayed({
            indexViewModel.updateCategoryBestSellingItemPosition(listState.firstVisibleItemIndex)
        }, 200)
    }

    /**
     * 排名图标
     */
    val iconList = mutableListOf(
        R.mipmap.ic_ranking_1,
        R.mipmap.ic_ranking_2,
        R.mipmap.ic_ranking_3,
        R.mipmap.ic_ranking_4,
        R.mipmap.ic_ranking_5,
        R.mipmap.ic_ranking_6,
        R.mipmap.ic_ranking_7,
        R.mipmap.ic_ranking_8,
        R.mipmap.ic_ranking_9,
        R.mipmap.ic_ranking_10,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {

        if (recommendTitle.isNotEmpty()) {
            Spacer(modifier = Modifier.height(32.dp))
        }

        //标题
        Row(
            modifier = Modifier.padding(
                start = 16.dp,
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            if (recommendTitle.isNotEmpty()) {
                LegoText(
                    modifier = Modifier.weight(1f, true),
                    text = recommendTitle,
                    attribute = lego_design_title_serif_02_600,
                    color = lego_design_color_text_icon_black_1
                )

                LegoTextButton(
                    modifier = Modifier.padding(end = lego_design_spacing_m),
                    size = LegoTextButtonSize.SIZE_M,
                    color = lego_design_color_text_icon_black_3,
                    contentStr = "更多",
                    iconRight = {
                        Icon(
                            imageVector = Lego.Default.ChevronRight(),
                            contentDescription = null,
                            tint = it
                        )
                    },
                ) {
                    //点击事件
                    ARouter.getInstance().build(Router.ActivityScope.brandHomeActivity).navigation()

                    when (bestSellingType) {
                        "SELL_WELL_RECOMMEND" -> {
                            /* 畅销推荐 */
                            trackLambda("MainPageRecommendAreaMoreButtonClick")
                        }
                    }
                }
            }
        }

        // 标题列表间距
        if (!categoryList.isNullOrEmpty()) {
            /* 有内容的时候 */
            Spacer(modifier = Modifier.height(lego_design_spacing_s))
        }

        //标题列表
        LegoTabBar(
            chooseIndex = indexViewModel.getCategoryBestSellingPosition(),
            leftPainter = painterResource(R.drawable.icon_app_tab_left),
            rightPaint = painterResource(R.drawable.icon_app_tab_right),
            startPadding = lego_design_spacing_m,
            tabBarList = categoryList.pick { it.categoryName },
            tabBarType = TabBarType.LEVEL_ICON,
            durationMillis = animDuration,
            itemClick = { position ->
                if (animDuration.value != position) {
                    //重新请求数据
                    animDuration.value = 250
                    indexViewModel.updateCategoryBestSellingItemPosition(0)
                    indexViewModel.updateCategoryBestSellingPosition(position)
                }

                indexViewModel.doGetRecommendBookForCompose(
                    IndexModulePagerEntityByIdRequest(
                        cardType = categoryCardType,
                        cardTypeId = categoryList.getOrNull(position)?.categoryCode ?: "",
                        pageNum = 1
                    )
                )
            }
        ) {
        }

        // 内容列表间距
        if (!categoryList.isNullOrEmpty()) {
            /* 有内容的时候 */
            Spacer(modifier = Modifier.height(lego_design_spacing_s))
        }

        val shadowWidth = 10.dp
        //容器宽度 100为标记宽+14.dp为间距+10.dp为阴影距离
        val boxWidth = (100.dp + shadowWidth + 14.dp).actualWidth()
        //书封宽度
        val coverWidth = 100.dp.actualWidth()
        val categoryProductListSubsection = categoryProductList.slice(3)
        //内容
        LazyRow(
            state = listState,
            flingBehavior = PagerLazyRowFlingBehavior(
                state = listState,
                maxWidth = ((boxWidth * 3)).dpToPx().toInt(),
                childNum = categoryProductListSubsection.size
            )
        ) {
            itemsIndexed(categoryProductListSubsection) { index, item ->
                repeat(item.size) { item1 ->
                    val count = item1 + (index * 3)
                    val data = item[item1]
                    RecommendItem(
                        data,
                        iconList[count],
                        count,
                        boxWidth,
                        coverWidth,
                        bestSellingType = bestSellingType,
                        categoryLabel = categoryList[indexViewModel.getCategoryBestSellingPosition().value].categoryName,
                        isLastItem = count + 1 == categoryProductList.size
                    ) {
                    }

                    when (bestSellingType) {
                        "SELL_WELL_RECOMMEND" -> {
                            /* 畅销推荐 */
                            LaunchedEffect(key1 = item[item1]) {
                                trackLambda("MainPageRecommendAreaGoodsCardView") {
                                    buildJsonObject {
                                        put("CurrentTab", categoryList[indexViewModel.getCategoryBestSellingPosition().value].categoryName)
                                        put("GoodsSpuCode", data.spuCode)
                                        put("GoodsSpuName", data.productName)
                                        put("DisplaySortNo", index + 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 底部间距
        if (categoryList.isNullOrEmpty()) {
            /* 有内容的时候 */
            Spacer(modifier = Modifier.height(lego_design_spacing_l))
        } else {
            if (recommendTitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(lego_design_spacing_xl))
            }
        }
    }
}

private fun clickItem(
    recommendCategoryPageEntity: RecommendCategoryModuleEntity.RecommendCategoryPageEntity,
    index: Int,
    bestSellingType: String,
    categoryLabel: String,
    clickBlock: (() -> Unit)
) {
    jumpGoodsDetails(spuCode = recommendCategoryPageEntity.spuCode)

    when (bestSellingType) {
        "SELL_WELL_RECOMMEND" -> {
            /* 畅销推荐 */
            trackLambda("MainPageRecommendAreaGoodsCardClick") {
                buildJsonObject {
                    put("CurrentTab", categoryLabel)
                    put("GoodsSpuCode", recommendCategoryPageEntity.spuCode)
                    put("GoodsSpuName", recommendCategoryPageEntity.productName)
                    put("DisplaySortNo", index + 1)
                }
            }
        }
    }
    clickBlock.invoke()
}


/**
 * 单个样式
 * 布局方式，单个item包含了左边的空白距离
 * @param recommendCategoryPageEntity 数据资源
 * @param resourceId 资源id
 * @param index 顺序
 * @param boxWidth 容器宽度
 * @param coverWidth 书封宽度
 */
@ExperimentalFoundationApi
@Composable
fun RecommendItem(
    recommendCategoryPageEntity: RecommendCategoryModuleEntity.RecommendCategoryPageEntity,
    resourceId: Int,
    index: Int,
    boxWidth: Dp,
    coverWidth: Dp,
    bestSellingType: String,
    categoryLabel: String,
    isLastItem: Boolean = false,
    clickBlock: (() -> Unit)
) {
    Box(
        modifier = Modifier
            .width(
                if (isLastItem) {
                    boxWidth + 20.dp
                } else {
                    if (index == 0) {
                        boxWidth - 6.dp
                    } else {
                        boxWidth
                    }
                }
            )
            //留出阴影的距离
            .padding(
                bottom = 10.dp,
                end = if (isLastItem) {
                    20.dp
                } else {
                    0.dp
                }
            )
            //层级顺序
            .zIndex((11 - index).toFloat())
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                clickItem(recommendCategoryPageEntity, index, bestSellingType, categoryLabel, clickBlock)
            }
    ) {
        Box(
            modifier = Modifier
                .background(Color.White)
                .align(Alignment.BottomEnd)
        ) {
            //书封
            GuideLongClickComponent { view, context ->
                LegoResizeAutoFillImage(
                    modifier = Modifier
                        .shiftShadow(attribute = lego_design_shadow_home_book_onwhite)
                        .width(coverWidth)
                        //5.dp是包含了设计图上的阴影距离
                        .height(coverWidth * 1.5f)
                        .background(Color.White)
                        .combinedClickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onLongClick = {
                            // 处理长按事件
                            if (recommendCategoryPageEntity.spuType == "1" || recommendCategoryPageEntity.spuType == "4") {
                                JumpSimilarityUtil.vibratorCompose(
                                    context = context,
                                    animationView = view,
                                    sharedElement = view,
                                    spuCode = recommendCategoryPageEntity.spuCode,
                                    appShowName = recommendCategoryPageEntity.productName,
                                    imageUrl = recommendCategoryPageEntity.coverUrl
                                )
                            }
                        }) {
                            clickItem(recommendCategoryPageEntity, index, bestSellingType, categoryLabel, clickBlock)
                        },
                    model = recommendCategoryPageEntity.coverUrl,
                    error = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                    placeholder = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                    resize = coverWidth,
                    quality = 70,
                )
            }
        }

        //图标
        Image(
            modifier = Modifier
                .width(coverWidth)
                .height(coverWidth * 0.9f)
                .align(alignment = Alignment.BottomStart)
                .offset(
                    x =
                    if (index == 0) {
                        //因为item为0的时候宽度不一样
                        (-14).dp
                    } else {
                        (-8).dp
                    }
                ),
            painter = painterResource(resourceId),
            contentDescription = "排名"
        )
    }
}