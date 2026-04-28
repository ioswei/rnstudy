@file:OptIn(ExperimentalFoundationApi::class)

package com.sisyphe.mobile.view

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.toColorInt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gaea.viewModel.CategoryViewModel
import com.gaea.viewModel.HeavyDetailViewModel
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
import com.lego.LegoTabBar
import com.lego.TabBarType
import com.lego.basic.LegoResizeAutoFillImage
import com.lego.basic.LegoText
import com.lego.basic.shiftShadow
import com.lego.button.LegoBoxButton
import com.lego.button.LegoOutLineButton
import com.lego.button.LegoTextButton
import com.lego.button.LegoTextButtonSize
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_white_2
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_shadow_l_onwhite
import com.lego.design.lego_design_shadow_m_ongray
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_05_400
import com.lego.design.lego_design_title_serif_02_600
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.utils.GuideLongClickComponent
import com.sisyphe.framework.utils.JumpSimilarityUtil
import com.sisyphe.framework.view.ComposeRefreshNew
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NoMoreHintComponent
import com.sisyphe.gaea.pojo.CommonRequest
import com.sisyphe.gaea.pojo.request.ExquisiteSmallCardPageRequest
import com.sisyphe.gaea.pojo.response.CategoryEntity
import com.sisyphe.gaea.pojo.response.ExquisiteBigCardPageResponse
import com.sisyphe.gaea.pojo.response.ExquisiteSmallCardPageResponse
import com.sisyphe.gaea.pojo.response.MarketCategoryListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.viewModel.HeavyAggregateModel
import com.sisyphe.toolkit.pick
import com.sisyphe.toolkit.toast
import kotlinx.coroutines.launch

/**
 * 即将上架页面
 */
@Composable
fun ComingSoonDetailsView(
    selectTab: String? = null,
    viewModel: ComingSoonDetailsViewModel = viewModel(),
) {
    if (viewModel.selectTab == null) {
        selectTab?.let { viewModel.selectTab = selectTab }
    }
    ComingSoonDetailsScaffold(viewModel)
    viewModel.initData()
    viewModel.requestFilterCategoryList()
}

