package com.sisyphe.order.fragment

import android.app.Application
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_background_gray_1
import com.lego.design.lego_design_color_background_white
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_04_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_02_500
import com.lego.design.lego_design_title_serif_03_600
import com.lego.design.lego_design_title_serif_04_600
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.gaea.entity.shoppingcart.CalculatorBean
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * 购物车优惠金额弹窗
 */
@Composable
fun ShoppingCartDiscountComponent(
    shoppingCartDiscountViewModel: ShoppingCartDiscountViewModel = viewModel(),
    onDismissListener: () -> Unit
) {
    val calculatorBean by remember { shoppingCartDiscountViewModel.calculatorBean }
    val coroutineScope = rememberCoroutineScope()

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(color = lego_design_color_text_icon_black_1.copy(alpha = .45f))
            .clickableNoInteraction {
                shoppingCartDiscountViewModel.isDiscountDialogVisible.value = false

                coroutineScope.launch(Dispatchers.IO) {
                    delay(150L)
                    withContext(Dispatchers.Main) {
                        onDismissListener()
                    }
                }
            }
    ) {
        val isDiscountDialogVisible by remember { shoppingCartDiscountViewModel.isDiscountDialogVisible }

        AnimatedVisibility(
            visible = isDiscountDialogVisible,
            enter = slideInVertically(animationSpec = tween(durationMillis = 300, easing = FastOutLinearInEasing)) { it },
            exit = slideOutVertically(animationSpec = tween(durationMillis = 150, easing = FastOutLinearInEasing)) { it }
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(
                        color = lego_design_color_background_white,
                        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                    )
                    .clickableNoInteraction { }
            ) {
                LegoText(
                    text = "优惠明细",
                    attribute = lego_design_title_02_500,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                        .padding(vertical = lego_design_spacing_m)
                )

                calculatorBean?.discountDetails?.let { cartDiscountEntityList ->
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
                        modifier = Modifier
                            .padding(horizontal = lego_design_spacing_m)
                            .fillMaxWidth()
                            .background(color = lego_design_color_background_gray_1, shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = lego_design_spacing_m)
                            .padding(top = lego_design_spacing_xs, bottom = lego_design_spacing_xs)
                    ) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .padding(vertical = lego_design_spacing_xxs)
                                    .fillMaxWidth()
                            ) {
                                LegoText(
                                    text = "商品总价",
                                    attribute = lego_design_label_02_400,
                                    color = lego_design_color_text_icon_black_1,
                                    modifier = Modifier.weight(1f)
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                ) {
                                    LegoText(
                                        text = "¥",
                                        attribute = lego_design_label_04_400,
                                        color = lego_design_color_text_icon_black_1
                                    )

                                    LegoText(
                                        text = String.format(Locale.CHINA, "%.2f", calculatorBean?.totalPrice ?: 0.0),
                                        attribute = lego_design_label_03_400,
                                        color = lego_design_color_text_icon_black_1
                                    )
                                }
                            }

                            HorizontalDivider(
                                thickness = 1.dp,
                                color = lego_design_color_line_gray_2,
                                modifier = Modifier
                                    .padding(top = lego_design_spacing_xxs)
                            )
                        }

                        items(cartDiscountEntityList) { cartDiscountEntity ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .padding(vertical = lego_design_spacing_xxs)
                                    .fillMaxWidth()
                            ) {
                                LegoText(
                                    text = cartDiscountEntity.discountItem,
                                    attribute = lego_design_label_02_400,
                                    color = lego_design_color_text_icon_black_1,
                                    modifier = Modifier.weight(1f)
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                ) {
                                    LegoText(
                                        text = "-¥",
                                        attribute = lego_design_label_04_400,
                                        color = lego_design_color_text_icon_black_1
                                    )

                                    LegoText(
                                        text = String.format(Locale.CHINA, "%.2f", cartDiscountEntity.discountAmount),
                                        attribute = lego_design_label_03_400,
                                        color = lego_design_color_text_icon_black_1
                                    )
                                }
                            }

                            HorizontalDivider(
                                thickness = 1.dp,
                                color = lego_design_color_line_gray_2,
                                modifier = Modifier
                                    .padding(top = lego_design_spacing_xxs)
                            )
                        }

                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .padding(vertical = lego_design_spacing_xs)
                                    .fillMaxWidth()
                            ) {
                                LegoText(
                                    text = "合计",
                                    attribute = lego_design_title_02_500,
                                    color = lego_design_color_text_icon_black_1,
                                    modifier = Modifier.weight(1f)
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                ) {
                                    LegoText(
                                        text = "¥",
                                        attribute = lego_design_title_serif_04_600,
                                        color = lego_design_color_text_icon_brand_tertiary
                                    )

                                    LegoText(
                                        text = String.format(Locale.CHINA, "%.2f", calculatorBean?.afterDiscountPrice ?: 0.0),
                                        attribute = lego_design_title_serif_03_600,
                                        color = lego_design_color_text_icon_brand_tertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

class ShoppingCartDiscountViewModel(application: Application) : AndroidViewModel(application) {

    val isDiscountDialogVisible = mutableStateOf(false)

    val calculatorBean = mutableStateOf<CalculatorBean?>(null)

    fun updateCalculatorBean(calculatorBean: CalculatorBean?) {
        this.calculatorBean.value = calculatorBean
    }
}