package com.sisyphe.culture.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.FieldLineInputState
import com.lego.FieldLineType
import com.lego.LegoFieldLine
import com.lego.LegoNormPicker
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_title_03_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.culture.viewmodel.SubscriberManagementViewModel
import com.sisyphe.gaea.pojo.response.ApplicantBean
import com.sisyphe.gaea.pojo.response.CredentialsType
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast

/**
 * 新增报名人
 */
@Composable
fun AddSubscriberManagement(
    finish: () -> Unit,
    subscriberManagementViewModel: SubscriberManagementViewModel = viewModel(),
    clickBtn: (applicantBean: ApplicantBean) -> Unit
) {

    val applicantBean = ApplicantBean()

    val items = mutableListOf(
        "身份证", "港澳居民来往内地通行证", "台胞证", "护照"
    )

    //真实姓名
    val realName = remember {
        mutableStateOf("")
    }

    //证件号码
    val realCardNo = remember {
        mutableStateOf("")
    }

    //是否同意勾选协议
    val isCheckedAgreement = remember {
        subscriberManagementViewModel.isCheckedAgreement
    }

    val cardType = remember {
        subscriberManagementViewModel.cardTypeName
    }

    val isShowDropdownMenu = remember {
        subscriberManagementViewModel.isShowDropdownMenu
    }

    val isNumberError = remember {
        subscriberManagementViewModel.isNumberError
    }

    val isNameError = remember {
        subscriberManagementViewModel.isNameError
    }

    val isExpandAddSubscriber = remember {
        subscriberManagementViewModel.subscriberManagementViewModel
    }

    if (isExpandAddSubscriber.value) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x38000000))
                .clickableNoInteraction {
                    //禁止透传
                    isExpandAddSubscriber.value = false
                }, contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .imePadding()
                    .background(Color.White, shape = RoundedCornerShape(topEnd = 12.dp, topStart = 12.dp))
                    .fillMaxWidth()
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        LegoText("新增报名人", attribute = lego_design_title_03_500)
                    }

                    Icon(
                        imageVector = Lego.Default.CloseRegular(),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = lego_design_spacing_m)
                            .clickableNoInteraction {
                                finish.invoke()
                            }
                    )
                }

                LegoText(
                    "证件类型",
                    attribute = lego_design_label_02_400,
                    modifier = Modifier.padding(
                        start = lego_design_spacing_m,
                        end = lego_design_spacing_m
                    )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = lego_design_spacing_m, top = lego_design_spacing_s, end = lego_design_spacing_m)
                        .height(40.dp)
                        .border(
                            1.dp, color = Color(0xffe1e1e1),
                            shape = RoundedCornerShape(4.dp)
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {

                    Row(
                        modifier = Modifier
                            .padding(start = lego_design_spacing_s, end = lego_design_spacing_s)
                            .clickableNoInteraction {
                                isShowDropdownMenu.value = !isShowDropdownMenu.value
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegoText(cardType.value, attribute = lego_design_label_02_400, modifier = Modifier.weight(1f))
                        Image(painter = painterResource(R.drawable.lib_framework_more_open_gray),
                            "",
                            colorFilter = ColorFilter.tint(Color(0x66000000)) )
                    }

                }

                Spacer(modifier = Modifier.height(lego_design_spacing_xl))

                LegoText(
                    "真实姓名",
                    attribute = lego_design_label_02_400,
                    modifier = Modifier.padding(start = lego_design_spacing_m, end = lego_design_spacing_m)
                )

                LegoFieldLine(
                    modifier = Modifier
                        .padding(top = lego_design_spacing_s, start = lego_design_spacing_m, end = lego_design_spacing_m)
                        .background(shape = RoundedCornerShape(2.dp), color = Color.White),
                    inputType = FieldLineType.BOX,
                    hintMessage = "请输入",
                    hasMaxInputLimit = false,
                    isFocusShowKeyboard = true,
                    hasShowOtherIcon = false,
                    fieldLineInputState = if (isNameError.value) {
                        FieldLineInputState.ERROR
                    } else {
                        FieldLineInputState.NORM
                    },

                    alertMessage = if (isNameError.value) {
                        subscriberManagementViewModel.isNameErrorMessage
                    } else {
                        ""
                    }

                ) {
                    isNameError.value = false
                    realName.value = it
                }
                Spacer(modifier = Modifier.height(lego_design_spacing_xl))

                LegoText(
                    "证件号码",
                    attribute = lego_design_label_02_400,
                    modifier = Modifier.padding(start = lego_design_spacing_m, end = lego_design_spacing_m)
                )

                LegoFieldLine(
                    modifier = Modifier
                        .padding(top = lego_design_spacing_s, start = lego_design_spacing_m, end = lego_design_spacing_m)
                        .background(shape = RoundedCornerShape(2.dp), color = Color.White),
                    inputType = FieldLineType.BOX,
                    hintMessage = "请输入",
                    hasMaxInputLimit = false,
                    hasShowOtherIcon = false,
                    fieldLineInputState = if (isNumberError.value) {
                        FieldLineInputState.ERROR
                    } else {
                        FieldLineInputState.NORM
                    },
                    alertMessage = if (isNumberError.value) {
                        subscriberManagementViewModel.isNumberErrorMessage
                    } else {
                        ""
                    },
                ) {
                    isNumberError.value = false
                    realCardNo.value = it
                }

                Spacer(modifier = Modifier.height(lego_design_spacing_xl))
                Row(
                    modifier = Modifier.padding(
                        start = lego_design_spacing_m,
                        top = lego_design_spacing_m,
                        end = lego_design_spacing_m
                    ),
                    verticalAlignment = Alignment.CenterVertically

                ) {
                    Image(
                        painter = painterResource(
                            id = if (!isCheckedAgreement.value) {
                                R.drawable.lib_login_ic_check_box_icon_default // 选中状态的图片
                            } else {
                                R.drawable.lib_login_ic_check_box_icon_seleted // 未选中状态的图片
                            }
                        ),
                        contentDescription = null,
                        modifier = Modifier
                            .size(20.dp)
                            .clickableNoInteraction {
                                isCheckedAgreement.value = !isCheckedAgreement.value
                            }
                    )

                    Spacer(modifier = Modifier.width(lego_design_spacing_xs))
                    Text("勾选表示已阅读并同意", fontSize = 14.sp)
                    Text("《实名须知》", fontSize = 14.sp, color = Color(0xff046626), modifier = Modifier.clickableNoInteraction {
                        ARouter.getInstance().build(Router.ActivityScope.cultureRealNameRule).navigation()
                    })

                }


                val context = LocalContext.current
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = lego_design_spacing_m, end = lego_design_spacing_m)
                        .padding(top = lego_design_spacing_xs)
                        .height(40.dp)
                        .background(Color(0xff046626), shape = RoundedCornerShape(4.dp))
                        .clickableNoInteraction {
                            if (realName.value.isBlank()) {
                                isNameError.value = true
                                subscriberManagementViewModel.isNameErrorMessage = "输入姓名"
                                return@clickableNoInteraction
                            }


                            if (realCardNo.value.isBlank()) {
                                isNumberError.value = true
                                subscriberManagementViewModel.isNumberErrorMessage = "请输入正确位数的证件号"
                                return@clickableNoInteraction
                            }


                            if (!isCheckedAgreement.value) {
                                context.toast("请先阅读并同意《实名须知》")
                                return@clickableNoInteraction
                            }

                            applicantBean.credentialsType = subscriberManagementViewModel.nowChooseCredentialsType
                            applicantBean.name = realName.value.trim()
                            applicantBean.credentialsNo = realCardNo.value.trim()
                            clickBtn.invoke(applicantBean)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    LegoText("确定", attribute = lego_design_label_01_500, color = Color.White)
                }

                Spacer(modifier = Modifier.height(lego_design_spacing_m))
            }

            LegoNormPicker(
                isExpanded = isShowDropdownMenu,
                leftData = items,
                rightData = null,
                confirmBlock = { leftPosition, _ ->
                    cardType.value = items[leftPosition]
                    isShowDropdownMenu.value = false
                })


            LaunchedEffect(cardType.value) {

                when (cardType.value) {
                    "身份证" -> {
                        subscriberManagementViewModel.nowChooseCredentialsType = CredentialsType.ID_CARD
                    }

                    "港澳居民来往内地通行证" -> {
                        subscriberManagementViewModel.nowChooseCredentialsType = CredentialsType.MTP_HK_MACAO
                    }

                    "护照" -> {
                        subscriberManagementViewModel.nowChooseCredentialsType = CredentialsType.PASSPORT
                    }

                    else -> {
                        subscriberManagementViewModel.nowChooseCredentialsType = CredentialsType.MTP_TW
                    }
                }
            }
        }
    }
}




