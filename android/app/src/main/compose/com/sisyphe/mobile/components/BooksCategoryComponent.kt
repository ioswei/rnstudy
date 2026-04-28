package com.sisyphe.mobile.components

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lego.LegoTabBar
import com.lego.TabBarType
import com.lego.basic.LegoResizeAutoFillImage
import com.lego.basic.LegoResizeImage
import com.lego.basic.LegoText
import com.lego.basic.dpToPx
import com.lego.basic.shiftShadow
import com.lego.design.lego_design_color_background_brand_primary_7
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_04_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_label_06_400
import com.lego.design.lego_design_shadow_home_book_onwhite
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_04_500
import com.lego.design.lego_design_title_serif_04_600
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.GuideLongClickComponent
import com.sisyphe.framework.utils.JumpSimilarityUtil
import com.sisyphe.gaea.pojo.response.CategoryEntity
import com.sisyphe.gaea.pojo.response.CategoryModuleEntity
import com.sisyphe.gaea.pojo.response.IndexModulePagerEntityByIdRequest
import com.sisyphe.gaea.pojo.response.LabelType
import com.sisyphe.mobile.R
import com.sisyphe.mobile.viewModel.IndexViewModel
import com.sisyphe.toolkit.slice
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

// 分组商品数
private const val groupItemCount = 6

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun BooksCategoryComponent(
    dataId: String?,
    indexViewModel: IndexViewModel,
    refreshDataBlock: (
        title: String?,
        categoryLabelList: List<CategoryEntity>?,
        categoryFirstPageList: List<CategoryModuleEntity.CategoryPageEntity>?
    ) -> Unit
) {
    // 设置第一次显示分类滚动指定位置时取消动画
    val tabAnimaTime = remember { mutableIntStateOf(0) }

    val categoryComponentBean = indexViewModel.booksCategoryComponentList.find { bean -> bean.id == dataId } ?: BooksCategoryComponentBean()
    val categoryComponentTitle by categoryComponentBean.categoryComponentTitle.observeAsState(initial = "")
    val categoryList by categoryComponentBean.categoryLabelList.observeAsState(initial = arrayListOf())
    val categoryGoodsList by categoryComponentBean.categoryPageList.observeAsState(initial = arrayListOf())
    val categoryCardType by categoryComponentBean.cardType.observeAsState(initial = "")

    var categoryChoiceIndex = categoryComponentBean.categoryChoiceIndex.value ?: 0
    val itemChoiceIndex = categoryComponentBean.itemChoiceIndex.value ?: 0
    val choiceIndex = remember { mutableIntStateOf(categoryChoiceIndex) }

    // 是否开始请求列表(解决多个View同事出现时都被刷新数据)
    var isRequestBookList = false
    indexViewModel.doGetCategoryBookListOfLiveData.observe(LocalLifecycleOwner.current) {
        if (isRequestBookList) {
            isRequestBookList = false
            it.response?.let { response ->
                indexViewModel.booksCategoryComponentList.find { bean ->
                    bean.id == dataId
                }?.apply {
                    appendCategoryPageList(response.data.records)
                    appendHasNextPage(response.data.hasNextPage)
                }
            } ?: it.errorResponse?.let {}
        }
    }

    // 数据变化时回调adapter修改
    if (categoryComponentTitle != null) {
        refreshDataBlock.invoke(categoryComponentTitle, null, null)
    }
    if (categoryList != null) {
        refreshDataBlock.invoke(null, categoryList, null)
    }
    if (categoryGoodsList != null) {
        refreshDataBlock.invoke(null, null, categoryGoodsList)
    }

    // 设置分类展示
    val mTabBarList = mutableListOf<String>()
    categoryList.forEach {
        mTabBarList.add(it.categoryName)
    }

    val categoryType = mTabBarList.getOrNull(categoryChoiceIndex) ?: ""

    // 列表滚动状态
    val scrollLazyStata = rememberLazyListState()

    val statisticsCount by remember { derivedStateOf { mutableIntStateOf(0) } }

    var isChangeCategory = false

    // 设置列表滑动到第一个
    LaunchedEffect(categoryChoiceIndex) {
        scrollLazyStata.scrollToItem(itemChoiceIndex)
        isChangeCategory = true
        statisticsCount.value += 1
    }

    LaunchedEffect(categoryGoodsList) {
        scrollLazyStata.scrollToItem(itemChoiceIndex)
    }

    LaunchedEffect(scrollLazyStata.firstVisibleItemIndex) {
        Handler(Looper.getMainLooper()).postDelayed({
            categoryComponentBean.appendItemChoiceIndex(scrollLazyStata.firstVisibleItemIndex)

            if (!isChangeCategory) {
                statisticsCount.value += 1
            } else if (scrollLazyStata.firstVisibleItemIndex == 0) {
                isChangeCategory = false
            }
        }, 200)
    }

    Column(modifier = Modifier.wrapContentSize()) {

//        guideComposeUtil(categoryCardType).setScrollListening(
//            view = LocalView.current,
//            indexViewModel = indexViewModel,
//            cartType = categoryCardType
//        )

        // 标题
        if (!categoryComponentTitle.isNullOrEmpty() && categoryCardType == "CATEGORY_SELL_WELL") {
            /* 标题不为空&&cardType是分类畅销 */
            Column(modifier = Modifier.padding(start = lego_design_spacing_m)) {
                if (categoryComponentTitle.isNotEmpty()) {
                    LegoText(text = categoryComponentTitle, attribute = lego_design_title_04_500)
                    Spacer(modifier = Modifier.height(lego_design_spacing_s))
                }
            }
        }

        // 分类tab控件
        Column(modifier = Modifier.padding(start = lego_design_spacing_xs)) {
            if (!categoryList.isNullOrEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.weight(1f)) {
                        choiceIndex.value = categoryChoiceIndex
                        LegoTabBar(
                            chooseIndex = choiceIndex,
                            tabBarList = mTabBarList,
                            tabBarType = TabBarType.LEVEL_TAG,
                            durationMillis = tabAnimaTime,
                            itemClick = {
                                // 点击分类回调
                                tabAnimaTime.value = 250
                                categoryChoiceIndex = it
                                categoryComponentBean.appendCategoryChoiceIndex(it)
                                categoryComponentBean.appendItemChoiceIndex(0)
                                categoryComponentBean.appendPageIndex(1)
                                categoryList?.getOrNull(it)?.let { categoryEntity ->
                                    isRequestBookList = true
                                    indexViewModel.doGetCategoryBookListForCompose(
                                        IndexModulePagerEntityByIdRequest(
                                            cardType = categoryCardType,
                                            cardTypeId = categoryEntity.categoryCode,
                                            pageNum = categoryComponentBean.pageIndex.value ?: 1
                                        )
                                    )
                                }
                            }
                        ) {}
                    }
                }
                Spacer(modifier = Modifier.height(lego_design_spacing_m))
            }
        }

        val goodsListGroup = categoryGoodsList.slice(groupItemCount)

        val screenWidthDp = LocalConfiguration.current.screenWidthDp
        val itemWidth by remember { derivedStateOf { (((screenWidthDp * (1f / 3.9f)) + 16f) * 3f).dp } }

        // 图书列表
        LazyRow(
            modifier = Modifier
                .fillMaxWidth(),
            state = scrollLazyStata,
            flingBehavior = PagerLazyRowFlingBehavior(
                state = scrollLazyStata,
                maxWidth = (itemWidth).dpToPx().toInt(),
                childNum = goodsListGroup.size
            )
        ) {
            itemsIndexed(goodsListGroup) { pageIndex, goodsList ->
                Box(modifier = Modifier.zIndex(-(pageIndex + 1).toFloat())) {
                    Row {
                        repeat(((goodsList.size) / 2) + ((goodsList.size) % 2)) {
                            Column {
                                val index = (it * 2)
                                goodsList.getOrNull(index)?.let { it1 ->
                                    BooksCategoryItem(
                                        cardType = categoryCardType,
                                        categoryType = categoryType,
                                        goodsEntity = it1,
                                        index = pageIndex * groupItemCount + index,
                                    ) {
                                    }
                                }
                                Spacer(modifier = Modifier.height(lego_design_spacing_xl))
                                goodsList.getOrNull(index + 1)?.let { it1 ->
                                    BooksCategoryItem(
                                        cardType = categoryCardType,
                                        categoryType = categoryType,
                                        goodsEntity = it1,
                                        index = pageIndex * groupItemCount + index + 1,
                                    ) {
                                    }
                                }
                            }
                        }
                    }

//                    if (pageIndex == 0) {
//                        GuideComposeTwo(
//                            indexViewModel = indexViewModel,
//                            cartType = categoryCardType,
//                            itemIndex = pageIndex,
//                        )
//                    }
                }
            }

            item {
                Spacer(modifier = Modifier.width(lego_design_spacing_m))
            }

        }

    }
}

