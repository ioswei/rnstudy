package com.sisyphe.mobile.activity.shop_around.dialog

import android.os.Bundle
import android.os.CountDownTimer
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_background_brand_primary_6
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_xl
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundCloseAlertViewModel
import com.sisyphe.read.activities.dialog.LitUpDialog

/**
 * 关闭逛店模式
 */
class ShopAroundCloseAlert : BaseDialogFragment() {

    val shopAroundCloseAlertViewModel: ShopAroundCloseAlertViewModel by viewModels()
    private var countdownTimer: CountDownTimer? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        startCountdown()
        return ComposeView(requireContext()).apply {
            setContent {

                ShopAroundCloseAlertContent()
            }
        }
    }

    @Composable
    fun ShopAroundCloseAlertContent(shopAroundCloseAlertViewModel: ShopAroundCloseAlertViewModel = viewModel()) {
        val countTime = remember {
            shopAroundCloseAlertViewModel.countTime
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(start = 32.dp, end = 32.dp)
                    .background(color = Color.White, shape = RoundedCornerShape(8.dp))
                    .padding(lego_design_spacing_xl)
            ) {
                LegoText("您所在地附近暂时没有门店哦，", attribute = lego_design_label_02_400)
                LegoText("即将切换AI模式...", attribute = lego_design_label_02_400)

                Spacer(modifier = Modifier.height(lego_design_spacing_xl))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .background(
                            color = lego_design_color_background_brand_primary_6,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .clickableNoInteraction {
                            onclick?.click()
                            this@ShopAroundCloseAlert.dismiss()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    var alert = ""
                    if (countTime.value != 0L) {
                        alert = "(" + countTime.value + ")"
                    } else {
                        SideEffect {
                            onclick?.click()
                            this@ShopAroundCloseAlert.dismiss()
                        }
                    }
                    LegoText("我知道了$alert", attribute = lego_design_label_01_500, color = Color.White)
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
            instance = ShopAroundCloseAlert()
            instance!!.show(fm, LitUpDialog::class.simpleName)
            onclick = onClickListener
        }
    }

    private fun startCountdown() {
        countdownTimer = object : CountDownTimer(3000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                // 更新 UI 显示剩余时间
                shopAroundCloseAlertViewModel.countTime.value = (millisUntilFinished / 1000)
            }

            override fun onFinish() {
                // 倒计时结束时的操作
                shopAroundCloseAlertViewModel.countTime.value = 0
            }
        }.start()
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