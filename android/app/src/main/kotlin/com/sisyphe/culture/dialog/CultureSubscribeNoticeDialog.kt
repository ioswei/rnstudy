package com.sisyphe.culture.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentManager
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_02_500
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.toolkit.roundPx
import kotlin.math.roundToInt

class CultureSubscribeNoticeDialog(private val hasPermission: Boolean) : BaseDialogFragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return ComposeView(requireContext()).apply {
            setContent {
                MainBodyComponent(hasPermission) {
                    dismiss()
                }
            }
        }
    }

    fun open(fm: FragmentManager) {
        show(fm, CultureSubscribeNoticeDialog::class.simpleName)
    }

    override fun getWidth(): Int {
        return screenWidth - 64.roundPx()
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }
}

@Composable
private fun MainBodyComponent(hasPermission: Boolean, clickListener: () -> Unit) {
    Column(
        modifier = Modifier
            .background(color = Color.White, shape = RoundedCornerShape(8.dp))
            .padding(lego_design_spacing_xl)
    ) {
        LegoText(
            text = "提醒设置成功",
            attribute = lego_design_title_02_500,
            color = Color.Black
        )

        if (hasPermission) {
            LegoText(
                text = "报名开始前会通过APP消息推送提醒您\n并为您添加系统日历提醒",
                attribute = lego_design_body_02_400,
                color = lego_design_color_text_icon_black_1,
                modifier = Modifier.padding(top = lego_design_spacing_xxs)
            )
        } else {
            LegoText(
                text = "报名开始前会通过APP消息推送提醒您",
                attribute = lego_design_body_02_400,
                color = lego_design_color_text_icon_black_1,
                modifier = Modifier.padding(top = lego_design_spacing_xxs)
            )
        }

        LegoText(
            text = "我知道了",
            attribute = lego_design_label_01_500,
            color = lego_design_color_text_icon_brand_primary,
            modifier = Modifier
                .padding(top = lego_design_spacing_xl)
                .align(Alignment.CenterHorizontally)
                .clickable {
                    clickListener()
                }
        )
    }
}

@Preview
@Composable
private fun CultureSubscribeNoticePreview() {
    MainBodyComponent(true) {

    }
}