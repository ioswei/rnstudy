package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_03_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.clickTrack
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundAiRecommendationViewModel
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Composable
fun ShopAroundAiRecommendationTopBarView(
    title: String = "",
    setIsBlackTheme: MutableState<Boolean>,
    clickLeft: () -> Unit = {},
    shopAroundAiRecommendationViewModel: ShopAroundAiRecommendationViewModel = viewModel()
) {

    val isBlackTheme = remember {
        setIsBlackTheme
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        contentAlignment = Alignment.CenterStart
    ) {

        Icon(
            imageVector = Lego.Default.ArrowLeft(),
            contentDescription = null,
            tint = if (isBlackTheme.value) {
                Color.Black
            } else {
                Color.White
            },
            modifier = Modifier
                .clickableNoInteraction {
                    clickLeft.invoke()
                }
                .padding(start = lego_design_spacing_m)
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            LegoText(
                title, attribute = lego_design_title_03_500, color = if (isBlackTheme.value) {
                    Color.Black
                } else {
                    Color.White
                }
            )
        }


        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = lego_design_spacing_m),
            horizontalArrangement = Arrangement.End
        ) {

            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.shop_around_ai_recommend_setting_genal_default),
                contentDescription = null,
                tint = if (isBlackTheme.value) {
                    Color.Black
                } else {
                    Color.White
                },
                modifier = Modifier.size(16.dp)
            )

            Spacer(modifier = Modifier.width(lego_design_spacing_xxs))

            LegoText(
                "修改偏好", attribute = lego_design_label_02_400,
                color = if (isBlackTheme.value) {
                    Color.Black
                } else {
                    Color.White
                },
                modifier = Modifier.clickableNoInteraction {

                    clickTrack {
                        buildJsonObject {
                            put("Page", "逛店模式主页")
                            put("Component", "AI荐书主页—修改偏好")
                        }
                    }


                    if (!shopAroundAiRecommendationViewModel.isShowWholeTransitionAnim.value) {
                        shopAroundAiRecommendationViewModel.isShowSetting.value = true
                    }
                }
            )
        }
    }

}