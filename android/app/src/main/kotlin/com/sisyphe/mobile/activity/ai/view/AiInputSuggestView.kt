import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.basic.shiftShadow
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_gray_2
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_shadow_s_onwhite
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.view.AiInputSuggestViewBookIntroduction
import com.sisyphe.mobile.activity.ai.view.AiInputSuggestViewFunction
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel

/**
 * 推荐页面
 */
@Composable
fun AiInputSuggestView(
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel()
) {
    val clickType = remember {
        aiIntentViewModel.inputClickType
    }

    Box {
        AnimatedVisibility(
            visible = clickType.value != 0,
            enter = slideInVertically(
                initialOffsetY = {
                    0
                }
            ) + expandVertically(),
            exit = slideOutVertically(
                targetOffsetY = {
                    0
                }
            ) + shrinkVertically(),
            modifier = Modifier.shiftShadow(
                cornersRadius = 12.dp,
                attribute = lego_design_shadow_s_onwhite.copy(offsetY = (-4).dp),
            )
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_m),
                modifier = Modifier
                    .fillMaxWidth()

                    .background(
                        color = lego_design_color_background_gray_2,
                        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                    )
                    .padding(lego_design_spacing_m)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    LegoText(
                        text = when (clickType.value) {
                            1 -> {
                                "图书推荐"
                            }

                            3 -> {
                                "门店找书"
                            }

                            else -> {
                                "快捷功能"
                            }
                        },
                        attribute = lego_design_label_02_500,
                        color = lego_design_color_text_icon_black_2,
                        modifier = Modifier
                    )
                    Icon(
                        imageVector = Lego.Default.CloseRegular(),
                        contentDescription = "关闭当前窗口",
                        modifier = Modifier
                            .width(24.dp)
                            .height(24.dp)
                            .clickableNoInteraction {
                                clickType.value = 0
                                aiIntentViewModel.isHideKeyBord.value = true
                            }
                    )
                }

                when (clickType.value) {
                    1 -> {
                        AiInputSuggestViewBookIntroduction(1)
                    }

                    2 -> {
                        /* 快捷功能 */
                        AiInputSuggestViewFunction()
                    }

                    3 -> {
                        AiInputSuggestViewBookIntroduction(0)
                    }
                }

                if (clickType.value == 0) {
                    //底部高度占位图
                    Spacer(Modifier.height(50.dp))
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
            modifier = Modifier
                .alpha(

                    if (clickType.value == 0) {
                        1f
                    } else {
                        0f
                    }

                )
                .padding(start = lego_design_spacing_m)
                .padding(bottom = lego_design_spacing_s, top = lego_design_spacing_m)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                modifier = Modifier
                    .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                    .padding(
                        horizontal = lego_design_spacing_xs,
                        vertical = lego_design_spacing_xxs
                    )
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }) {
                        clickType.value = 1
                        aiMessageViewModel.inputType.value = 0
                    }
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_ai_input_recommend),
                    "图书推荐",
                    modifier = Modifier
                        .width(16.dp)
                        .height(16.dp)
                )

                LegoText(
                    text = "图书推荐",
                    attribute = lego_design_label_02_500,
                    color = lego_design_color_text_icon_black_2
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                modifier = Modifier
                    .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                    .padding(
                        horizontal = lego_design_spacing_xs,
                        vertical = lego_design_spacing_xxs
                    )
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        clickType.value = 3
                        aiMessageViewModel.inputType.value = 0
                    }
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_ai_input_find_book),
                    "门店找书",
                    modifier = Modifier
                        .width(16.dp)
                        .height(16.dp)
                )

                LegoText(
                    text = "门店找书",
                    attribute = lego_design_label_02_500,
                    color = lego_design_color_text_icon_black_2
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                modifier = Modifier
                    .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                    .padding(
                        horizontal = lego_design_spacing_xs,
                        vertical = lego_design_spacing_xxs
                    )
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }) {
                        clickType.value = 2
                        aiMessageViewModel.inputType.value = 0
                    }
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_ai_input_shortcut_function),
                    "快捷功能",
                    modifier = Modifier
                        .width(16.dp)
                        .height(16.dp)
                )

                LegoText(
                    text = "快捷功能",
                    attribute = lego_design_label_02_500,
                    color = lego_design_color_text_icon_black_2
                )
            }
        }
    }

}