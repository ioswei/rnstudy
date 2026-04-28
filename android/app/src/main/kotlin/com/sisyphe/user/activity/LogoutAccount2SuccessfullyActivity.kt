package com.sisyphe.user.activity

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.google.android.material.button.MaterialButton
import com.poseidon.Poseidon
import com.sisyphe.authorization.Authorization
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.ClearSearchHistoryEvent
import com.sisyphe.framework.event.MainSwitchTabEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.user.request.LogoutAccount2RevokeRequest
import com.sisyphe.login.event.LoginAgainEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityLogoutAccountSuccessfullyBinding
import com.sisyphe.user.event.CloseApplyLogoutEvent
import com.sisyphe.user.event.CloseHelperRouteActivityEvent
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@Route(path = Router.ActivityScope.logoutAccount2Successfully, name = "注销账号成功页面")
@AndroidEntryPoint
class LogoutAccount2SuccessfullyActivity : AppCompatActivity() {
    //是否已经注销该账号
    @Autowired(name = CommonConstant.BundleKey.IS_LOGOUTED)
    @JvmField
    var isLogouted: Boolean = false

    @Inject
    lateinit var userViewModel: UserViewModel

    lateinit var mainBinding: LibUserActivityLogoutAccountSuccessfullyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibUserActivityLogoutAccountSuccessfullyBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        setStatusBarColor(R.color.lib_framework_transparent)
        statusBarLightModeFullScreen()
        ARouter.getInstance().inject(this)

        if (isLogouted) {
            logouted2AccountDialog()
        }

        setOnClickListener()
        loginOut()
    }

    private fun loginOut() {
        Poseidon.putString(CommonConstant.SpKey.ORDER_SEARCH_HISTORY, "")
        EventBus.getDefault().post(ClearSearchHistoryEvent())
        Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, "")
        Cache.userInfo = null
    }

    private fun setOnClickListener() {
        mainBinding.libUserActivityLogoutAccountSuccessfullyTitleBarBack.setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.MAIN_ACTIVITY)
                .navigation()
        }
        mainBinding.libUserActivityLogoutAccountSuccessfullyRevoke.setRepeatClickListener {
            /*
            userViewModel.cancelApplyLogout().observe(this) {
                val response = it.response
                if (null != response) {
                    cancelApplyLogoutSuccess(response)
                } else {
                    toast(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                }
            }
             */
            val xxfAppId = Authorization.appId
            userViewModel.requestLogoutRevoke(
                LogoutAccount2RevokeRequest(
                    reason = "",
                    xxfAppId = xxfAppId
                )
            ).observe(this) {
                val response = it.response
                if (null != response) {
                    revoke2AccountDialog()
                } else {
                    toast(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                }
            }
        }
    }

    /*
    private fun cancelApplyLogoutSuccess(response: CancelApplyLogoutResponse) {
        if (2 != response.data.auditStatus) {
            revoke2AccountDialog()
        } else {
            logouted2AccountDialog()
        }
    }
     */

    /**
     * 已注销弹窗
     */
    private fun logouted2AccountDialog() {
        SisypheFragmentDialog<Unit>(
            layoutRes = R.layout.lib_user_dialog_apply_logout_confirm,
            isCanceledOnTouchOutside = false
        ) { _, view, _ ->
            view.findViewById<TextView?>(R.id.lib_user_dialog_apply_logout_confirm_title)?.text =
                "账号已被系统注销"
            view.findViewById<TextView?>(R.id.lib_user_dialog_apply_logout_confirm_description)?.visibility =
                View.GONE
            view.findViewById<MaterialButton?>(R.id.lib_user_dialog_apply_logout_confirm_button)
                ?.apply {
                    text = "关闭"
                    setOnClickListener {
                        onBackPressed()
                        EventBus.getDefault().post(CloseHelperRouteActivityEvent(true))
                        EventBus.getDefault().post(LoginAgainEvent())
                    }
                }
        }.open(supportFragmentManager)
    }

    /**
     * 撤销弹窗
     */
    private fun revoke2AccountDialog() {
        SisypheFragmentDialog<Unit>(
            layoutRes = R.layout.lib_user_dialog_apply_logout_confirm,
            isCanceledOnTouchOutside = false
        ) { _, view, _ ->
            view.findViewById<ConstraintLayout?>(R.id.lib_user_dialog_apply_logout_confirm_root_view)
            view.findViewById<TextView?>(R.id.lib_user_dialog_apply_logout_confirm_title)?.text =
                "撤销成功"
            view.findViewById<TextView?>(R.id.lib_user_dialog_apply_logout_confirm_description)?.text =
                "系统已为你撤销账号注销申请"
            view.findViewById<MaterialButton?>(R.id.lib_user_dialog_apply_logout_confirm_button)
                ?.apply {
                    text = "返回首页"
                    setOnClickListener {
                        onBackPressed()
                        EventBus.getDefault().post(CloseHelperRouteActivityEvent(true))

                        ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY).navigation()
                        EventBus.getDefault().post(MainSwitchTabEvent(0))
                    }
                }
        }.open(supportFragmentManager)
    }

    override fun onBackPressed() {
//        EventBus.getDefault().post(CloseApplyLogoutEvent(true))
        ARouter.getInstance()
            .build(Router.ActivityScope.MAIN_ACTIVITY)
            .navigation()
        super.onBackPressed()
    }
}