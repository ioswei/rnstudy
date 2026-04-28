package com.sisyphe.mobile.activity.shop_around.dialog

import android.os.Bundle
import android.os.CountDownTimer
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentManager
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_background_brand_primary_6
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.modifier.clickableNoInteraction
import com.poseidon.Poseidon
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.read.activities.dialog.LitUpDialog
import com.sisyphe.toolkit.CommonConstant

/**
 * 关闭逛店模式
 */
class ShopAroundAutoIntoAlert : BaseDialogFragment() {

    private var countdownTimer: CountDownTimer? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return ComposeView(requireContext()).apply {
            setContent {
                ShopAroundCloseAlertContent()
            }
        }
    }

    @Composable
    fun ShopAroundCloseAlertContent() {

        Box(modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0x99000000)), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(start = 32.dp, end = 32.dp)
                    .background(color = Color.White, shape = RoundedCornerShape(8.dp))
                    .padding(lego_design_spacing_xl)
            ) {
                LegoText(
                    "识别你附近有西西弗门店",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_1
                )

                Spacer(modifier = Modifier.height(8.dp))

                LegoText(
                    " 已自动进入逛店模式",
                    attribute = lego_design_label_01_500,
                    color = lego_design_color_text_icon_black_1
                )

                Spacer(modifier = Modifier.height(8.dp))

                LegoText(
                    "* 可在通用设置中关闭「自动进入逛店模式」",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_4
                )

                Spacer(modifier = Modifier.height(lego_design_spacing_xl))

                Row {
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .weight(1f)
                            .border(
                                width = 0.5.dp, shape = RoundedCornerShape(4.dp),
                                color = lego_design_color_line_gray_2
                            )
                            .clickableNoInteraction {
                                this@ShopAroundAutoIntoAlert.dismiss()
                                Poseidon.putBoolean(CommonConstant.SpKey.IS_SHOW_AUTO_INTO_SHOP_AROUND_DETAIL_TIME_ALERT, false)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        LegoText("不再提醒", attribute = lego_design_label_01_500, color = lego_design_color_text_icon_black_1)
                    }

                    Spacer(modifier = Modifier.width(lego_design_spacing_s))


                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .background(
                                color = lego_design_color_background_brand_primary_6,
                                shape = RoundedCornerShape(4.dp)
                            )
                            .clickableNoInteraction {
                                onclick?.click()
                                this@ShopAroundAutoIntoAlert.dismiss()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        LegoText("我知道了", attribute = lego_design_label_01_500, color = Color.White)
                    }

                }


            }
        }
    }

    companion object {
        private var instance: BaseDialogFragment? = null
        var onclick: OnClickListener? = null
        fun showIfNotOpen(fm: FragmentManager, onClickListener: OnClickListener) {
            if (instance != null && instance!!.isVisible) {
                instance!!.dismiss()
            }
            instance = ShopAroundAutoIntoAlert()
            instance!!.show(fm, LitUpDialog::class.simpleName)
            onclick = onClickListener
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        // 取消倒计时以避免内存泄漏
        countdownTimer?.cancel()
        countdownTimer = null
    }


    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getCancelable(): Boolean {
        return false
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }

    override fun getAnimationRes(): Int {
        return 0
    }

    interface OnClickListener {
        fun click()
    }
}