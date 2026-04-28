package com.sisyphe.culture.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.basic.LegoToast
import com.lego.basic.LegoToastContentComponent
import com.lego.basic.rememberLegoToastState
import com.lego.button.LegoBoxButton
import com.lego.button.LegoBoxButtonStyle
import com.lego.design.Lego
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_line_brand_primary
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_black_5
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_02_500
import com.lego.design.lego_design_title_04_500
import com.sisyphe.framework.Cache
import com.sisyphe.gaea.pojo.response.ApplicantBean
import com.sisyphe.gaea.pojo.response.CredentialsType
import com.sisyphe.toolkit.limit

/**
 * 报名人管理组件
 */
@Composable
internal fun CultureApplyConfirmApplicantManagerComponent(
    modifier: Modifier = Modifier,
    cultureApplicantManagerViewModel: CultureApplicantManagerViewModel = viewModel(),
    addApplicantClick: () -> Unit,
    onLimitBlock: (Int) -> Unit,
    onMaxLimitBlock: () -> Unit,
) {
    val isRealName by remember { cultureApplicantManagerViewModel.isRealName }
    val maxApplicantCount by remember { cultureApplicantManagerViewModel.maxApplicantCount }

    Column(
        modifier = modifier,
    ) {
        LegoText(
            text = if (isRealName) "选择报名人" else "报名信息",
            attribute = lego_design_title_02_500,
            color = lego_design_color_text_icon_black_1
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
        ) {
            if (isRealName) {
//                if (maxApplicantCount in 0..1) {
//                    LegoText(
//                        text = "本次活动单ID只能报名",
//                        attribute = lego_design_label_03_400,
//                        color = lego_design_color_text_icon_black_4,
//                        modifier = Modifier.align(Alignment.CenterVertically)
//                    )
//                    LegoText(
//                        text = "\u00201",
//                        attribute = lego_design_label_03_400,
//                        color = lego_design_color_text_icon_black_1,
//                        modifier = Modifier
//                            .align(Alignment.CenterVertically)
//                            .padding(top = 2.dp)
//                    )
//                    LegoText(
//                        text = "人",
//                        attribute = lego_design_label_03_400,
//                        color = lego_design_color_text_icon_black_4,
//                        modifier = Modifier.align(Alignment.CenterVertically)
//                    )
//                } else if (1 < maxApplicantCount) {
                    LegoText(
                        text = "本次活动最多可选择",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_4,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    LegoText(
                        text = "\u0020$maxApplicantCount",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_1,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .padding(top = 2.dp)
                    )
                    LegoText(
                        text = "位报名人",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_4,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
//                }
            } else {
                LegoText(
                    text = "本次活动最多可选择",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_4,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
                LegoText(
                    text = "\u0020$maxApplicantCount",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .padding(top = 2.dp)
                )
                LegoText(
                    text = "位报名人",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_4,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }

        Spacer(modifier = Modifier.height(lego_design_spacing_xs))

        if (isRealName) {
            CultureApplyConfirmApplicantManagerRealNameComponent(
                cultureApplicantManagerViewModel = cultureApplicantManagerViewModel,
                addApplicantClick = addApplicantClick,
                onLimitBlock = onLimitBlock,
                onMaxLimitBlock = onMaxLimitBlock
            )
        } else {
            CultureApplyConfirmApplicantManagerNoRealNameComponent(cultureApplicantManagerViewModel = cultureApplicantManagerViewModel)
        }
    }
}

/**
 * 实名报名人管理组件
 */
@Composable
private fun CultureApplyConfirmApplicantManagerRealNameComponent(
    cultureApplicantManagerViewModel: CultureApplicantManagerViewModel = viewModel(),
    addApplicantClick: () -> Unit,
    onLimitBlock: (Int) -> Unit,
    onMaxLimitBlock: () -> Unit,
) {
    val applicantList = remember { cultureApplicantManagerViewModel.applicantList }
    val maxApplicantCount by remember { cultureApplicantManagerViewModel.maxApplicantCount }
    val expanded by remember { mutableStateOf(true) }

    LegoToast(
        toastState = rememberLegoToastState(),
        toastContent = {
            LegoToastContentComponent(
                prefix = {
                    Icon(imageVector = Lego.Filled.CheckCircle(), contentDescription = null, tint = lego_design_color_text_icon_brand_primary)
                },
                context = "本次活动单ID只能报名${maxApplicantCount}人"
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                .padding(12.dp)
        ) {
            if (applicantList.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (expanded) {
                        applicantList.forEachIndexed { index, applicantBean ->
                            Row(modifier = Modifier.padding(bottom = if (index == applicantList.lastIndex) 0.dp else lego_design_spacing_xl)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    LegoText(
                                        text = applicantBean.name,
                                        attribute = lego_design_title_04_500,
                                        color = lego_design_color_text_icon_black_1
                                    )
                                    Row(modifier = Modifier.padding(top = lego_design_spacing_xxs)) {
                                        val credentialsName = when (applicantBean.credentialsType) {
                                            CredentialsType.ID_CARD -> "身份证"
                                            CredentialsType.MTP_HK_MACAO -> "港澳居民来往内地通行证"
                                            CredentialsType.MTP_TW -> "台胞证"
                                            CredentialsType.PASSPORT -> "护照"
                                        }
                                        LegoText(
                                            text = "$credentialsName：",
                                            attribute = lego_design_label_02_400,
                                            color = lego_design_color_text_icon_black_3
                                        )

                                        LegoText(
                                            text = applicantBean.credentialsNo,
                                            attribute = lego_design_label_02_400,
                                            color = lego_design_color_text_icon_black_3
                                        )
                                    }
                                }

                                if (applicantBean.isCheck.value) {
                                    Icon(
                                        imageVector = Lego.Filled.CheckCircle(),
                                        contentDescription = null,
                                        tint = lego_design_color_text_icon_brand_primary,
                                        modifier = Modifier
                                            .align(Alignment.CenterVertically)
                                            .clickable {
                                                applicantList[index].isCheck.value = false
                                            }
                                    )
                                } else {
                                    Icon(
                                        imageVector = Lego.Line.Radio(),
                                        contentDescription = null,
                                        tint = lego_design_color_text_icon_black_4,
                                        modifier = Modifier
                                            .align(Alignment.CenterVertically)
                                            .clickable {
                                                if (applicantList.filter { it.isCheck.value }.size < maxApplicantCount) {
                                                    applicantList[index].isCheck.value = true
                                                } else {
                                                    onLimitBlock(maxApplicantCount)
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    } else {
                        applicantList.limit(5u).forEachIndexed { index, applicantBean ->
                            Row(modifier = Modifier.padding(bottom = if (index == applicantList.lastIndex) 0.dp else lego_design_spacing_xl)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    LegoText(
                                        text = applicantBean.name,
                                        attribute = lego_design_title_04_500,
                                        color = lego_design_color_text_icon_black_1
                                    )
                                    Row(modifier = Modifier.padding(top = lego_design_spacing_xxs)) {
                                        val credentialsName = when (applicantBean.credentialsType) {
                                            CredentialsType.ID_CARD -> "身份证"
                                            CredentialsType.MTP_HK_MACAO -> "港澳居民来往内地通行证"
                                            CredentialsType.MTP_TW -> "台胞证"
                                            CredentialsType.PASSPORT -> "护照"
                                        }
                                        LegoText(
                                            text = "$credentialsName：",
                                            attribute = lego_design_label_02_400,
                                            color = lego_design_color_text_icon_black_3
                                        )

                                        LegoText(
                                            text = applicantBean.credentialsNo,
                                            attribute = lego_design_label_02_400,
                                            color = lego_design_color_text_icon_black_3
                                        )
                                    }
                                }

                                if (applicantBean.isCheck.value) {
                                    Icon(
                                        imageVector = Lego.Filled.CheckCircle(),
                                        contentDescription = null,
                                        tint = lego_design_color_text_icon_brand_primary,
                                        modifier = Modifier
                                            .align(Alignment.CenterVertically)
                                            .clickable {
                                                applicantList[index].isCheck.value = false
                                            }
                                    )
                                } else {
                                    Icon(
                                        imageVector = Lego.Line.Radio(),
                                        contentDescription = null,
                                        tint = lego_design_color_text_icon_black_4,
                                        modifier = Modifier
                                            .align(Alignment.CenterVertically)
                                            .clickable {
                                                if (applicantList.filter { it.isCheck.value }.size < maxApplicantCount) {
                                                    applicantList[index].isCheck.value = true
                                                } else {
                                                    onLimitBlock(maxApplicantCount)
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }

//                    if (5 < applicantList.size) {
//                        if (expanded) {
//                            Row(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .align(Alignment.CenterHorizontally)
//                                    .padding(top = lego_design_spacing_s)
//                                    .clickable {
//                                        expanded = false
//                                    },
//                                horizontalArrangement = Arrangement.Center
//                            ) {
//                                LegoText(
//                                    text = "收起",
//                                    attribute = lego_design_label_02_400,
//                                    color = lego_design_color_text_icon_black_3,
//                                    textAlign = TextAlign.Center,
//                                    modifier = Modifier
//                                        .align(Alignment.CenterVertically)
//                                        .padding(end = lego_design_spacing_xxs)
//                                )
//                                Icon(
//                                    imageVector = Lego.Default.ChevronUp(),
//                                    contentDescription = null,
//                                    tint = lego_design_color_text_icon_black_3
//                                )
//                            }
//                        } else {
//                            Row(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .align(Alignment.CenterHorizontally)
//                                    .padding(top = lego_design_spacing_s)
//                                    .clickable {
//                                        expanded = true
//                                    },
//                                horizontalArrangement = Arrangement.Center
//                            ) {
//                                LegoText(
//                                    text = "展开更多",
//                                    attribute = lego_design_label_02_400,
//                                    color = lego_design_color_text_icon_black_3,
//                                    textAlign = TextAlign.Center,
//                                    modifier = Modifier
//                                        .align(Alignment.CenterVertically)
//                                        .padding(end = lego_design_spacing_xxs)
//                                )
//                                Icon(
//                                    imageVector = Lego.Default.ChevronDown(),
//                                    contentDescription = null,
//                                    tint = lego_design_color_text_icon_black_3
//                                )
//                            }
//                        }
//                    }
                }
            } else {
                Image(
                    painter = painterResource(id = com.sisyphe.framework.R.mipmap.lib_framework_v2_no_data),
                    contentDescription = null,
                    modifier = Modifier
                        .width(130.dp)
                        .height(120.dp)
                        .align(Alignment.CenterHorizontally),
                )

                LegoText(
                    text = "你没有添加报名人",
                    attribute = lego_design_body_02_400,
                    color = lego_design_color_text_icon_black_3,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = lego_design_spacing_s)
                )
            }

            LegoBoxButton(
                iconLeft = {
                    Icon(
                        imageVector = Lego.Default.Plus(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_brand_primary
                    )
                },
                contentStr = "新增",
                style = LegoBoxButtonStyle.STYLE_TWO,
                isBlockButton = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = lego_design_spacing_s)
            ) {
                if (10 > applicantList.size) {
                    addApplicantClick.invoke()
                } else {
                    onMaxLimitBlock.invoke()
                }
            }
        }
    }
}

/**
 * 非实名报名人管理组件
 */
@Composable
private fun CultureApplyConfirmApplicantManagerNoRealNameComponent(cultureApplicantManagerViewModel: CultureApplicantManagerViewModel) {
    val maxApplicantCount by remember { cultureApplicantManagerViewModel.maxApplicantCount }
    val applicantName by remember { cultureApplicantManagerViewModel.applicantName }
    val applicantCount by remember { cultureApplicantManagerViewModel.applicantCount }

    var applicantPhoneNumber by remember { mutableStateOf("") }

    SideEffect {
        applicantPhoneNumber = Cache.userInfo?.phone ?: ""
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
            .padding(horizontal = lego_design_spacing_s)
            .padding(bottom = lego_design_spacing_s)
            .imePadding()
    ) {
        /* 报名人 */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            LegoText(
                text = "报名人",
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_2,
                modifier = Modifier
                    .width(56.dp)
                    .align(Alignment.CenterVertically),
            )

            BasicTextField(
                value = applicantName,
                cursorBrush = SolidColor(lego_design_color_line_brand_primary),
                onValueChange = {
                    cultureApplicantManagerViewModel.updateApplicantName(it)
                },
                maxLines = 1,
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(start = lego_design_spacing_xs),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (applicantName.isNotEmpty()) {
                            innerTextField()
                        } else {
                            LegoText(
                                text = "请输入",
                                attribute = lego_design_label_02_400,
                                color = lego_design_color_text_icon_black_5,
                                maxLines = 1,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.CenterStart),
                                textAlign = TextAlign.Start
                            )
                        }

                        HorizontalDivider(
                            color = lego_design_color_line_gray_2,
                            modifier = Modifier
                                .background(color = lego_design_color_line_gray_2)
                                .align(Alignment.BottomCenter)
                        )
                    }
                },
            )
        }

        /* 手机号 */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
        ) {
            LegoText(
                text = "手机号",
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_2,
                modifier = Modifier
                    .width(56.dp)
                    .padding(vertical = lego_design_spacing_s)
                    .align(Alignment.CenterVertically),
            )

            BasicTextField(
                enabled = false,
                value = "",
                onValueChange = {},
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(start = lego_design_spacing_xs),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        LegoText(
                            text = applicantPhoneNumber,
                            attribute = lego_design_label_02_400,
                            color = lego_design_color_text_icon_black_2,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    innerTextField()
                }
            )
        }

        if (1 < maxApplicantCount) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = lego_design_spacing_s),
            ) {
                LegoText(
                    text = "报名人数",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_2,
                    modifier = Modifier
                        .width(56.dp)
                )

                BasicTextField(
                    value = "",
                    onValueChange = {
                        cultureApplicantManagerViewModel.updateApplicantCount(it.toInt())
                    },
                    decorationBox = {
                        Row {
                            Icon(
                                imageVector = Lego.Line.MinusCircle(),
                                contentDescription = null,
                                tint = lego_design_color_text_icon_black_4,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable(1 < applicantCount) {
                                        cultureApplicantManagerViewModel.reduceApplicantCount()
                                    }
                            )

                            Box(
                                modifier = Modifier
                                    .requiredWidth(24.dp)
                                    .fillMaxHeight()
                                    .align(Alignment.CenterVertically),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = if (0 == applicantCount) "1" else "$applicantCount")
                            }

                            Icon(
                                imageVector = Lego.Filled.PlusCircle(),
                                contentDescription = null,
                                tint = lego_design_color_text_icon_black_4,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable(maxApplicantCount > applicantCount) {
                                        cultureApplicantManagerViewModel.increaseApplicantCount()
                                    }
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .padding(start = lego_design_spacing_xs)
                )
            }

            Row(
                modifier = Modifier
                    .padding(start = 56.dp + lego_design_spacing_xs, top = lego_design_spacing_xxs)
            ) {
                LegoText(
                    text = "活动当日，入场时可兑换",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_4,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
                LegoText(
                    text = "\u0020$applicantCount",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .padding(top = 2.dp)
                )
                LegoText(
                    text = "张入场卷",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_4,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }
    }
}

internal class CultureApplicantManagerViewModel : ViewModel() {

    val isRealName = mutableStateOf(false)

    val maxApplicantCount = mutableIntStateOf(1)

    val applicantList = mutableStateListOf<ApplicantBean>()

    val applicantName = mutableStateOf("")

    val applicantCount = mutableIntStateOf(1)

    fun updateIsRealName(isRealName: Boolean) {
        this.isRealName.value = isRealName
    }

    fun updateMaxApplicantCount(maxApplicantCount: Int) {
        this.maxApplicantCount.intValue = maxApplicantCount
    }

    fun updateApplicantList(applicantList: List<ApplicantBean>) {
        this.applicantList.clear()
        applicantList.forEach {
            this.applicantList.add(it)
        }
    }

    fun updateApplicantName(applicantName: String) {
        this.applicantName.value = applicantName
    }

    fun updateApplicantCount(applicantCount: Int) {
        this.applicantCount.intValue = applicantCount
    }

    fun increaseApplicantCount() {
        var current = this.applicantCount.intValue
        current++
        this.applicantCount.intValue = current
    }

    fun reduceApplicantCount() {
        var current = this.applicantCount.intValue
        current--
        this.applicantCount.intValue = current
    }
}