@SuppressLint("UnrememberedMutableState")
@Composable
internal fun ComingSoonDetailsScaffold(
    viewModel: ComingSoonDetailsViewModel,
) {
    var isScrollToTop by remember { mutableIntStateOf(1) }
    val scrollLazyState = rememberLazyListState()

    LaunchedEffect(isScrollToTop) {
        scrollLazyState.scrollToItem(0)
    }

    //标题栏显示或隐藏
    val isShowSubTitle = remember { mutableStateOf(true) }
    var lastScrollPosition = remember { 0 }
    var lastScrollOffset = remember { 0 }
    LaunchedEffect(key1 = scrollLazyState) {
        launch {
            snapshotFlow {
                Pair(
                    scrollLazyState.firstVisibleItemIndex,
                    scrollLazyState.firstVisibleItemScrollOffset
                )
            }
                .collect { (index, offset) ->
                    //标题的显示隐藏
                    val isScrollingDown =
                        index > lastScrollPosition || (index == lastScrollPosition && offset > lastScrollOffset)
                    if (lastScrollPosition == 0 && offset == 0 && index != 0) {
                        isShowSubTitle.value = true
                    } else {
                        isShowSubTitle.value = !isScrollingDown
                    }
                    lastScrollPosition = index
                    lastScrollOffset = offset
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {


        AnimatedVisibility(
            visible = isShowSubTitle.value
        ) {
            Column {
                // 一级分类选择器
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        LegoTabBar(
                            chooseIndex = remember {
                                mutableIntStateOf(viewModel.selectCategoryIndex)
                            },
                            tabBarList = viewModel.firstCategoryList.pick { it.categoryName },
                            tabBarType = TabBarType.LEVEL_TAG,
                            startPadding = lego_design_spacing_m,
                            itemClick = { position ->
                                //顶部分类点击切换
                                viewModel.isShowFilter = false
                                viewModel.resetFirstCategory(viewModel, position)

                                viewModel.updateSelectCategoryIndex(position)
                                isScrollToTop += 1
                            }
                        ) {}
                    }
                }

                // 子集分类展示
                if (viewModel.selectCategory != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .padding(lego_design_spacing_m, 0.dp, lego_design_spacing_m, 0.dp)
                    ) {
                        LegoTextButton(
                            contentStr =
                            if ((viewModel.topCurrentCategory?.categoryCode == null
                                        || viewModel.selectCategory?.categoryCode == viewModel.topCurrentCategory?.categoryCode) &&
                                viewModel.selectCategory?.categoryName?.contains("全部") != true
                            ) {
                                //顶层分类选中折起需显示全部xx
                                "全部${viewModel.selectCategory?.categoryName}"
                            } else {
                                //非顶层分类选中折起均不显示全部
                                val categoryEntity =
                                    viewModel.topCurrentCategory?.childList?.find { viewModel.selectCategory?.categoryCode == it.categoryCode }
                                categoryEntity?.categoryName
                                    ?: (viewModel.selectCategory?.categoryName ?: "")
                            },
                            size = LegoTextButtonSize.SIZE_M,
                            color = if (viewModel.selectCategory?.isFirstCategory == true) lego_design_color_text_icon_black_3 else lego_design_color_text_icon_brand_primary,
                            iconRight = {
                                Icon(
                                    imageVector = Lego.Default.ChevronDown(),
                                    contentDescription = null,
                                    tint = it
                                )
                            },
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            //分类筛选
                            viewModel.clickShowCategory(viewModel)
                            viewModel.isShowFilter = !viewModel.isShowFilter
                        }
                    }
                }
            }

        }

        // 展示图书列表
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val refreshState = rememberUltraSwipeRefreshState()
                ComposeRefreshNew(
                    onRefresh = { viewModel.refreshData() },
                    onLoadMore = { viewModel.loadMoreData() },
                    loadMoreEnabled = viewModel.loadMoreEnabled,
                    state = refreshState,
                ) {
                    LaunchedEffect(viewModel.refreshContentDataOk) {
                        if (viewModel.refreshContentDataOk) {
                            refreshState.isRefreshing = false
                            refreshState.isLoading = false
                        }
                    }
                    // 展示图书列表
                    LazyColumn(
                        state = scrollLazyState,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        if (viewModel.refreshContentData != 0) {
                            if (viewModel.selectCategoryIndex == 0) {
                                // 编辑推荐-大卡片
                                itemsIndexed(viewModel.bigCardList) { index, entity ->
                                    BigCardItemComponent(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                lego_design_spacing_m,
                                                if (index == 0) lego_design_spacing_xs else lego_design_spacing_m,
                                                lego_design_spacing_m,
                                                0.dp
                                            ),
                                        dataBean = entity
                                    )
                                }
                            } else {
                                // 分类图书-小卡片
                                itemsIndexed(viewModel.smallCardList) { index, entity ->
                                    SmallCardItemComponent(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                lego_design_spacing_m,
                                                if (index == 0) lego_design_spacing_xs else lego_design_spacing_m,
                                                lego_design_spacing_m,
                                                0.dp
                                            ),
                                        dataBean = entity
                                    )
                                }
                            }
                            if (!viewModel.loadMoreEnabled) {
                                item {
                                    NoMoreHintComponent()
                                }
                            }
                        }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                FailedComponent()
            }

            Box(modifier = Modifier.fillMaxSize()) {
                FilterCategoryComponent()
            }

        }
    }
}

private fun clickItemBig(
    dataBean: ExquisiteBigCardPageResponse.DataBean
) {
    jumpGoodsDetails(spuCode = dataBean.spuCode)
}

