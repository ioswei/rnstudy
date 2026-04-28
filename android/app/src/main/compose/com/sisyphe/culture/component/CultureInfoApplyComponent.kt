package com.sisyphe.culture.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_background_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_color_text_icon_white_3
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_02_500
import com.lego.design.lego_design_title_serif_01_600
import com.sisyphe.mobile.R
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert
import com.sisyphe.toolkit.getCultureProtocol
import java.util.Locale

@Composable
internal fun CultureInfoApplyComponent(
    modifier: Modifier = Modifier,
    cultureInfoApplyViewModel: CultureInfoApplyViewModel = viewModel(),
    cultureApplicantManagerViewModel: CultureApplicantManagerViewModel = viewModel(),
    addApplicantClick: () -> Unit,
    onLimitBlock: (Int) -> Unit,
    onMaxLimitBlock: () -> Unit,
) {

    val cultureBaseInfo by remember { cultureInfoApplyViewModel.cultureBaseInfo }
    val distanceContent by remember { cultureInfoApplyViewModel.distanceContent }
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(color = lego_design_color_text_icon_brand_primary)
    ) {
        Image(
            painter = painterResource(id = R.drawable.lib_culture_ic_applicant_info_header),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth()
        )

        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = statusBarHeight + 16.dp + 44.dp)
        ) {
            LegoText(
                text = cultureBaseInfo?.activityName ?: "",
                attribute = lego_design_title_serif_01_600,
                color = lego_design_color_text_icon_white_1,
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = lego_design_spacing_m)
            )

            LegoText(
                text = String.format(
                    Locale.CHINA,
                    "%s（%s）%s - %s",
                    cultureBaseInfo?.activityStartTime?.convert("yyyy.MM.dd"),
                    cultureBaseInfo?.activityStartTime?.convert("EE"),
                    cultureBaseInfo?.activityStartTime?.convert("HH:mm"),
                    cultureBaseInfo?.activityEndTime?.convert("HH:mm")
                ),
                attribute = lego_design_label_03_400,
                color = lego_design_color_text_icon_white_1,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = lego_design_spacing_s, start = lego_design_spacing_m)
            )

            if (true == cultureBaseInfo?.stationName?.isNotEmpty()) {
                LegoText(
                    text = cultureBaseInfo?.stationName ?: "",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_white_1,
                    maxLines = 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = lego_design_spacing_s, start = lego_design_spacing_m)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = lego_design_spacing_xxxs, start = lego_design_spacing_m)
            ) {
                LegoText(
                    text = distanceContent,
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_white_3,
                    maxLines = 1,
                    modifier = Modifier
                )

                LegoText(
                    text = cultureBaseInfo?.addressDetail ?: "",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_white_3,
                    maxLines = 1,
                    modifier = Modifier
                )
            }

            Column(
                modifier = Modifier
                    .padding(top = lego_design_spacing_m)
                    .fillMaxWidth()
                    .background(color = lego_design_color_background_gray_2, shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            ) {
                LegoText(
                    text = "报名须知",
                    attribute = lego_design_title_02_500,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier.padding(start = lego_design_spacing_s, top = lego_design_spacing_m)
                )

                LegoText(
                    text = cultureBaseInfo?.applyInstructions ?: "",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = lego_design_spacing_s, top = lego_design_spacing_xs)
                )

                LegoText(
                    text = "《文化活动用户协议信息》",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_brand_primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = lego_design_spacing_s)
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.websiteAct)
                                .withString(CommonConstant.BundleKey.TITLE, "西西弗文化活动用户协议")
                                .withString(CommonConstant.BundleKey.TURN_URL, getCultureProtocol())
                                .navigation()
                        }
                )
            }

            CultureApplyConfirmApplicantManagerComponent(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = lego_design_color_background_gray_2)
                    .padding(top = lego_design_spacing_xl)
                    .padding(horizontal = lego_design_spacing_s),
                cultureApplicantManagerViewModel = cultureApplicantManagerViewModel,
                addApplicantClick = {
                    addApplicantClick()
                },
                onLimitBlock = {
                    onLimitBlock(it)
                },
                onMaxLimitBlock = {
                    onMaxLimitBlock()
                }
            )
        }
    }
}

internal class CultureInfoApplyViewModel : ViewModel() {

    val cultureBaseInfo = mutableStateOf<CultureDetailResponse.CultureInfoBean.BaseInfo?>(null)

    fun updateCultureBaseInfo(cultureBaseInfo: CultureDetailResponse.CultureInfoBean.BaseInfo) {
        this.cultureBaseInfo.value = cultureBaseInfo
    }

    val distanceContent = mutableStateOf("")

    fun updateDistanceContent(distanceContent: String) {
        this.distanceContent.value = distanceContent
    }
}