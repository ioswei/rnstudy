package com.sisyphe.mobile.provider

import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alibaba.android.arouter.facade.annotation.Route
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_background_brand_primary_6
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_02_500
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.MainApplication
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.provider.AlertDialogProvider
import com.sisyphe.toolkit.provider.AlertEntity

@Route(path = Glue.alertDialogGlue)
class AlertDialogProviderImpl : AlertDialogProvider {

    private var context: Context? = null

    override fun init(context: Context?) {
        this.context = context
    }

    override fun alert(alertEntity: AlertEntity, onNegativeClick: () -> Unit, onPositiveClick: () -> Unit) {
        val mContext = context
        if (mContext is MainApplication) {
            mContext.currentActivity?.let { topActivity ->
                if (topActivity is AppCompatActivity) {
                    AlertDialogFragment(alertEntity, onNegativeClick, onPositiveClick)
                        .show(topActivity.supportFragmentManager, "AlertDialogFragment")
                }
            }
        }
    }
}

class AlertDialogFragment(private val alertEntity: AlertEntity, private val onNegativeClick: () -> Unit, private val onPositiveClick: () -> Unit) : BaseDialogFragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return ComposeView(requireContext()).apply {
            setContent {
                AlertDialogComponent(
                    alertEntity = alertEntity,
                    onNegativeClick = {
                        dismiss()
                        onNegativeClick()
                    },
                    onPositiveClick = {
                        dismiss()
                        onPositiveClick()
                    }
                )
            }
        }
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }
}

@Composable
private fun AlertDialogComponent(modifier: Modifier = Modifier, alertEntity: AlertEntity, onNegativeClick: () -> Unit = {}, onPositiveClick: () -> Unit = {}) {
    var alertEntityFlow by remember { mutableStateOf(alertEntity) }

    Box(
        modifier = modifier
            .padding(horizontal = lego_design_spacing_xl)
            .fillMaxWidth()
            .aspectRatio(327f / 164f)
            .background(color = Color.White, shape = RoundedCornerShape(8.dp))
            .padding(lego_design_spacing_xl)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LegoText(
                text = alertEntityFlow.title,
                attribute = lego_design_title_02_500,
                color = lego_design_color_text_icon_black_1
            )

            LegoText(
                text = alertEntityFlow.message,
                attribute = lego_design_body_02_400,
                color = lego_design_color_text_icon_black_1,
                modifier = Modifier.padding(top = lego_design_spacing_xxs)
            )

            Row(
                modifier = Modifier
                    .padding(top = lego_design_spacing_xl)
                    .fillMaxWidth()
                    .height(40.dp),
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s)
            ) {
                if (alertEntityFlow.negativeButtonName.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .border(width = 1.dp, color = lego_design_color_line_gray_2, shape = RoundedCornerShape(4.dp))
                            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                onNegativeClick()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        LegoText(
                            text = alertEntityFlow.negativeButtonName,
                            attribute = lego_design_label_01_500,
                            color = lego_design_color_text_icon_black_1,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .background(color = lego_design_color_background_brand_primary_6, shape = RoundedCornerShape(4.dp))
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            onPositiveClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    LegoText(
                        text = alertEntityFlow.positiveButtonName,
                        attribute = lego_design_label_01_500,
                        color = lego_design_color_text_icon_white_1,
                    )
                }
            }
        }
    }

    SideEffect {
        alertEntityFlow = alertEntity
    }
}

@Preview
@Composable
private fun AlertDialogComponentPreview() {
    AlertDialogComponent(
        alertEntity = AlertEntity(
            title = "提示",
            message = "登录失效",
            positiveButtonName = "确定",
            negativeButtonName = "取消"
        ),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(327f / 164f)

    )
}