/**
 * 编辑推荐-大卡片
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BigCardItemComponent(
    modifier: Modifier = Modifier,
    dataBean: ExquisiteBigCardPageResponse.DataBean
) {
    val coverWidth = 120.dp.actualWidth()

    val themeColor = try {
        if (dataBean.themeColor.isNotEmpty()) {
            Color(dataBean.themeColor.toColorInt())
        } else {
            Color.White
        }
    } catch (e: Exception) {
        Color.White
    }

    Column(
        modifier = modifier
            .background(
                color = themeColor,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(lego_design_spacing_s)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                clickItemBig(dataBean)
            }
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // 书封
            GuideLongClickComponent { view, context ->
                LegoResizeAutoFillImage(
                    model = dataBean.coverUrl,
                    modifier = Modifier
                        .width(coverWidth)
                        .aspectRatio(.67f)
                        .shiftShadow(
                            attribute = lego_design_shadow_m_ongray
                        )
                        .background(color = Color.White)
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onLongClick = {
                                // 处理长按事件
                                if (dataBean.spuType == 1 || dataBean.spuType == 4) {
                                    JumpSimilarityUtil.vibratorCompose(
                                        context = context,
                                        animationView = view,
                                        sharedElement = view,
                                        spuCode = dataBean.spuCode,
                                        appShowName = dataBean.bookName,
                                        imageUrl = dataBean.coverUrl
                                    )
                                }
                            }) {
                            clickItemBig(dataBean)
                        },
                    error = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                    placeholder = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                    resize = coverWidth,
                    quality = 70,
                )
            }
            Spacer(modifier = Modifier.width(lego_design_spacing_s))
            Column(modifier = Modifier.weight(1f)) {
                // 标题
                LegoText(
                    text = dataBean.bookName,
                    attribute = lego_design_title_serif_02_600,
                    color = if (1 == dataBean.textColor) Color.White else Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(lego_design_spacing_xs))

                // 作者
                LegoText(
                    text = dataBean.authorName,
                    attribute = lego_design_label_03_400,
                    color = if (1 == dataBean.textColor) lego_design_color_text_icon_white_2 else lego_design_color_text_icon_black_3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(lego_design_spacing_xxxs))

                // 出版社
                LegoText(
                    text = dataBean.publishing,
                    attribute = lego_design_label_03_400,
                    color = if (1 == dataBean.textColor) lego_design_color_text_icon_white_2 else lego_design_color_text_icon_black_3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(lego_design_spacing_xs))

                // 标签
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    // 出版公司标签
                    if (dataBean.publishCompany.isNotEmpty()) {
                        Box(
                            modifier = Modifier,
                            contentAlignment = Alignment.Center
                        ) {
                            LegoText(
                                text = dataBean.publishCompany,
                                attribute = lego_design_label_03_400,
                                color = lego_design_color_text_icon_white_2,
                                modifier = Modifier
                                    .padding(horizontal = lego_design_spacing_xs)
                            )
                        }
                    }
                    // 分类标签
                    dataBean.categoryFlagList.forEach {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = Color(0xB2FFFFFF),
                                    shape = RoundedCornerShape(4.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            LegoText(
                                text = it.categoryName,
                                attribute = lego_design_label_03_400,
                                color = lego_design_color_text_icon_black_2,
                                modifier = Modifier
                                    .padding(horizontal = lego_design_spacing_xs)
                            )
                        }
                    }
                }

                // 预计上市时间
                if (dataBean.pressDate.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(lego_design_spacing_xs))

                    LegoText(
                        text = "预计上市时间:${dataBean.pressDate}",
                        attribute = lego_design_label_03_400,
                        color = if (1 == dataBean.textColor) lego_design_color_text_icon_white_2 else lego_design_color_text_icon_black_3,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(lego_design_spacing_s))

        // 推荐文案
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color(0xB2FFFFFF),
                    shape = RoundedCornerShape(4.dp)
                )
        ) {
            LegoText(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(8.dp),
                text = dataBean.recommendContent,
                attribute = lego_design_title_05_400,
                color = lego_design_color_text_icon_black_2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2,
                maxLines = 2,
            )
        }
    }
}

private fun clickItemSmall(
    dataBean: ExquisiteSmallCardPageResponse.DataBean
) {
    jumpGoodsDetails(spuCode = dataBean.spuCode)
}

/**
 * 分类图书-小卡片
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmallCardItemComponent(
    modifier: Modifier = Modifier,
    dataBean: ExquisiteSmallCardPageResponse.DataBean
) {
    val coverWidth = 100.dp.actualWidth()
    Row(
        modifier = modifier.then(
            Modifier
                .fillMaxWidth()
                .clickable { clickItemSmall(dataBean) })
    ) {
        GuideLongClickComponent { view, context ->
            // 书封
            LegoResizeAutoFillImage(
                model = dataBean.appImage,
                modifier = Modifier
                    .width(coverWidth)
                    .aspectRatio(.67f)
                    .shiftShadow(attribute = lego_design_shadow_l_onwhite)
                    .background(color = Color.White)
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onLongClick = {
                            // 处理长按事件
                            if (dataBean.contentType == 1 || dataBean.contentType == 4) {
                                JumpSimilarityUtil.vibratorCompose(
                                    context = context,
                                    animationView = view,
                                    sharedElement = view,
                                    spuCode = dataBean.spuCode,
                                    appShowName = dataBean.spuName,
                                    imageUrl = dataBean.appImage
                                )
                            }
                        }) {
                        clickItemSmall(dataBean)
                    },
                error = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                placeholder = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                resize = coverWidth,
                quality = 70,
            )
        }

        Spacer(modifier = Modifier.width(lego_design_spacing_s))

        Column(modifier = Modifier.weight(1f)) {
            // 标题
            LegoText(
                text = dataBean.spuName,
                attribute = lego_design_title_serif_02_600,
                color = Color.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // 作者||出版社
            if (dataBean.authorName.isNotEmpty() || dataBean.pressName.isNotEmpty()) {
                Spacer(modifier = Modifier.height(lego_design_spacing_xxs))

                if (dataBean.authorName.isNotEmpty()) {
                    LegoText(
                        text = dataBean.authorName,
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_4,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (dataBean.pressName.isNotEmpty()) {
                    LegoText(
                        text = dataBean.pressName,
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_4
                    )
                }

            }

            // 9字推荐||独家信息||畅销信息||人气信息
            if (dataBean.recommendation9w.isNotEmpty() || dataBean.exclusiveInfo.isNotEmpty() ||
                dataBean.sellWellInfo.isNotEmpty() || dataBean.popularityInfo.isNotEmpty()
            ) {
                Spacer(modifier = Modifier.height(lego_design_spacing_xs))

                // 9字推荐
                if (dataBean.recommendation9w.isNotEmpty()) {
                    LegoText(
                        text = dataBean.recommendation9w,
                        modifier = Modifier
                            .height(18.dp)
                            .fillMaxWidth(),
                        color = lego_design_color_text_icon_black_2,
                        attribute = lego_design_label_03_400,
                    )
                }

                if (dataBean.exclusiveInfo.isNotEmpty() || dataBean.sellWellInfo.isNotEmpty() ||
                    dataBean.popularityInfo.isNotEmpty()
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(),
                        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                    ) {
                        // 独家信息
                        dataBean.exclusiveInfo.apply {
                            if (this.isNotEmpty()) {
                                LegoText(
                                    text = this,
                                    color = Color(0xFF046626),
                                    attribute = lego_design_label_05_400,
                                    modifier = Modifier
                                        .height(14.dp)
                                )
                            }
                        }

                        // 畅销信息
                        dataBean.sellWellInfo.apply {
                            if (this.isNotEmpty()) {
                                LegoText(
                                    text = this,
                                    color = Color(0xFFCC8931),
                                    attribute = lego_design_label_05_400,
                                    modifier = Modifier
                                        .height(14.dp)
                                )
                            }
                        }

                        // 人气信息
                        dataBean.popularityInfo.apply {
                            if (this.isNotEmpty()) {
                                LegoText(
                                    text = this,
                                    color = Color(0xFFCC8931),
                                    attribute = lego_design_label_05_400,
                                    modifier = Modifier
                                        .height(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (dataBean.pressDate.isNotEmpty()) {
                Spacer(modifier = Modifier.height(lego_design_spacing_xs))
                LegoText(
                    text = "预计上市时间:${dataBean.pressDate}",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_4
                )
            }
        }
    }
}

/**
 * 网络错误展示
 */
