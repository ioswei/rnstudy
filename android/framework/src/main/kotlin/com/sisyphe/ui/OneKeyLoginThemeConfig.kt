package com.sisyphe.ui

import android.content.Context
import android.content.res.Resources
import android.graphics.Color
import android.graphics.Typeface
import android.util.TypedValue
import android.widget.RelativeLayout
import androidx.compose.ui.unit.dp
import com.geetest.onelogin.OneLoginHelper
import com.geetest.onelogin.config.AuthRegisterViewConfig
import com.geetest.onelogin.config.OneLoginThemeConfig
import com.geetest.onelogin.config.ProtocolShakeStyle
import com.geetest.onelogin.config.UserInterfaceStyle
import com.sisyphe.authorization.api.IThirdPartApi
import com.sisyphe.authorization.impl.ThirdPartApiImpl
import com.sisyphe.framework.R
import com.sisyphe.toolkit.toast
import com.sisyphe.ui.util.get25VipProtocol
import com.sisyphe.ui.util.getUserPrivacy
import com.sisyphe.ui.util.getUserProtocol
import kotlin.math.roundToInt

object OneKeyLoginThemeConfig : OneKeyThemeConfig, IThirdPartApi by ThirdPartApiImpl() {

    private val screenHeight = Resources.getSystem().displayMetrics.heightPixels

    private fun Int.px() =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_PX, this.toFloat(), Resources.getSystem().displayMetrics).roundToInt()

    override fun config(context: Context, block: () -> Unit): OneLoginThemeConfig {
        OneLoginHelper.with().addOneLoginRegisterViewConfig(
            "${R.layout.lib_authorization_layout_one_key_custom_view}",
            AuthRegisterViewConfig.Builder()
                .setRootViewId(AuthRegisterViewConfig.RootViewId.ROOT_VIEW_ID_BODY)
                .setView(OneKeyLoginCustomView(context).apply {
                    layoutParams = RelativeLayout.LayoutParams(
                        RelativeLayout.LayoutParams.MATCH_PARENT,
                        RelativeLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setMargins(0, (screenHeight / 1.2f).roundToInt(), 0, 0)
                    }
                })
                .setCustomInterface {
                    if (OneLoginHelper.with().isPrivacyChecked) {
                        block.invoke()
                    } else {
                        context.toast("请阅读并同意服务条款")
                    }
                }
                .build()
        )

        val builder = OneLoginThemeConfig.Builder().apply {
            /* 设置状态栏 */
            setStatusBar(Color.TRANSPARENT, UserInterfaceStyle.LIGHT, true)

            /* 设置导航栏 */
            setAuthNavLayout(Color.WHITE, 64, true, false)
            setAuthNavTextView("", Color.BLACK, 17, false, "服务条款", Color.BLACK, 17)
            setAuthNavReturnImgView("${R.drawable.lib_framework_scan_ico_close}", 20, 20, false, 16)

            /* 设置Logo */
            setLogoImgView("${R.drawable.lib_authorization_ic_sisyphe_logo}", 327.px(), 200.px(), false, 60.px(), 0, 0)

            /* 设置手机号码 */
            setNumberView(Color.BLACK, 30.px(), 264.px(), 0, 0)
            setNumberViewTypeface(Typeface.DEFAULT_BOLD)

            /* 设置隐私协议 */
            setPrivacyCheckBox(
                "${R.drawable.lib_authorization_ic_check_box_default}",
                "${R.drawable.lib_authorization_ic_check_box_checked}",
                false,
                10,
                10,
                0,
                4
            )
            setPrivacyClauseTextStrings(
                "我已阅读并同意", "", "", "",
                "和", "用户协议", context.getUserProtocol(), "",
                "", "会员章程", context.get25VipProtocol(), "",
                "以及", "隐私政策", context.getUserPrivacy(), "",
            )
            setPrivacyClauseView(Color.parseColor("#999999"), Color.parseColor("#046626"), 12)
            setPrivacyLayout(327.px(), 314.px(), 0, 0, true)
            setPrivacyLineSpacing(1f, 1.2f)
            setPrivacyAddFrenchQuotes(true)
            setProtocolShakeStyle(ProtocolShakeStyle.SHAKE_HORIZONTAL)
            setPrivacyUnCheckedToastText(false, "")

            /* 设置一键登录按钮 */
            setLogBtnLayout(
                "${R.drawable.lib_authorization_ic_one_key_login_btn_bg}",
                "${R.drawable.lib_authorization_ic_one_key_login_btn_bg}",
                327.px(),
                48.px(),
                374.px(),
                0,
                0
            )
            setLogBtnTextView("本机号码一键登录/注册", Color.WHITE, 16.px())

            /* 设置切换其他登录方式按钮 */
            setSwitchViewLayout("${android.R.color.transparent}", 335, 22.px())
            setSwitchView("其他登录方式", Color.parseColor("#999999"), 14.px(), false, 438.px(), 0, 0)

//            /* 设置运营商提示 */
//            setSloganView(Color.parseColor("#FF333333"), 12.px(), 0, 24.px(), 0)
        }
        return builder.build()
    }
}