package com.sisyphe.mobile.activity.ai.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.clickTrack
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 图书推荐 1
 * 门店找书 0
 */
@Composable
fun AiInputSuggestViewBookIntroduction(
    type: Int,
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel(),
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier
                .background(color = Color.White, shape = RoundedCornerShape(8.dp))
                .padding(lego_design_spacing_s)
        ) {
            Row {
                LegoText(
                    text = "✨\uFE0F 你可以这样问",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_3
                )
            }

            val bookQuestions = if (type == 0) {
                //门店找书
                remember {
                    aiMessageViewModel.storeRecommendationQuestion
                }
            } else {
                //图书推荐
                remember {
                    aiMessageViewModel.bookRecommendationQuestion
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_m),
            ) {
                itemsIndexed(bookQuestions) { index, title ->
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .clickableNoInteraction {
                            aiIntentViewModel.inputClickType.value = 0
                            aiIntentViewModel.isHideKeyBord.value = true
                            aiMessageViewModel.sendUserMessage(title)

                            val component = if (type == 1) {
                                "AI助手_底部图书推荐"
                            } else {
                                "AI助手_底部门店找书"
                            }
                            clickTrack {
                                buildJsonObject {
                                    put("Page", "AI助手")
                                    put("Component", component)
                                }
                            }
                        }
                    ) {
                        if (0 != index) {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = lego_design_color_line_gray_2
                            )
                        }

                        LegoText(
                            text = title,
                            attribute = lego_design_label_02_400,
                            color = lego_design_color_text_icon_black_1,
                            modifier = Modifier.padding(top = lego_design_spacing_m)
                        )
                    }
                }
            }
        }
    }
}