private fun clickItem(
    cardType: String,
    categoryType: String,
    goodsEntity: CategoryModuleEntity.CategoryPageEntity,
    index: Int,
    clickBlock: (() -> Unit)
) {
    bookClickStatistics(cardType, categoryType, goodsEntity, index)
    jumpGoodsDetails(spuCode = goodsEntity.spuCode)
    clickBlock.invoke()
}

@ExperimentalFoundationApi
@Composable
private fun BooksCategoryItem(
    cardType: String,
    categoryType: String,
    goodsEntity: CategoryModuleEntity.CategoryPageEntity,
    index: Int,
    clickBlock: (() -> Unit)
) {
    bookShowStatistics(cardType, categoryType, goodsEntity, index)
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val labelStyle = if (
        goodsEntity.labelType == LabelType.SELL_WELL_INFO
    ) {
        LabelStyle.ORANGE
    } else {
        LabelStyle.GREEN
    }

    val itemWidth by remember { derivedStateOf { (screenWidthDp * (1f / 3.9f)).dp } }

    Column(
        modifier = Modifier
            .wrapContentSize()
            .padding(start = lego_design_spacing_m)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                clickItem(cardType, categoryType, goodsEntity, index, clickBlock)
            }
    ) {
        Row {
            Box(
                modifier = Modifier
                    .width(itemWidth)
                    .background(Color.White)
                    .height(itemWidth * (1f / 0.67f))
            ) {
                GuideLongClickComponent { view, context ->
                    when (goodsEntity.spuType) {
                        "1" -> {
                            LegoResizeImage(
                                model = goodsEntity.coverUrl,
                                error = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                                placeholder = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                                contentScale = ContentScale.Crop,
                                resize = itemWidth,
                                quality = 70,
                                modifier = Modifier
                                    .shiftShadow(attribute = lego_design_shadow_home_book_onwhite)
                                    .fillMaxWidth()
                                    .background(color = Color.White)
                                    .combinedClickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onLongClick = {
                                        // 处理长按事件
                                        if (goodsEntity.spuType == "1" || goodsEntity.spuType == "4") {
                                            JumpSimilarityUtil.vibratorCompose(
                                                context = context,
                                                animationView = view,
                                                sharedElement = view,
                                                spuCode = goodsEntity.spuCode,
                                                appShowName = goodsEntity.productName,
                                                imageUrl = goodsEntity.coverUrl
                                            )
                                        }
                                    }) {
                                        clickItem(cardType, categoryType, goodsEntity, index, clickBlock)
                                    }
                            )
                        }

                        else -> {
                            LegoResizeAutoFillImage(
                                model = goodsEntity.coverUrl,
                                error = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                                placeholder = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                                resize = itemWidth,
                                quality = 70,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(.67f)
                                    .shiftShadow(attribute = lego_design_shadow_home_book_onwhite)
                                    .background(color = Color.White)
                                    .combinedClickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onLongClick = {
                                        // 处理长按事件
                                        if (goodsEntity.spuType == "1" || goodsEntity.spuType == "4") {
                                            JumpSimilarityUtil.vibratorCompose(
                                                context = context,
                                                animationView = view,
                                                sharedElement = view,
                                                spuCode = goodsEntity.spuCode,
                                                appShowName = goodsEntity.productName,
                                                imageUrl = goodsEntity.coverUrl
                                            )
                                        }
                                    }) {
                                        clickItem(cardType, categoryType, goodsEntity, index, clickBlock)
                                    }
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(lego_design_spacing_xs))
        Column(
            modifier = Modifier.height(38.dp)
        ) {
            LegoText(
                text = goodsEntity.productName,
                attribute = lego_design_title_serif_04_600,
                modifier = Modifier
                    .widthIn(max = itemWidth)
                    .height(lego_design_spacing_l),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (goodsEntity.description.isNotEmpty() && goodsEntity.label.isEmpty()) {
                Spacer(modifier = Modifier.height(lego_design_spacing_xxxs))
                LegoText(
                    text = goodsEntity.description,
                    style = TextStyle(color = lego_design_color_text_icon_black_4),
                    attribute = if (goodsEntity.description.length < 7) lego_design_label_04_400 else lego_design_label_05_400,
                    modifier = Modifier.widthIn(max = (itemWidth + lego_design_spacing_m)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (goodsEntity.label.isNotEmpty()) {
                Spacer(modifier = Modifier.height(lego_design_spacing_xxxs))
                Box(
                    modifier = Modifier
                        .widthIn(max = (itemWidth + lego_design_spacing_m))
                        .height(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LegoText(
                        text = goodsEntity.label,
                        modifier = Modifier.padding(start = 1.dp, end = 1.dp),
                        maxLines = 1,
                        attribute = if (goodsEntity.label.length < 7) lego_design_label_04_400 else lego_design_label_06_400,
                        color = if (labelStyle == LabelStyle.GREEN) {
                            lego_design_color_background_brand_primary_7
                        } else {
                            Color(0xFFB07214)
                        }
                    )
                }
            }
        }
    }
}

/**
 * 标签样式
 */
enum class LabelStyle {
    /**
     * 绿色
     */
    GREEN,

    /**
     * 橙色
     */
    ORANGE
}

data class BooksCategoryComponentBean(
    val id: String = "",
    val categoryModuleEntity: CategoryModuleEntity = CategoryModuleEntity(),
    val categoryComponentTitle: MutableLiveData<String> = MutableLiveData(),
    val categoryChoiceIndex: MutableLiveData<Int> = MutableLiveData(0),
    val itemChoiceIndex: MutableLiveData<Int> = MutableLiveData(0),
    val cardType: MutableLiveData<String> = MutableLiveData(""),
    val categoryLabelList: MutableLiveData<ArrayList<CategoryEntity>> = MutableLiveData(),
    val categoryPageList: MutableLiveData<ArrayList<CategoryModuleEntity.CategoryPageEntity>> = MediatorLiveData(),
    val pageIndex: MutableLiveData<Int> = MediatorLiveData(1),
    val hasNextPage: MutableLiveData<Boolean> = MediatorLiveData(true),
) {
    fun appendCategoryComponentTitle(data: String) {
        categoryComponentTitle.value = data
    }

    fun appendCategoryChoiceIndex(data: Int) {
        categoryChoiceIndex.value = data
    }

    fun appendItemChoiceIndex(data: Int) {
        itemChoiceIndex.value = data
    }

    fun appendCardType(data: String) {
        cardType.value = data
    }

    fun appendCategoryLabelList(dataList: List<CategoryEntity>) {
        val currentList = arrayListOf<CategoryEntity>()
        currentList.clear()
        if (dataList.isNotEmpty()) {
            currentList.addAll(dataList)
        }
        categoryLabelList.value = currentList
    }

    fun appendCategoryPageList(dataList: List<CategoryModuleEntity.CategoryPageEntity>) {
        val currentList = arrayListOf<CategoryModuleEntity.CategoryPageEntity>()
        currentList.clear()
        if ((pageIndex.value ?: 1) > 1) {
            categoryPageList.value?.let { currentList.addAll(it) }
        }
        if (dataList.isNotEmpty()) {
            currentList.addAll(dataList)
        }
        categoryPageList.value = currentList
    }

    fun appendPageIndex(dataList: Int) {
        pageIndex.value = dataList
    }

    fun appendHasNextPage(dataList: Boolean) {
        hasNextPage.value = dataList
    }
}

/**
 * 小卡片曝光埋点
 */
private fun bookShowStatistics(cardType: String, categoryType: String, goodsEntity: CategoryModuleEntity.CategoryPageEntity, index: Int) {
    val eventName = when (cardType) {
        // 新书
        "EXQUISITE_SMALL_CARD" -> "MainPageSelectAreaSmallerGoodsCardView"
        // 畅销推荐
        "CATEGORY_SELL_WELL" -> "MainPageRecommendAreaCategoryFloorGoodsCardView"
        // 即将上架
        "SOON_UP_SMALL_CARD" -> "MainPageComingSoonAreaSmallerGoodsCardView"
        else -> ""
    }
    trackLambda(eventName) {
        buildJsonObject {
            // 当前tab 当前选中tab的名称 示例：全部、文学、少儿…
            put("CurrentTab", categoryType)
            put("GoodsSpuCode", goodsEntity.spuCode)
            put("GoodsSpuName", goodsEntity.productName)
            // 展示序号 从1开始，从上向下逐列计数该卡片的位置
            put("DisplaySortNo", "${index + 1}")
        }
    }
}

/**
 * 小卡片点击埋点
 */
private fun bookClickStatistics(cardType: String, categoryType: String, goodsEntity: CategoryModuleEntity.CategoryPageEntity, index: Int) {
    val eventName = when (cardType) {
        // 新书
        "EXQUISITE_SMALL_CARD" -> "MainPageSelectAreaSmallerGoodsCardClick"
        // 畅销推荐
        "CATEGORY_SELL_WELL" -> "MainPageRecommendAreaCategoryFloorGoodsCardClick"
        // 即将上架
        "SOON_UP_SMALL_CARD" -> "MainPageComingSoonAreaSmallerGoodsCardClick"
        else -> ""
    }
    trackLambda(eventName) {
        buildJsonObject {
            // 当前tab 当前选中tab的名称 示例：全部、文学、少儿…
            put("CurrentTab", categoryType)
            put("GoodsSpuCode", goodsEntity.spuCode)
            put("GoodsSpuName", goodsEntity.productName)
            // 展示序号 从1开始，从上向下逐列计数该卡片的位置
            put("DisplaySortNo", "${index + 1}")
        }
    }
}