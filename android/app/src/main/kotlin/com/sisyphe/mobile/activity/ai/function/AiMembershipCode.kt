package com.sisyphe.mobile.activity.ai.function

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.basic.pxToDp
import com.lego.design.lego_design_color_line_brand_primary
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.sisyphe.framework.Cache
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel


/**
 * 用户会员码
 */
@Composable
fun AiMembershipCode(
    aiMessageDataItem: AiMessageData,
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel()
) {
    val isChecked = remember { aiIntentViewModel.isShowMemberShipCode }
    aiMessageViewModel.getDynamicQRCodeForComposeTag.observeAsState()
    val membershipCodeContainerHeight = remember { aiIntentViewModel.membershipCodeContainerHeight }


    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(membershipCodeContainerHeight.value.pxToDp() + 20.dp),

        ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.7682f),
        ) {

            val remoteUserCode = aiMessageDataItem.membershipCode.value

            Image(
                painter = painterResource(R.drawable.ic_ai_membership_bg),
                "会员码背景",
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged {
                        aiIntentViewModel.membershipCodeContainerHeight.value = it.height
                    },
                contentScale = ContentScale.FillBounds
            )

            Column {

                AiMembershipCodeHead(remoteUserCode.rightsPackagesName)

                var columnWidth by remember { mutableStateOf(0) }

                if (isChecked.value) {
                    remoteUserCode.userCode.value.let {
                        if (it.isNotBlank()) {
                            //二维码
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .onGloballyPositioned { layoutCoordinates ->
                                        val size: IntSize = layoutCoordinates.size
                                        columnWidth = size.width
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                val qrBitmap =
                                    QRCodeCreate.createQRCode(it, 230, 230, 0, "#000000", false)
                                val painter = BitmapPainter(qrBitmap.asImageBitmap())

                                Image(
                                    painter = painter, "二维码",
                                    modifier = Modifier
                                        .padding(
                                            top = lego_design_spacing_m
                                        )
                                        .width(180.dp)
                                        .height(180.dp)
                                        .fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(lego_design_spacing_m))

                                val landscapeQrBitmap = QRCodeCreate.createBarCode(it)
                                val landscapePainter =
                                    BitmapPainter(landscapeQrBitmap.asImageBitmap())
                                Image(
                                    painter = landscapePainter, "横向二维码",
                                    modifier = Modifier
                                        .padding(start = 43.dp, end = 43.dp)
                                        .fillMaxWidth()
                                )

                                LegoText(
                                    it, attribute = lego_design_label_03_400, color = Color.Black,
                                )


                                Spacer(modifier = Modifier.height(38.dp))
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp)) {
                        Image(
                            painter = painterResource(R.mipmap.ai_membership_bg),
                            "",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.03f)
                        )
                    }
                }
            }
        }


        LaunchedEffect(isChecked.value) {
            if (isChecked.value) {
                aiMessageViewModel.getDynamicQRCodeForCompose(aiMessageDataItem.itemIndex.toString())
            }
        }

        //按住显示二维码
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            AiMembershipCodeBtn(isChecked)
        }

    }
}


/**
 * 按住显示二维码
 */
@Composable
fun AiMembershipCodeBtn(isChecked: MutableState<Boolean>) {

    Box(
        modifier = Modifier
            .width(130.dp)
            .height(40.dp)
            .background(Color(0xffF5F5F5), shape = RoundedCornerShape(20.dp))
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isChecked.value) {
                        Color(0xffAC834E)
                    } else {
                        Color(0xffD4A462)
                    },
                    shape = RoundedCornerShape(16.dp)
                )
                .pointerInput(Unit) {
                    detectTapGestures(onPress = {
                        isChecked.value = true
                        tryAwaitRelease()
                        isChecked.value = false
                    })
                },


            contentAlignment = Alignment.Center
        ) {
            LegoText(
                if (isChecked.value) {
                    "松开隐藏会员码"
                } else {
                    "按住显示会员码"
                },
                attribute = lego_design_label_02_500,
                color = Color.White
            )
        }
    }
}

@Composable
fun AiMembershipCodeHead(userName: String?) {
    Box(
        modifier = Modifier
            .height(84.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {

        val resource = R.drawable.lib_framework_man

        LegoImage(
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(64.dp)
                .height(64.dp)
                .clip(CircleShape),
            model = Cache.userInfo?.avatarUrl ?: "",
            placeholder = painterResource(
                id = resource
            ),

            error = painterResource(
                id = resource
            ),
        )

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)

                .border(
                    1.dp,
                    color = lego_design_color_line_brand_primary,
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .width(64.dp)
                .height(18.dp)
                .background(
                    color = lego_design_color_line_brand_primary,
                    shape = RoundedCornerShape(2.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            LegoText(
                if (userName?.isNotBlank() == true) {
                    userName
                } else {
                    "西西弗书友"
                },
                attribute = lego_design_label_05_400,
                color = Color.White
            )
        }
    }
}