@Composable
private fun FailedComponent(viewModel: ComingSoonDetailsViewModel = viewModel()) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context -> FailedView(context) },
        update = { failedView ->
            if (viewModel.refreshContentData >= 0) {
                failedView.apply {
                    if (!context.networkAvailable()) {
                        //没有网络
                        setFailedType(FailedView.V2_NET_FAIL)
                        context.toast("网络不可用，请稍后再试")
                    } else {
                        //有网络
                        if (viewModel.dataCount == 0) {
                            if (viewModel.failType == FailedView.V2_FAILED_FAIL) {
                                setFailedType(FailedView.V2_FAILED_FAIL)
                            } else {
                                setFailedType(FailedView.V2_NO_DATA)
                            }
                        } else {
                            setFailedType(FailedView.FAILED_NORMAL)
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun FilterCategoryComponent(viewModel: ComingSoonDetailsViewModel = viewModel()) {
    if (viewModel.isShowFilter) {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(Color(0x80000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                viewModel.isShowFilter = false
            })
    }
    AnimatedVisibility(
        modifier = Modifier.fillMaxWidth(),
        visible = viewModel.isShowFilter,
    ) {
        ComingSoonFilterCategory { _: Int, _: Int, category: MarketCategoryListResponse.MarketCategoryEntity? ->
            viewModel.isShowFilter = false
            category?.let {
                viewModel.updateSelectCategory(
                    CategoryEntity(
                        categoryName =
                        if (category.childList.size > 0 && category.categoryCode == category.childList[0].categoryCode) {
                            category.childList[0].categoryName
                        } else {
                            category.categoryName
                        },
                        categoryFullCode = category.categoryFullCode,
                        categoryCode = category.categoryCode,
                        isFirstCategory = (category.level == 1)
                    )
                )
            }
        }
    }
}

/**
 * 分类filter
 */
@Composable
private fun ComingSoonFilterCategory(
    categoryViewModel: ComingSoonDetailsViewModel = viewModel(),
    block: (
        parentPosition: Int, childPosition: Int, category: MarketCategoryListResponse.MarketCategoryEntity?
    ) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(390f / 372f)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .background(Color.White)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(Color.White)
                    .weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth()
                        .padding(bottom = 64.dp)
                ) {
                    val secCategoryList = categoryViewModel.topCurrentCategory?.childList
                        ?: mutableListOf()//tempLeftCategory?.childList ?: mutableListOf()
                    items(secCategoryList.size) { index ->
                        val item = secCategoryList[index]
                        if (index != 0) {
                            Spacer(modifier = Modifier.height(5.dp))
                        }
                        Box(modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .clickable {
                                categoryViewModel.leftCategory =
                                    categoryViewModel.topCurrentCategory
                                categoryViewModel.currentCategory = item
                                categoryViewModel.rightCategory = item
                                categoryViewModel.leftPosition = index
                                categoryViewModel.rightPosition = 0
                            }) {
                            //指示器
                            if (categoryViewModel.leftPosition == index) {
                                Icon(
                                    imageVector = Lego.Default.Left(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(22.dp)
                                        .align(Alignment.CenterStart)
                                        .padding(start = 10.dp),
                                )
                            }
                            //类目名称
                            Text(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 25.dp),
                                text = secCategoryList[index].categoryName,
                                fontWeight = if (categoryViewModel.leftPosition == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (categoryViewModel.leftPosition == index) Color.Black else Color.Gray
                            )
                        }
                    }
                }


                HorizontalDivider(
                    color = Color(0xCCF5F5F5), thickness = 0.5.dp, modifier = Modifier
                        .padding(bottom = 64.dp)
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                )

                LegoOutLineButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(start = 18.dp, end = 18.dp, bottom = lego_design_spacing_s),
                    isBlockButton = true,
                    contentStr = "重置",
                    onClick = {
                        categoryViewModel.leftCategory = categoryViewModel.topCurrentCategory
                        categoryViewModel.currentCategory = categoryViewModel.topCurrentCategory
                        categoryViewModel.rightCategory =
                            categoryViewModel.topCurrentCategory?.childList?.get(0)
                        categoryViewModel.leftPosition = 0
                        categoryViewModel.rightPosition = 0
                        block.invoke(
                            categoryViewModel.leftPosition,
                            categoryViewModel.leftPosition,
                            categoryViewModel.currentCategory
                        )
                    })
            }
            //分割线
            VerticalDivider(
                color = Color(0xCCF5F5F5),
                thickness = 0.5.dp,
                modifier = Modifier.padding(bottom = 64.dp)
            )
            //三级类目
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(Color.White)
                    .weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth()
                        .padding(bottom = 64.dp)
                ) {
                    val thirdCategoryList = categoryViewModel.rightCategory?.childList
                        ?: mutableListOf()//tempRightCategory?.childList
                    items(thirdCategoryList.size) { index ->
                        val item = thirdCategoryList[index]
                        if (index != 0) {
                            Spacer(modifier = Modifier.height(5.dp))
                        }
                        Box(modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .clickable {
                                categoryViewModel.currentCategory = item
                                categoryViewModel.rightPosition = index
                            }) {
                            //选中指示器
                            if (categoryViewModel.rightPosition == index) {
                                Icon(
                                    imageVector = Lego.Default.Left(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(22.dp)
                                        .align(Alignment.CenterStart)
                                        .padding(start = 10.dp),
                                )
                            }
                            Text(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 25.dp),
                                text = item.categoryName,
                                fontWeight = if (categoryViewModel.rightPosition == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (categoryViewModel.rightPosition == index) Color.Black else Color.Gray
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = Color(0xCCF5F5F5), thickness = 0.5.dp, modifier = Modifier
                        .padding(bottom = 64.dp)
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                )

                LegoBoxButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(start = 18.dp, end = 18.dp, bottom = lego_design_spacing_s),
                    isBlockButton = true,
                    contentStr = "确定"
                ) {
                    block.invoke(
                        categoryViewModel.leftPosition,
                        categoryViewModel.leftPosition,
                        categoryViewModel.currentCategory
                    )
                }
            }
        }

        HorizontalDivider(
            color = Color(0xCCF5F5F5), thickness = 0.5.dp, modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        )

    }
}

@SuppressLint("MutableCollectionMutableState")
class ComingSoonDetailsViewModel : ViewModel() {

    var heavyDetailViewModel: HeavyDetailViewModel? = null
    var heavyAggregateViewModel: HeavyAggregateModel? = null
    var categoryViewModel: CategoryViewModel? = null

    // 分类列表
    var firstCategoryList: MutableList<CategoryEntity> by mutableStateOf(mutableListOf())

    // 大卡片列表
    var bigCardList: MutableList<ExquisiteBigCardPageResponse.DataBean> by mutableStateOf(
        mutableListOf()
    )

    // 小卡片列表
    var smallCardList: MutableList<ExquisiteSmallCardPageResponse.DataBean> by mutableStateOf(
        mutableListOf()
    )

    // 选中分类
    var selectCategory: CategoryEntity? by mutableStateOf(null)

    // 错误类型
    var failType: Int by mutableIntStateOf(FailedView.FAILED_NORMAL)

    // 是否显示分类弹窗
    var isShowFilter: Boolean by mutableStateOf(false)

    // 是否可以加载更多
    var loadMoreEnabled: Boolean by mutableStateOf(true)

    var dataCount: Int = 0

    var selectTab: String? = null
        set(value) {
            selectCategoryIndex = when (value) {
                ComingSoonDetailsSelectTab.EditorChoice.name -> 0
                ComingSoonDetailsSelectTab.AllPicked.name -> 1
                ComingSoonDetailsSelectTab.OtherCategory.name -> 2
                else -> 0
            }
            field = value
        }

    // 选中分类index
    var selectCategoryIndex: Int = 0

    // 刷新内容
    var refreshContentData: Int by mutableIntStateOf(0)

    // 刷新内容是否完成
    var refreshContentDataOk: Boolean by mutableStateOf(true)

    // 本地分类
    private val localCategory = mutableListOf(
        CategoryEntity(categoryCode = "-1", "编辑推荐"),
        CategoryEntity(categoryCode = "-2", "全部精选"),
    )

    private var pageIndex = 1
    private val pageSize = 10

    /**
     * 更新选中分类的index
     */
    fun updateSelectCategoryIndex(index: Int) {
        selectCategoryIndex = index
        selectCategory = if (index > 1) {
            firstCategoryList.getOrNull(index)?.let { category ->
                category.localSaveCategoryBean.apply {
                    this@ComingSoonDetailsViewModel.topCurrentCategory = this.topCurrentCategory
                    this@ComingSoonDetailsViewModel.currentCategory = this.currentCategory
                    this@ComingSoonDetailsViewModel.leftCategory = this.leftCategory
                    this@ComingSoonDetailsViewModel.rightCategory = this.rightCategory
                    this@ComingSoonDetailsViewModel.leftPosition = this.leftPosition
                    this@ComingSoonDetailsViewModel.rightPosition = this.rightPosition
                }.categoryEntity ?: run {
                    category.apply { isFirstCategory = true }
                }
            }
        } else null
        requestContentList()
    }

    /**
     * 更新选中分类的index
     */
    fun updateSelectCategory(categoryEntity: CategoryEntity) {
        selectCategory = categoryEntity
        firstCategoryList.getOrNull(selectCategoryIndex)?.localSaveCategoryBean?.apply {
            this.categoryEntity = categoryEntity
            this.topCurrentCategory = this@ComingSoonDetailsViewModel.topCurrentCategory
            this.currentCategory = this@ComingSoonDetailsViewModel.currentCategory
            this.leftCategory = this@ComingSoonDetailsViewModel.leftCategory
            this.rightCategory = this@ComingSoonDetailsViewModel.rightCategory
            this.leftPosition = this@ComingSoonDetailsViewModel.leftPosition
            this.rightPosition = this@ComingSoonDetailsViewModel.rightPosition
        }
        requestContentList()
    }

    fun initData() {
        refreshContentData = 0
        requestCategoryList()
        requestContentList()
    }

    fun loadMoreData() {
        if (selectCategoryIndex == 0) {
            requestBigCardList()
        } else {
            requestSmallCardList()
        }
    }

    fun refreshData() {
        requestContentList()
    }

    private fun requestContentList() {
        if (selectCategoryIndex == 0) {
            requestBigCardList(true)
        } else {
            requestSmallCardList(true)
        }
    }

    /**
     * 请求精选分类
     */
    private fun requestCategoryList() {
        heavyDetailViewModel?.soonUpSmallCardCategoryList()?.observeForever {
            it.response?.let { response ->
                firstCategoryList = mutableListOf<CategoryEntity>().apply {
                    addAll(localCategory)
                    addAll(response.data)
                }
            } ?: it.errorResponse?.let {
                firstCategoryList = mutableListOf<CategoryEntity>().apply {
                    addAll(localCategory)
                }
            }
            heavyAggregateViewModel?.hasGetData?.value = true
        }
    }

    /**
     * 请求大卡片列表
     */
    private fun requestBigCardList(isFirst: Boolean = false) {
        refreshContentDataOk = false
        if (isFirst) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        heavyDetailViewModel?.soonUpBigCardPage(
            CommonRequest(pageSize = pageSize, pageNum = pageIndex)
        )?.observeForever {
            viewModelScope.launch {
                it.response?.let { response ->
                    if (pageIndex == 1) {
                        bigCardList.apply {
                            clear()
                            addAll(response.data.records)
                        }
                    } else {
                        bigCardList.apply {
                            addAll(response.data.records)
                        }
                    }
                    refreshContentData += 1
                    loadMoreEnabled = response.data.hasNextPage
                } ?: it.errorResponse?.let {}
                dataCount = bigCardList.size
                refreshContentDataOk = true
            }
        }
    }

    /**
     * 请求小卡片列表
     */
    private fun requestSmallCardList(isFirst: Boolean = false) {
        refreshContentDataOk = false
        if (isFirst) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        heavyDetailViewModel?.soonUpSmallCardPage(
            ExquisiteSmallCardPageRequest(
                categoryFullCode = selectCategory?.getRequestCategoryCode() ?: "",
                pageNum = pageIndex,
                pageSize = pageSize
            )
        )?.observeForever {
            viewModelScope.launch {
                it.response?.let { response ->
                    if (pageIndex == 1) {
                        smallCardList.apply {
                            clear()
                            addAll(response.data.records)
                        }
                    } else {
                        smallCardList.apply {
                            addAll(response.data.records)
                        }
                    }
                    refreshContentData += 1
                    loadMoreEnabled = response.data.hasNextPage
                } ?: it.errorResponse?.let {}
                dataCount = smallCardList.size
                refreshContentDataOk = true
            }
        }
    }

    // 分类列表
    var categoryList: MutableList<MarketCategoryListResponse.MarketCategoryEntity> by mutableStateOf(
        mutableListOf()
    )

    //回显使用
    var topCurrentCategory: MarketCategoryListResponse.MarketCategoryEntity? = null
    var currentCategory: MarketCategoryListResponse.MarketCategoryEntity? by mutableStateOf(null)
    var leftCategory: MarketCategoryListResponse.MarketCategoryEntity? by mutableStateOf(null)
    var rightCategory: MarketCategoryListResponse.MarketCategoryEntity? by mutableStateOf(null)
    var leftPosition: Int by mutableIntStateOf(0)
    var rightPosition: Int by mutableIntStateOf(0)

    //二级查询
    private fun queryFirstCategory(categoryCode: String): MarketCategoryListResponse.MarketCategoryEntity? {
        //一级查询
        val categoryEntity = categoryList.find {
            it.categoryCode == categoryCode
        }
        if (categoryEntity?.childList?.get(0)?.categoryName == "全部${categoryEntity?.categoryName}") {
            categoryEntity.childList[0].categoryCode = categoryCode
            categoryEntity.childList[0].categoryFullCode = categoryEntity.categoryFullCode
        }
        return categoryEntity
    }

    /**
     * 重置一级分类后处理
     */
    fun resetFirstCategory(viewModel: ComingSoonDetailsViewModel, position: Int) {
        val category = viewModel.firstCategoryList.getOrNull(position)?.categoryCode?.let {
            queryFirstCategory(it)
        }
        category?.categoryName = viewModel.firstCategoryList.getOrNull(position)?.categoryName ?: ""
        topCurrentCategory = category
        currentCategory = null
        leftCategory = null
        rightCategory = topCurrentCategory?.childList?.get(0)
        leftPosition = 0
        rightPosition = 0
    }

    /**
     * 点击选中分类
     */
    fun clickShowCategory(viewModel: ComingSoonDetailsViewModel) {
        if (topCurrentCategory == null) {
            topCurrentCategory =
                viewModel.selectCategory?.categoryCode?.let { queryFirstCategory(it) }
            topCurrentCategory?.categoryFullName = viewModel.selectCategory?.categoryName ?: ""
        }
    }


    /**
     * 请求筛选分类数据
     */
    fun requestFilterCategoryList() {
        categoryViewModel?.marketCategoryList()?.observeForever {
            viewModelScope.launch {
                val data = it.cacheResponse?.data
                data?.forEach { sec ->
                    sec.childList.add(
                        0,
                        MarketCategoryListResponse.MarketCategoryEntity(
                            categoryName = "全部${sec.categoryName}",
                            categoryFullName = "全部${sec.categoryName}",
                            categoryFullCode = sec.categoryFullCode
                        )
                    )
                    sec.childList.forEach { third ->
                        if (third.childList.size > 0) {
                            third.childList.add(
                                0,
                                MarketCategoryListResponse.MarketCategoryEntity(
                                    categoryCode = third.categoryCode,
                                    categoryName = "全部${third.categoryName}",
                                    categoryFullName = "全部${third.categoryName}",
                                    categoryFullCode = third.categoryFullCode
                                )
                            )
                        }
                    }
                }
                data?.let { list -> categoryList.addAll(list) }
            }
        }
    }

}

enum class ComingSoonDetailsSelectTab {
    /**编辑推荐*/
    EditorChoice,

    /**全部精选*/
    AllPicked,

    /**其它分类*/
    OtherCategory
}