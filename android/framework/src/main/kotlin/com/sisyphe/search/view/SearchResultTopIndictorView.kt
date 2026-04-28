package com.sisyphe.search.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.widget.ConstraintLayout
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_background_brand_primary_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_radius_l
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibSearchResultIndictorItemBinding
import com.sisyphe.search.viewModel.SearchResultViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 搜索结果页置顶内容
 */
@AndroidEntryPoint
class SearchResultTopIndicatorView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    @Inject
    lateinit var mSearchResultViewModel: SearchResultViewModel
    private var indicatorViewClickListener: IndicatorViewClickListener? = null

    init {
        val binding =
            LibSearchResultIndictorItemBinding.inflate(LayoutInflater.from(context), this, true)

        binding.libSearchResultIndictorItemFilter.setContent {
            IndicatorViewContent()
        }
    }


    @Composable
    fun IndicatorViewContent() {

        //排序类型 0默认 1价格正序 2价格倒序 3销量
        var selectType by remember {
            mSearchResultViewModel.mSearchChooseFilterType
        }

        var isChooseAvailable by remember {
            mSearchResultViewModel.mIsChooseAvailable
        }

        val isChooseFilterType by remember {
            mSearchResultViewModel.isChooseType
        }

        Column(
            modifier = Modifier
                .height(46.dp)
                .fillMaxWidth()
                .background(color = Color(0xffF7F7F7))
        ) {

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .height(40.dp)
                    .fillMaxWidth()
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(
                            topStart = lego_design_radius_l,
                            topEnd = lego_design_radius_l
                        )
                    )
                    .padding(start = lego_design_spacing_m),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegoText(
                    "默认",
                    attribute = lego_design_label_02_400,
                    modifier = Modifier
                        .clickable {
                            selectType = 0
                            indicatorViewClickListener?.onClickChooseType(selectType)
                        }
                        .height(lego_design_spacing_l)
                        .wrapContentSize(Alignment.Center),
                    color = if (selectType == 0) {
                        lego_design_color_text_icon_brand_primary
                    } else {
                        lego_design_color_text_icon_black_3
                    }
                )
                Spacer(modifier = Modifier.width(24.dp))
                LegoText(
                    "销量",
                    attribute = lego_design_label_02_400,
                    modifier = Modifier
                        .clickable {
                            selectType = 3
                            indicatorViewClickListener?.onClickChooseType(selectType)
                        }
                        .height(lego_design_spacing_l)
                        .wrapContentSize(Alignment.Center),

                    color = if (selectType == 3) {
                        lego_design_color_text_icon_brand_primary
                    } else {
                        lego_design_color_text_icon_black_3
                    }

                )
                Spacer(modifier = Modifier.width(24.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(lego_design_spacing_l)
                ) {
                    LegoText(
                        "价格",
                        attribute = lego_design_label_02_400,
                        modifier = Modifier.clickable {
                            selectType = if (selectType != 2 && selectType != 1) {
                                1
                            } else if (selectType == 1) {
                                2
                            } else {
                                1
                            }
                            indicatorViewClickListener?.onClickChooseType(selectType)
                        },
                        color = if (selectType == 1 || selectType == 2) {
                            lego_design_color_text_icon_brand_primary
                        } else {
                            lego_design_color_text_icon_black_3
                        }
                    )

                    Spacer(modifier = Modifier.width(5.dp))

                    Image(
                        painter = painterResource(
                            when (selectType) {
                                1 -> {
                                    R.drawable.lib_search_ic_order_indicator_asc_green
                                }

                                2 -> {
                                    R.drawable.lib_search_ic_order_indicator_desc_green
                                }

                                else -> {
                                    R.drawable.lib_search_ic_order_indicator_green_normal
                                }
                            },
                        ), "", modifier = Modifier.padding(bottom = 1.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegoText(
                        "仅看有货",
                        attribute = lego_design_label_02_400,
                        color = if (isChooseAvailable) {
                            lego_design_color_text_icon_brand_primary
                        } else {
                            Color(0x99000000)
                        },
                        modifier = Modifier
                            .background(
                                color = if (isChooseAvailable) {
                                    lego_design_color_background_brand_primary_1
                                } else {
                                    Color(0xFFF5F5F5)
                                },
                                shape = RoundedCornerShape(5.dp)
                            )
                            .clickable {
                                isChooseAvailable = !isChooseAvailable
                                indicatorViewClickListener?.onClickOnlyLookHasStock(
                                    isChooseAvailable
                                )
                            }
                            .fillMaxHeight()
                            .padding(start = lego_design_spacing_xs, end = lego_design_spacing_xs)
                            .wrapContentSize(Alignment.Center)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Row(
                        modifier = Modifier
                            .padding(end = lego_design_spacing_m)
                            .clickable {
                                indicatorViewClickListener?.onClickFilter()
                            }
                            .height(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {


                        Image(
                            painter = painterResource(
                                if (isChooseFilterType == 0 && !isChooseAvailable) {
                                    R.drawable.lib_search_ic_arrow_left_more_gray
                                } else {
                                    R.drawable.lib_search_ic_arrow_left_more
                                }
                            ), ""
                        )

                        LegoText(
                            "筛选",
                            attribute = lego_design_label_02_400,
                            color =
                            if (isChooseFilterType == 0 && !isChooseAvailable) {
                                lego_design_color_text_icon_black_3
                            } else {
                                lego_design_color_text_icon_brand_primary
                            }
                        )

                    }
                }
            }
        }

    }

    fun setIndicatorClickListener(indicatorViewClickListener: IndicatorViewClickListener) {
        this.indicatorViewClickListener = indicatorViewClickListener
    }

    /**
     * 点击事件
     */
    interface IndicatorViewClickListener {

        fun onClickChooseType(type: Int)

        fun onClickFilter()

        fun onClickOnlyLookHasStock(isChooseAvailable: Boolean)
    }


}