package com.sisyphe.culture.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.sisyphe.culture.activity.CultureInfoApplyActivity
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

@Composable
internal fun CulturePreFilledComponent(
    modifier: Modifier = Modifier,
    culturePreFilledLocalViewModel: CulturePreFilledLocalViewModel = viewModel()
) {
    val existPreApplyInfo by remember { culturePreFilledLocalViewModel.existPreApplyInfo }
    val baseInfo by remember { culturePreFilledLocalViewModel.baseInfo }
    val activityId by remember { culturePreFilledLocalViewModel.activityId }
    val isRealName by remember { culturePreFilledLocalViewModel.isRealName }
    val distanceContent by remember { culturePreFilledLocalViewModel.distanceContent }

    Row(
        modifier = modifier
            .background(
                brush = Brush.linearGradient(
                    colors = arrayListOf(
                        Color(0xFF046626).copy(alpha = .02f),
                        Color(0xFF046626).copy(alpha = .05f),
                    )
                ),
                shape = RoundedCornerShape(4.dp)
            )
            .padding(horizontal = lego_design_spacing_xs),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        LegoText(
            text = "预填信息",
            attribute = lego_design_label_02_400,
            color = lego_design_color_text_icon_black_1,
            modifier = Modifier
                .align(Alignment.CenterVertically)
                .weight(1f)
        )

        if (null != existPreApplyInfo) {
            if (true == existPreApplyInfo) {
                Row(modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                        /* 已预填报名人信息，跳转预填报名人信息页面修改 */
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.cultureApplicantInfoActivity)
                            .withString(CommonConstant.BundleKey.ACTIVITY_ID, activityId)
                            .withParcelable(CommonConstant.BundleKey.DATA, baseInfo)
                            .withBoolean(CommonConstant.BundleKey.IS_REAL_NAME_APPLY, isRealName)
                            .withString(CommonConstant.BundleKey.DISTANCE_CONTENT, distanceContent)
                            .withSerializable(CommonConstant.BundleKey.CULTURE_INFO_SCENE, CultureInfoApplyActivity.CultureInfoScene.MODIFY_INFO)
                            .navigation()
                    }
                ) {
                    Icon(
                        imageVector = Lego.Filled.CheckCircle(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_brand_primary,
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.CenterVertically)
                    )

                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))

                    LegoText(
                        text = "已填写",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_1,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                    )

                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))

                    Icon(
                        imageVector = Lego.Default.ArrowRight(),
                        contentDescription = null,
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.CenterVertically),
                        tint = lego_design_color_text_icon_black_4
                    )
                }
            } else {
                Row(modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                        /* 未预填报名人信息，跳转预填报名人信息页面填写 */
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.cultureApplicantInfoActivity)
                            .withString(CommonConstant.BundleKey.ACTIVITY_ID, activityId)
                            .withParcelable(CommonConstant.BundleKey.DATA, baseInfo)
                            .withBoolean(CommonConstant.BundleKey.IS_REAL_NAME_APPLY, isRealName)
                            .withString(CommonConstant.BundleKey.DISTANCE_CONTENT, distanceContent)
                            .withSerializable(CommonConstant.BundleKey.CULTURE_INFO_SCENE, CultureInfoApplyActivity.CultureInfoScene.PRE_FILLED_INFO)
                            .navigation()
                    }
                ) {
                    LegoText(
                        text = "预填报名人信息，抢座快人一步~",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_brand_primary,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                    )

                    Icon(
                        imageVector = Lego.Default.ArrowRight(),
                        contentDescription = null,
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.CenterVertically),
                        tint = lego_design_color_text_icon_black_4
                    )
                }
            }
        }
    }
}

internal class CulturePreFilledLocalViewModel : ViewModel() {

    var existPreApplyInfo = mutableStateOf<Boolean?>(null)

    var baseInfo = mutableStateOf<CultureDetailResponse.CultureInfoBean.BaseInfo?>(null)

    var activityId = mutableStateOf<String?>(null)

    var isRealName = mutableStateOf(false)

    var distanceContent = mutableStateOf("")

    fun updateCultureInfoBean(cultureInfoBean: CultureDetailResponse.CultureInfoBean, activityId: String) {
        this.existPreApplyInfo.value = cultureInfoBean.existPreApplyInfo
        this.baseInfo.value = cultureInfoBean.baseInfo
        this.activityId.value = activityId
        this.isRealName.value = cultureInfoBean.baseInfo.isRealNameApply
    }

    fun updateDistanceContent(distanceContent: String) {
        if ("去这里" != distanceContent) {
            this.distanceContent.value = distanceContent
        }
    }
}

@Preview(backgroundColor = 0xFFFFFFFF)
@Composable
private fun CulturePreFilledComponentPreview() {
    CulturePreFilledComponent(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
    )
}