package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_brand_primary_6
import com.lego.design.lego_design_color_line_brand_secondary
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_title_03_500
import com.lego.design.lego_design_title_04_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.utils.debouncedClickable
import com.sisyphe.gaea.pojo.request.ShopAroundDetailAiRecommendReviewRequest
import com.sisyphe.gaea.pojo.response.ShopAroundBookTagResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundAiRecommendationViewModel

@Composable
fun AiRecommendationSetting(
    shopAroundAiRecommendationViewModel: ShopAroundAiRecommendationViewModel = viewModel(),
    isClickClose: (() -> Unit)? = null
) {

    shopAroundAiRecommendationViewModel.getBookTagQueryTag.observeAsState()
    shopAroundAiRecommendationViewModel.saveBookTagQueryTag.observeAsState()

    val messageDataList = remember {
        shopAroundAiRecommendationViewModel.messageDataList
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(390 / 720f)
            .background(color = Color.White, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
        contentAlignment = Alignment.BottomCenter
    ) {

        Column(
            modifier = Modifier
                .padding(
                    start = lego_design_spacing_m, end = lego_design_spacing_m,
                    bottom = 68.dp
                )
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 10.dp)
            ) {
                LegoText(
                    "偏好设置", attribute = lego_design_title_03_500,
                    modifier = Modifier
                        .align(Alignment.TopCenter),
                    color = lego_design_color_text_icon_black_1
                )

                Icon(
                    imageVector = Lego.Default.CloseRegular(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.TopEnd)
                        .clickableNoInteraction {
                            isClickClose?.invoke()
                            shopAroundAiRecommendationViewModel.isShowSetting.value = false
                        }
                )
            }


            LegoText(
                "添加你的阅读喜好，AI推荐更准确哦", attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_3
            )

            LazyColumn {
                messageDataList.forEach {
                    item {
                        AiRecommendationSettingItem(it)
                    }
                }
            }
        }

        val context = LocalContext.current

        //底部按钮
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .background(Color.White)
        ) {

            Spacer(
                modifier = Modifier
                    .padding(top = lego_design_spacing_xs, bottom = lego_design_spacing_xs)
                    .height(1.dp)
                    .background(color = lego_design_color_line_gray_2)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .padding(start = lego_design_spacing_m, end = lego_design_spacing_m)
                    .background(
                        color = lego_design_color_background_brand_primary_6,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .debouncedClickable {
                        if (LoginJumpUtils.isLoginJump(context, true)) {
                            shopAroundAiRecommendationViewModel.saveTagData(context = context)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                LegoText("保存", attribute = lego_design_label_01_500, color = Color.White)
            }
        }
    }

    LaunchedEffect(Unit) {
        shopAroundAiRecommendationViewModel.getBookTagQueryForCompose(ShopAroundDetailAiRecommendReviewRequest())
    }

}


//第一层数据
@Composable
fun AiRecommendationSettingItem(
    localShopAroundBookTagItem: ShopAroundBookTagResponse.LocalShopAroundBookTagItem
) {
    Column(modifier = Modifier.padding(top = lego_design_spacing_xl)) {
        LegoText(localShopAroundBookTagItem.title.value, attribute = lego_design_title_04_500)
        Spacer(modifier = Modifier.height(lego_design_spacing_xs))
        val rows = kotlin.math.ceil(localShopAroundBookTagItem.children.size.toDouble() / 3).toInt()
        val rowHeight = (36.dp + 12.dp) * rows// 每行高度
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .height(rowHeight),
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_s)
        ) {
            items(localShopAroundBookTagItem.children.size) { index ->
                LazyVerticalGridItem(localShopAroundBookTagItem.children[index], index) { count ->
                    //如果不能多选，则其他已选中状态设置为取消选中
                    val maxSelectionCount = localShopAroundBookTagItem.maxSelectionCount
                    if (maxSelectionCount == 1) {
                        localShopAroundBookTagItem.children.forEach {
                            if (it.checked.value) {
                                it.checked.value = false
                            }
                        }
                        localShopAroundBookTagItem.children[count].checked.value = true
                    } else if (maxSelectionCount == 0) {
                        //可多选
                        localShopAroundBookTagItem.children[count].checked.value = true
                    } else {
                        //最大选择数量

                        val hasSelectCount = localShopAroundBookTagItem.children.count {
                            it.checked.value
                        }

                        if (hasSelectCount < maxSelectionCount) {
                            localShopAroundBookTagItem.children[count].checked.value = true
                        }

                    }
                }
            }
        }

        val isCheckedItem = localShopAroundBookTagItem.children.findLast {
            it.checked.value
        }

        //如果有嵌套数据，则显示嵌套数据
        if (isCheckedItem?.children != null && isCheckedItem.children.size > 0) {
            Column(
                modifier = Modifier
                    .background(color = Color(0xfff7f7f7), shape = RoundedCornerShape(8.dp))
                    .padding(lego_design_spacing_s)
            ) {
                isCheckedItem.children.forEach {
                    AiRecommendationSettingItem2(it)
                }
            }
        }
    }
}

