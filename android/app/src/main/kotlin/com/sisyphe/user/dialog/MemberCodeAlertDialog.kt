package com.sisyphe.user.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_background_gray_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_title_04_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.NewUserAwardDialog
import com.sisyphe.framework.click.click
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.UserDynamicQRCodeResponse
import com.sisyphe.login.LoginRouter
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogMemberCodeAlertBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.ui.util.get25VipProtocol

/**
 * 会员码权益弹窗
 */
class MemberCodeAlertDialog : BaseDialogFragment() {

    private var binding: LibUserDialogMemberCodeAlertBinding? = null
    private var bean: UserDynamicQRCodeResponse.DataBean? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibUserDialogMemberCodeAlertBinding.inflate(inflater, container, false)
        binding?.libUserDialogMemberCodeAlertCompose?.setContent {
            AlertDialogContent()
        }
        binding?.libUserDialogMemberCodeAlertClose?.click {
            dismiss()
        }
        return binding?.root
    }

    @Preview
    @Composable
    fun AlertDialogContent() {
        val gradientBrush = Brush.verticalGradient(
            colors = listOf(Color(0xffEFDBCD), lego_design_color_background_gray_1),
            startY = 0f, // 渐变起点
            endY = Float.POSITIVE_INFINITY // 渐变终点
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding()
                .background(
                    gradientBrush,
                    shape = RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.TopEnd
        ) {

            Image(
                painter = painterResource(R.drawable.lib_user_dialog_member_code_alert_masonry),
                "",
                modifier = Modifier
                    .width(127.dp)
                    .height(110.dp)
            )

            Column(
                modifier = Modifier.padding(lego_design_spacing_m),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                //会员权益
                AlertDialogContentItem(
                    "会员权益",
                    bean?.visibleDescription ?: ""
                )

                Spacer(modifier = Modifier.height(lego_design_spacing_s))

                val startTime = bean?.effectiveStartTime ?: ""
                val endTime = bean?.effectiveEndTime ?: ""
                //有效期
                AlertDialogContentItem("有效期", String.format("%s~%s", startTime, endTime))

                Spacer(modifier = Modifier.height(lego_design_spacing_s))

                //会员协议
                LegoText(
                    "查看《会员章程》",
                    color = lego_design_color_text_icon_black_4,
                    attribute = lego_design_label_02_400,
                    modifier = Modifier.clickableNoInteraction {
                        //查看会员章程
                        ARouter.getInstance().build(LoginRouter.agreement)
                            .withString(CommonConstant.BundleKey.TITLE, "会员章程")
                            .withString(CommonConstant.BundleKey.TURN_URL, activity?.get25VipProtocol())
                            .navigation()
                    }
                )
            }
        }
    }

    @Composable
    fun AlertDialogContentItem(title: String, content: String) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xB3FFFFFF), shape = RoundedCornerShape(8.dp)
                )
                .padding(
                    start = lego_design_spacing_s,
                    end = lego_design_spacing_s,
                    top = lego_design_spacing_xs,
                    bottom = lego_design_spacing_xs
                )
        ) {
            Box(
                modifier = Modifier.height(20.dp),
                contentAlignment = Alignment.BottomStart
            ) {

                Image(painter = painterResource(R.drawable.lib_user_dialog_member_code_alert_title_bg), "")

                LegoText(title, attribute = lego_design_title_04_500)
            }

            LegoText(content, attribute = lego_design_body_02_400)

        }
    }


    fun open(fm: FragmentManager, bean: UserDynamicQRCodeResponse.DataBean? = null) {
        this.bean = bean
        show(fm, NewUserAwardDialog::class.simpleName)
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }


}