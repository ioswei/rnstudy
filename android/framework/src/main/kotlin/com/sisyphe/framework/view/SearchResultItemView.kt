package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.widget.ConstraintLayout
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.basic.dpToPx
import com.lego.design.lego_design_color_background_brand_secondary_1
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_price_04_600
import com.lego.design.lego_design_price_05_400
import com.lego.design.lego_design_price_05_600
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_serif_04_600
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibSearchResultViewGoodsItemBinding
import com.sisyphe.framework.utils.GuideLongClickComponent
import com.sisyphe.framework.utils.JumpSimilarityUtil
import com.sisyphe.gaea.pojo.response.NewSearchResultResponse.DataBean.DataBeanResult
import com.sisyphe.search.view.MarqueeText
import dagger.hilt.android.AndroidEntryPoint
import kotlin.math.roundToInt

/**
 * 搜索view
 */
@AndroidEntryPoint
class SearchResultItemView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibSearchResultViewGoodsItemBinding.inflate(LayoutInflater.from(context), this, true)

    fun setData(
        goodsEntity: DataBeanResult, clickShoppingCardBlock: ((view: View, url: String) -> Unit)?,
        clickArrivalReminder: (() -> Unit)? = null,
        clickParentContainer: (() -> Unit)? = null

    ) {
        binding.libSearchAdapterBestAuthorCoverCompose.setContent {
            //是否显示购物车动画
            var isShowAddShoppingCardAnim by remember { mutableStateOf(false) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .clickable {
                        clickParentContainer?.invoke()
                    }
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
            ) {

                //左边图标
                SearchResultImageView(
                    goodsEntity, isShowAddShoppingCardAnim,
                    { view ->
                        isShowAddShoppingCardAnim = false
                        clickShoppingCardBlock?.invoke(view, goodsEntity.imgUrl)

                    }, clickParentContainer = clickParentContainer
                )

                //右边内容展示区域
                SearchResultRightContent(goodsEntity, {
                    isShowAddShoppingCardAnim = true
                }, clickArrivalReminder)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SearchResultImageView(data: DataBeanResult, isShowAnim: Boolean, onToggle: (view: View) -> Unit, clickParentContainer: (() -> Unit)? = null) {
    Box(modifier = Modifier) {
        //图书
        GuideLongClickComponent { view, context ->

            //点击动画后把view信息返回上去
            if (isShowAnim) {
                onToggle.invoke(view)
            }

            LegoImage(
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(80.dp)
                    .wrapContentHeight()
                    .aspectRatio(
                        if (data.spuType == 1 || data.spuType == 4) {
                            0.6611f
                        } else {
                            1f
                        }
                    )
                    .combinedClickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onLongClick = {
                        // 处理长按事件
                        if (data.spuType == 1 || data.spuType == 4) {
                            //跳转找相似
                            JumpSimilarityUtil.jumpPage2Animation(
                                context = context,
                                animationView = view,
                                sharedElement = view,
                                spuCode = data.spuCode,
                                appShowName = data.title,
                                imageUrl = data.imgUrl
                            )
                        }
                    }) {
                        clickParentContainer?.invoke()
                    }
                    .border(1.dp, color = lego_design_color_line_gray_2),

                model = data.imgUrl,

                placeholder = painterResource(
                    id =
                    if (data.spuType == 1 || data.spuType == 4) {
                        R.mipmap.lib_framework_pld_product_article_corner
                    } else {
                        R.mipmap.lib_framework_pld_banner_square
                    }
                ),

                error = painterResource(
                    id = if (data.spuType == 1 || data.spuType == 4) {
                        R.mipmap.lib_framework_pld_product_article_corner
                    } else {
                        R.mipmap.lib_framework_pld_banner_square
                    }
                ),
            )
        }

        if (data.guideTag.isNotEmpty()) {
            Box(modifier = Modifier.padding(start = 4.dp, top = lego_design_spacing_xs)) {
                //标签
                LegoText(
                    data.guideTag,
                    modifier = Modifier
                        .background(
                            shape = RoundedCornerShape(2.dp),
                            color = Color(0xffd90000)
                        )
                        .padding(start = 2.dp, end = 2.dp, top = 1.dp, bottom = 1.dp),
                    color = Color.White,
                    attribute = lego_design_label_05_400
                )
            }
        }
    }
}

@Composable
fun SearchResultRightContent(data: DataBeanResult, clickShoppingCardBlock: (() -> Unit)?, clickArrivalReminder: (() -> Unit)?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .let {
                val hasBottomTag = data.marketingTagList.isNotEmpty() || data.presale
                // 判断条件，决定高度
                if (data.spuType != 1 && data.spuType != 4) {
                    if (!hasBottomTag && data.recommendInfo.isBlank()) {
                        it.height(80.dp)
                    } else {
                        if (data.rankInfo.isNotEmpty() || hasBottomTag) {
                            it.wrapContentHeight()
                            it.heightIn(min = 80.dp)
                        } else {
                            it.height(80.dp)
                        }
                    }
                } else {
                    val hasBottomTag = data.marketingTagList.isNotEmpty() || data.presale
                    if (data.goodsInfo.isNotEmpty() && data.rankInfo.isNotEmpty() && data.recommendInfo.isNotEmpty() && hasBottomTag) {
                        it.wrapContentHeight()
                    } else {
                        it.height(121.dp)
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp)
        ) {
            //标题
            LegoText(
                data.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                attribute = lego_design_title_serif_04_600,
                color = Color.Black,
            )

            if (data.recommendInfo.isNotEmpty()) {
                //描述
                LegoText(
                    data.recommendInfo, attribute = lego_design_label_03_400,
                    color = Color(0xE5000000),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp)
                )
            }

            if (data.goodsInfo.isNotEmpty()) {
                //作者名称
                LegoText(
                    data.goodsInfo,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    attribute = lego_design_label_05_400,
                    color = Color(0x66000000),
                    modifier = Modifier.padding(top = 5.dp)
                )
            }

            if (data.rankInfo.isNotEmpty()) {
                Spacer(modifier = Modifier.height(5.dp))

                //排行榜
                Row(
                    modifier = Modifier
                        .background(
                            shape = RoundedCornerShape(4.dp),
                            color = lego_design_color_background_brand_secondary_1
                        )
                        .padding(top = 2.dp, bottom = 2.dp, start = lego_design_spacing_xs, end = lego_design_spacing_xxs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(painter = painterResource(R.drawable.lib_framework_search_result_rank), "")
                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                    LegoText(
                        data.rankInfo,
                        attribute = lego_design_label_03_400,
                        color = Color(0xFFD7A462)
                    )
                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                }
            }
            SearchResultRightBottom(data, clickShoppingCardBlock, clickArrivalReminder)
        }
    }
}


/**
 * 右边底部数据
 * 价格和标签以及购物车和到货提醒
 */
@Composable
fun SearchResultRightBottom(data: DataBeanResult, clickShoppingCardBlock: (() -> Unit)?, clickArrivalReminder: (() -> Unit)?) {

    Row(
        modifier = Modifier.fillMaxHeight(),
        verticalAlignment = Alignment.Bottom
    ) {
        Row(
            modifier = Modifier.wrapContentHeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .wrapContentHeight()
                    .weight(1f),
                verticalArrangement = Arrangement.Bottom
            ) {

                Row(verticalAlignment = Alignment.Bottom) {

                    val amount = data.price.toDoubleOrNull() ?: 0.0
                    val formattedAmount = String.format("%.2f", amount)
                    val parts = formattedAmount.split(".")
                    val wholePart = parts[0]
                    val decimalPart = if (parts.size > 1) parts[1] else "00"

                    LegoText(
                        "￥", attribute = lego_design_price_05_400, color = Color(0XFFC50000)
                    )

                    LegoText(
                        wholePart, attribute = lego_design_price_04_600, color = Color(0XFFC50000)
                    )

                    LegoText(
                        ".", attribute = lego_design_price_04_600, color = Color(0XFFC50000)
                    )

                    LegoText(
                        decimalPart, attribute = lego_design_price_05_600, color = Color(0XFFC50000)
                    )

                    Spacer(modifier = Modifier.width(lego_design_spacing_xs))

                    MarqueeText(data.rollingCopyList)
                }

                val marketingTags = data.marketingTagList

                if (marketingTags.isNotEmpty() || data.presale) {

                    Spacer(modifier = Modifier.height(5.dp))

                    //row 标签
                    SearchResultItemViewSingleRow {
                        if (data.presale) {
                            Box(
                                modifier = Modifier
                                    .background(color = Color(0xffD90000), shape = RoundedCornerShape(2.dp))
                                    .padding(start = 4.dp, end = 4.dp)
                            ) {
                                LegoText(
                                    text = "预售",
                                    attribute = lego_design_label_05_400,
                                    color = Color(0xffffffff),
                                    modifier = Modifier
                                        .padding(
                                            horizontal = lego_design_spacing_xxxs,
                                            vertical = lego_design_spacing_xxxs
                                        )
                                        .align(Alignment.CenterStart)
                                )
                            }
                        }

                        marketingTags.forEach {
                            Box(
                                modifier = Modifier
                                    .border(width = 0.5.dp, color = Color(0xffD90000), shape = RoundedCornerShape(2.dp))
                                    .padding(start = 4.dp, end = 4.dp)
                            ) {
                                LegoText(
                                    text = it,
                                    attribute = lego_design_label_05_400,
                                    color = Color(0xffD90000),
                                    modifier = Modifier
                                        .padding(
                                            horizontal = lego_design_spacing_xxxs,
                                            vertical = lego_design_spacing_xxxs
                                        )
                                        .align(Alignment.CenterStart)
                                )
                            }
                        }
                    }
                }
            }

            Box {
                //购物袋或者到货提醒
                if (data.soldOut) {
                    Box(
                        modifier = Modifier
                            .clickable {
                                clickArrivalReminder?.invoke()
                            }
                            .border(1.dp, color = Color(0xffF0F0F0), shape = RoundedCornerShape(2.dp))
                            .padding(
                                start = lego_design_spacing_xs,
                                end = lego_design_spacing_xs,
                                top = lego_design_spacing_xxs,
                                bottom = lego_design_spacing_xxs
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        LegoText(
                            "到货提醒",
                            attribute = lego_design_label_03_400
                        )
                    }
                } else {
                    Image(
                        painter = painterResource(R.drawable.lib_framework_ic_shopping_cart_new), "",
                        colorFilter = ColorFilter.tint(Color(0xff046626)),
                        modifier = Modifier.clickable {
                            clickShoppingCardBlock?.invoke()
                        }
                    )
                }
            }
        }
    }


}


/**
 * 单行 Row 超出部分不展示
 */
@Composable
private fun SearchResultItemViewSingleRow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val space = lego_design_spacing_xxs.dpToPx().roundToInt()
    val spaceDivider = lego_design_spacing_s.dpToPx().roundToInt()

    Layout(
        modifier = modifier,
        content = content
    ) { measurableList, constraints ->
        val placeableList = measurableList.map { measurable ->
            measurable.measure(constraints)
        }

        layout(constraints.maxWidth, placeableList[0].height) {
            var xPosition = 0

            placeableList.forEach { placeable ->
                val maxWidth = constraints.maxWidth - spaceDivider - spaceDivider
                if (xPosition < maxWidth && (xPosition + placeable.width + space) < maxWidth) {
                    placeable.placeRelative(x = xPosition, y = 0)

                    xPosition += (placeable.width + space)
                } else {
                    return@layout
                }
            }
        }
    }
}







