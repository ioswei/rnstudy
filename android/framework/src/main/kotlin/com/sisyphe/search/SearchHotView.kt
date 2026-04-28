package com.sisyphe.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_5
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_serif_02_600
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.gaea.pojo.response.SearchBaseInfoResponse.DiscoveryEntity
import com.sisyphe.gaea.pojo.response.SearchBaseInfoResponse.SearchDiscoveryEntity

/**
 * 搜索模块热门数据
 * 数据直接传递进来
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SearchHotNormView(
    discovery: MutableList<DiscoveryEntity>, block: (searchData: String) -> Unit = {}
) {

    //tabBar标题栏数据
    val pagerState = rememberPagerState(initialPage = 0) {
        discovery.size
    }

    //左右架构
    HorizontalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxWidth(),
        contentPadding = PaddingValues(
            start = lego_design_spacing_m,
            end = lego_design_spacing_m
        ),
        verticalAlignment = Alignment.Top,
        userScrollEnabled = true,
        pageSpacing = 12.dp,
        pageSize = if (discovery.size > 1) {
            PageSize.Fixed(280.dp)
        } else {
            PageSize.Fill
        }
    ) {
        SearchHotViewItem(discovery[it], block = block)
    }
}


/**
 * 热门活动
 */
@Composable
fun SearchHotViewItem(
    discoveryEntity: DiscoveryEntity, block: (searchData: String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                shape = RoundedCornerShape(8.dp),
                color = Color.White
            )
            .padding(
                top = lego_design_spacing_s,
                start = lego_design_spacing_m,
                end = lego_design_spacing_m
            )
    ) {

        LegoText(
            text = discoveryEntity.discoveryGroupTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            attribute = lego_design_title_serif_02_600
        )

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 15.dp, bottom = 15.dp)
                .height(0.5.dp)
                .background(color = Color(0xFFF0F0F0))
        )



        discoveryEntity.detailList?.let {

            // 确保列表至少有 8 条数据
            while (it.size < 8) {
                it.add(SearchDiscoveryEntity()) // 添加空数据（null），你也可以添加空字符串或其他默认值
            }

            Column {
                it.forEachIndexed { index, data ->
                    Row(
                        modifier = Modifier
                            .padding(bottom = lego_design_spacing_m)
                            .clickable {
                                jumpAction(
                                    linkType = data.linkType,
                                    skipName = data.skipName,
                                    skipValue = data.skipValue,
                                    goodType = data.goodType,
                                    block = block,
                                    title = data.discoveryKey
                                )
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        //排名
                        LegoText(
                            modifier = Modifier
                                .width(20.dp)
                                .height(20.dp),
                            text = if (data.discoveryKey.isEmpty()) {
                                ""
                            } else {
                                (index + 1).toString()
                            },
                            attribute = lego_design_label_02_500,
                            color = if (index <= 2) {
                                Color(0xffD90000)
                            } else {
                                lego_design_color_text_icon_black_5
                            }
                        )

                        //文案
                        LegoText(
                            modifier = Modifier
                                .padding(end = 2.dp)
                                .weight(0.1f, fill = false),
                            maxLines = 1,
                            text = data.discoveryKey,
                            attribute = if (index <= 2) {
                                lego_design_label_02_500
                            } else {
                                lego_design_label_02_400
                            },
                            color = if (index <= 2) {
                                lego_design_color_text_icon_black_1
                            } else {
                                lego_design_color_text_icon_black_2
                            },
                            overflow = TextOverflow.Ellipsis,
                        )

                        Spacer(modifier = Modifier.width(lego_design_spacing_xxxs))

                        //当前有标签
                        if (data.tagName.isNotEmpty()) {
                            // 词条颜色浅色：lightColor、深色：darkColor
                            Box(
                                modifier = Modifier
                                    .background(
                                        color =
                                        if (data.tagColor == "lightColor") {
                                            Color(0xffffffff)
                                        } else {
                                            Color(0xff008A07)
                                        },

                                        shape = RoundedCornerShape(3.dp),
                                    )
                                    .border(
                                        0.5.dp, Color(0xff008A07), shape = RoundedCornerShape(3.dp),
                                    )

                            ) {
                                LegoText(
                                    modifier = Modifier.padding(start = 2.dp, end = 2.dp),
                                    text = data.tagName,
                                    color = if (data.tagColor == "lightColor") {
                                        Color(0xff008A07)
                                    } else {
                                        Color.White
                                    },
                                    attribute = lego_design_label_05_400,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


private fun jumpAction(
    linkType: String,
    skipName: String,
    skipValue: String,
    title: String = "",
    goodType: Int, block: (searchData: String) -> Unit = {

    }
) {
    jumpNewAction(
        linkType = linkType, skipValue = skipValue,
        subSkipType = goodType.toString(), skipName = skipName, sourceName = "搜索页"
    ) {
        block.invoke(title)
    }
}