/**
 * 嵌套数据(是否是家长)
 */
@Composable
fun AiRecommendationSettingItem2(
    localShopAroundBookChildrenItem: ShopAroundBookTagResponse.LocalShopAroundBookTagItem.LocalShopAroundBookChildrenItem
) {
    Column(modifier = Modifier.padding(top = lego_design_spacing_xl)) {
        LegoText(localShopAroundBookChildrenItem.title.value, attribute = lego_design_title_04_500)
        Spacer(modifier = Modifier.height(lego_design_spacing_xs))
        val rows = kotlin.math.ceil(localShopAroundBookChildrenItem.children.size.toDouble() / 3).toInt()
        val rowHeight = (36.dp + 12.dp) * rows// 每行高度
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .height(rowHeight),
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_s)
        ) {
            items(localShopAroundBookChildrenItem.children.size) { index ->
                LazyVerticalGridItem(localShopAroundBookChildrenItem.children[index], index) { count ->
                    //如果不能多选，则其他已选中状态设置为取消选中
                    val maxSelectionCount = localShopAroundBookChildrenItem.maxSelectionCount
                    if (maxSelectionCount == 1) {
                        localShopAroundBookChildrenItem.children.forEach {
                            if (it.checked.value) {
                                it.checked.value = false
                            }
                        }
                        localShopAroundBookChildrenItem.children[count].checked.value = true
                    } else if (maxSelectionCount == 0) {
                        //可多选
                        localShopAroundBookChildrenItem.children[count].checked.value = true
                    } else {
                        //最大选择数量

                        val hasSelectCount = localShopAroundBookChildrenItem.children.count {
                            it.checked.value
                        }

                        if (hasSelectCount < maxSelectionCount) {
                            localShopAroundBookChildrenItem.children[count].checked.value = true
                        }

                    }
                }
            }
        }
    }
}


@Composable
fun LazyVerticalGridItem(
    localShopAroundBookChildrenItem: ShopAroundBookTagResponse.LocalShopAroundBookTagItem.LocalShopAroundBookChildrenItem,
    index: Int,
    callback: (index: Int) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .border(
                width = 1.dp, shape = RoundedCornerShape(4.dp), color =
                if (localShopAroundBookChildrenItem.checked.value) {
                    lego_design_color_line_brand_secondary
                } else {
                    lego_design_color_line_gray_2
                }
            )
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
            .clickableNoInteraction {
                if (localShopAroundBookChildrenItem.checked.value) {
                    localShopAroundBookChildrenItem.checked.value = false
                } else {
                    callback.invoke(index)
                }
            },
        contentAlignment = Alignment.Center
    ) {

        if (localShopAroundBookChildrenItem.checked.value) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = Color.White, shape = RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.TopEnd
            ) {
                Image(painter = painterResource(R.drawable.ai_recommendation_selected_bg), "", modifier = Modifier.size(20.dp))
            }
        }

        LegoText(
            localShopAroundBookChildrenItem.title.value,
            attribute = lego_design_label_02_400,
            color = lego_design_color_text_icon_black_2
        )
    }

}

