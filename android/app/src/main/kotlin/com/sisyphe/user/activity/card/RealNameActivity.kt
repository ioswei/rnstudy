package com.sisyphe.user.activity.card

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.UserViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils

import com.sisyphe.framework.dialog.RealNameAuthorizationDialog
import com.sisyphe.framework.event.RealNameAuthorizationEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.databinding.LibUserActivityRealNameBinding
import com.sisyphe.user.fragment.ValueCardFirstDialogFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@Route(path = Router.ActivityScope.realNameForRn)
class RealNameActivity : AppCompatActivity() {
    private val userViewModel: UserViewModel by viewModels()
    lateinit var binding: LibUserActivityRealNameBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()
        binding = LibUserActivityRealNameBinding.inflate(layoutInflater)
        setContentView(binding.root)
        showMirrorDialog()
    }

    fun showMirrorDialog() {
        jumpMyCardPackages()
    }

    /**
     * 跳转我的卡包
     */
    private fun jumpMyCardPackages() {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isEmpty()) {
            LoginJumpUtils.oneKeyLogin(this)
        } else {
            allowJumpValueCard()
        }
    }


    /**
     * 判断是否允许跳转储值卡
     */
    private fun allowJumpValueCard() {
        userViewModel.getValueCardRecordInfo().observeForever {
            if (it.errorResponse?.errorType == 401 || it.errorResponse?.errorType == 403) {
                //不处理
                toast(it.errorResponse?.errorMessage ?: "登录失效，请重新登录")
                finish()
            } else if (it.response == null) {
                val isAllow = Poseidon.getBoolean(CommonConstant.SpKey.IS_VALUE_CARD_ALLOW)
                if (isAllow) {
                    valueCardAuthorization()
                } else {
                    dealValueCardAgreementDialog()
                }
            } else {
                if (it.response?.data == false) {
                    dealValueCardAgreementDialog()
                } else {
                    valueCardAuthorization()
                }
            }
        }
    }


    private fun dealValueCardAgreementDialog() {
        showValueCardDialog()
    }

    private fun showValueCardDialog() {
        val dialog = ValueCardFirstDialogFragment.instance()
        dialog.show(supportFragmentManager, object : ValueCardFirstDialogFragment.OnDialogListener {
            override fun onSure() {
                userViewModel.getValueCardReport().observe(this@RealNameActivity) {
                    it.response?.let {
                        Poseidon.putBoolean(CommonConstant.SpKey.IS_VALUE_CARD_ALLOW, true)
                    }
                }
                valueCardAuthorization()
            }

            override fun onCancel() {
                finish()
            }

        })
    }


    /***
     * 储值卡实名认证
     */
    private fun valueCardAuthorization() {
        if (!Poseidon.getBoolean(CommonConstant.SpKey.SYSTEM_IS_ENABLEREALNAMEAUTHN)) {
            jumpValueCard()
            return
        }

        if (Cache.userInfo?.realNameAuth == true) {
            jumpValueCard()
        } else {
            //当前页面处于前台是才能调用
            RealNameAuthorizationDialog(
                RealNameAuthorizationDialog.RealNameAuthorizationShowType.CREATE,
                block = {
                    if (it == RealNameAuthorizationEvent.RealNameAuthorizationEventType.CREATE) {
                        valueCardAuthorization()
                    }
                },
                dissmissBlock = {
                    finish()
                }
            ).open(supportFragmentManager)
        }
    }


    /**
     * 跳转储值卡
     */
    private fun jumpValueCard() {
        userViewModel.getValueCardSwitch().observeForever {
            ARouter.getInstance().build(Router.ActivityScope.cardPackages).withFlags(1).withBoolean(CommonConstant.BundleKey.SWITCH_SHOW, it.response?.data == true).navigation()
            finish()
        }
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(0, 0)
    }

}