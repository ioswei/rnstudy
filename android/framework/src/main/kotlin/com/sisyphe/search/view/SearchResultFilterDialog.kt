package com.sisyphe.search.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_background_brand_primary_1
import com.lego.design.lego_design_color_background_brand_primary_6
import com.lego.design.lego_design_color_background_gray_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxl
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_03_500
import com.sisyphe.framework.R
import kotlinx.coroutines.flow.collectLatest

class SearchResultFilterDialog(
    var block: (Int, Boolean) -> Unit,
    var isChooseType: Int,
    var isChooseAvailable: Boolean
) : BottomSheetDialogFragment() {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val parent = view.parent as View
        parent.setBackgroundColor(android.graphics.Color.TRANSPARENT)
    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val composeView = ComposeView(requireContext()).apply {
            setContent {
                FilterDialogContent()
            }
        }
        return composeView
    }


    @Composable
    fun FilterDialogContent() {

        // 图书
        var isChooseType by remember {
            mutableIntStateOf(isChooseType)
        }

        var chooseBook = if (isChooseType == 1 || isChooseType == 3) {
            true
        } else {
            false
        }

        var chooseCulture = if (isChooseType == 2 || isChooseType == 3) {
            true
        } else {
            false
        }

        var isChooseBook by remember {
            mutableStateOf(chooseBook)
        }

        var isChooseCulture by remember {
            mutableStateOf(chooseCulture)
        }

        var isChooseAvailable by remember {
            mutableStateOf(isChooseAvailable)
        }


        LaunchedEffect(key1 = isChooseBook, key2 = isChooseCulture) {
            when {
                isChooseBook && isChooseCulture -> {
                    isChooseType = 3
                }

                isChooseBook && !isChooseCulture -> {
                    isChooseType = 1
                }

                !isChooseBook && isChooseCulture -> {
                    isChooseType = 2
                }

                else -> {
                    isChooseType = 0
                }
            }
        }


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
                )
                .padding(
                    start = lego_design_spacing_m,
                    end = lego_design_spacing_m
                )
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(contentAlignment = Alignment.CenterEnd, modifier = Modifier.fillMaxWidth()) {
                LegoText(
                    "筛选",
                    attribute = lego_design_title_03_500,
                    color = Color.Black,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Image(
                    painter = painterResource(id = R.drawable.lib_framework_search_result_alert_close),
                    contentDescription = null,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable {
                            dismiss()
                        }
                )
            }
            Text("类型")
            Spacer(modifier = Modifier.height(lego_design_spacing_xs))
            Row() {
                LegoText(
                    "图书", modifier = Modifier
                        .background(
                            color =
                            if (isChooseCulture) {
                                lego_design_color_background_brand_primary_1
                            } else {
                                lego_design_color_background_gray_2
                            },
                            shape = RoundedCornerShape(5.dp)
                        )
                        .padding(
                            start = lego_design_spacing_s,
                            end = lego_design_spacing_s,
                            top = lego_design_spacing_xxs,
                            bottom = lego_design_spacing_xxs

                        )
                        .clickable {
                            isChooseBook = !isChooseBook
                        },
                    attribute = lego_design_label_02_500,
                    color = if (isChooseBook) {
                        lego_design_color_text_icon_brand_primary
                    } else {
                        lego_design_color_text_icon_black_3
                    }
                )
                Spacer(modifier = Modifier.width(lego_design_spacing_s))
                LegoText(
                    "文创", modifier = Modifier
                        .background(
                            color =
                            if (isChooseCulture) {
                                lego_design_color_background_brand_primary_1
                            } else {
                                lego_design_color_background_gray_2
                            },
                            shape = RoundedCornerShape(5.dp)
                        )
                        .padding(
                            start = lego_design_spacing_s,
                            end = lego_design_spacing_s,
                            top = lego_design_spacing_xxs,
                            bottom = lego_design_spacing_xxs
                        )
                        .clickable {
                            isChooseCulture = !isChooseCulture
                        },
                    attribute = lego_design_label_02_500,
                    color = if (isChooseCulture) {
                        lego_design_color_text_icon_brand_primary
                    } else {
                        lego_design_color_text_icon_black_3
                    }
                )
            }
            Spacer(modifier = Modifier.height(lego_design_spacing_xl))
            Text("其他")
            Spacer(modifier = Modifier.height(lego_design_spacing_xl))
            LegoText(
                "仅看有货", modifier = Modifier
                    .background(
                        color =
                        if (isChooseAvailable) {
                            lego_design_color_background_brand_primary_1
                        } else {
                            lego_design_color_background_gray_2
                        },
                        shape = RoundedCornerShape(5.dp)
                    )
                    .padding(
                        start = lego_design_spacing_s,
                        end = lego_design_spacing_s,
                        top = lego_design_spacing_xxs,
                        bottom = lego_design_spacing_xxs
                    )
                    .clickable {
                        isChooseAvailable = !isChooseAvailable
                    }, attribute = lego_design_label_02_500,
                color = if (isChooseAvailable) {
                    lego_design_color_text_icon_brand_primary
                } else {
                    lego_design_color_text_icon_black_3
                }
            )
            Spacer(modifier = Modifier.height(lego_design_spacing_xl))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {

                Box(
                    modifier = Modifier
                        .background(
                            color = Color.White,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .border(width = 1.dp, color = lego_design_color_background_brand_primary_6, shape = RoundedCornerShape(4.dp))
                        // 通过设置lineHeight来实现垂直居中
                        .height(40.dp)
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "重置",
                        color = lego_design_color_background_brand_primary_6,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.clickable {
                            block.invoke(0, true)
                            dismiss()
                        }
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .background(
                            color = lego_design_color_background_brand_primary_6,
                            shape = RoundedCornerShape(4.dp)
                        )
                        // 通过设置lineHeight来实现垂直居中
                        .height(40.dp)
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "确定",
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.clickable {
                            block.invoke(isChooseType, isChooseAvailable)
                            dismiss()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(lego_design_spacing_xxl))
        }
    }

    @Preview
    @Composable
    fun Priview() {
        FilterDialogContent()
    }
}







