package com.sisyphe.market.dialog.specSelector.view

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.R
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert

/**
 * 赠品
 */
@Preview
@Composable
fun GaugeSelectorGiveaway(
    specProductViewModel: GaugeSelectorViewModel = viewModel(),
    productViewModel: ProductViewModel = viewModel()
) {

    val singleReachGiftActivityList = remember {
        specProductViewModel.singleReachGiftActivityList
    }
    if (singleReachGiftActivityList.size > 0) {
        val data = specProductViewModel.singleReachGiftActivityList[0]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = lego_design_spacing_m, end = lego_design_spacing_m)
                .height(24.dp)
                .background(
                    Color(0xffFCF2F2), shape = RoundedCornerShape(4.dp)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painter = painterResource(R.drawable.gauge_selector_gift), "")

            Spacer(
                modifier = Modifier
                    .width(8.dp)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .width(0.dp),
            ) {

                Row(
                    modifier = Modifier
                        .weight(1f)
                ) {
                    LegoText(
                        text = data.visibleName ?: "",
                        overflow = TextOverflow.Ellipsis,
                        attribute = lego_design_label_03_400,
                        maxLines = 1,
                        color = lego_design_color_text_icon_brand_tertiary,
                    )
                }


                Box(
                    modifier = Modifier.padding(end = lego_design_spacing_xxs),
                    contentAlignment = Alignment.CenterStart
                ) {
                    LegoText(
                        text = data.ruleConditionText,
                        attribute = lego_design_label_03_400,
                        maxLines = 1,
                        color = lego_design_color_text_icon_brand_tertiary,
                        modifier = Modifier
                            .wrapContentWidth()
                    )
                }
            }

            if (singleReachGiftActivityList[0].isCanJoin == true || data.noStock == true) {

                Spacer(
                    modifier = Modifier
                        .width(lego_design_spacing_xs)
                )

                val context = LocalContext.current
                Row(
                    modifier = Modifier.clickableNoInteraction {
                        if (singleReachGiftActivityList[0].isCanJoin == true) {
                            val isUnableSelect = (data.conditionActivityType == "EACH_REACH_GIFT")

                            ARouter.getInstance()
                                .build(Router.ActivityScope.giftsListActivity)
                                .withString(
                                    CommonConstant.BundleKey.GOODS_SKU_CODE,
                                    specProductViewModel.skuCode
                                )
                                .withBoolean(
                                    CommonConstant.BundleKey.GOODS_IS_COMBO,
                                    specProductViewModel.isCombo
                                )
                                .withInt(
                                    CommonConstant.BundleKey.GOODS_QUANTITY,
                                    specProductViewModel.quantity
                                )
                                .withStringArrayList(
                                    CommonConstant.BundleKey.GOODS_CODES,
                                    specProductViewModel.perFullSkuList.convert()
                                )
                                .withParcelable(
                                    CommonConstant.BundleKey.GOODS_ACTIVITY,
                                    specProductViewModel.singleReachGiftActivityList[0]
                                )
                                .withBoolean(
                                    CommonConstant.BundleKey.SPEC_TOP_UNABLE_SELECT,
                                    isUnableSelect
                                )
                                .withBoolean(CommonConstant.BundleKey.IS_FROM_SPEC_TOP, true)
                                .navigation()
                        } else {
                            if (data.noStock != true) {
                                Toast.makeText(context, "当前不满足活动条件！", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        }
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    //活动类型（满赠：REACH_GIFT； 每满赠：EACH_REACH_GIFT）
                    val text =
                        if (data.conditionActivityType == "REACH_GIFT" || data.conditionActivityType == "EACH_REACH_GIFT") {
                            /* 满赠||每满赠 */
                            if (data.noStock != true) {
                                if (data.conditionActivityType == "EACH_REACH_GIFT") {

                                    if (singleReachGiftActivityList[0].isCanJoin == true) {
                                        "查看赠品"
                                    } else {
                                        ""
                                    }

                                } else {
                                    "更换赠品"
                                }
                            } else {
                                "赠品已领完"
                            }
                        } else {
                            ""
                        }

                    LegoText(
                        text = text,
                        attribute = lego_design_label_03_400,
                        color = if (data.noStock != true) {
                            lego_design_color_text_icon_brand_tertiary
                        } else {
                            Color(0x66000000)
                        }
                    )

                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))


                    if (data.noStock != true) {
                        Icon(
                            imageVector = Lego.Default.ChevronRight(),
                            contentDescription = null,
                            tint = if (data.noStock != true) {
                                Color(0xffC50000)
                            } else {
                                Color(0x66000000)
                            },
                            modifier = Modifier.size(12.dp)
                        )
                    }

                }

                Spacer(modifier = Modifier.width(lego_design_spacing_xxs))

            }


        }
    }


}