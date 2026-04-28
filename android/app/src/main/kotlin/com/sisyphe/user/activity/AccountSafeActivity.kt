package com.sisyphe.user.activity

import android.graphics.Color
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.authorization.ThirdPartCode
import com.sisyphe.authorization.response.UserInfoResponse
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.RealNameAuthorizationEvent
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.login.event.LoginAgainEvent
import com.sisyphe.login.event.UpdateUserInfoEvent
import com.sisyphe.login.widget.LoginBindPhoneNotifyDialog
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.poseidon.Poseidon
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.toolkit.toast
import com.sisyphe.ui.ThirdPartEvent
import com.sisyphe.ui.ThirdPartUtils
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityAccountSafeBinding
import com.sisyphe.user.event.CloseHelperRouteActivityEvent
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import javax.inject.Inject

@AndroidEntryPoint
class AccountSafeActivity : AppCompatActivity(), View.OnClickListener {

    @Inject
    lateinit var userViewModel: UserViewModel

    private lateinit var binding: LibUserActivityAccountSafeBinding

    private var isBindWeChat = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityAccountSafeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        EventBus.getDefault().register(this)

        binding.libUserActivityAccountSafeTitle.apply {
            setTitleContent(contentStr = "账号安全", fontSize = 18f)
            setClickBlock {
                finish()
            }
        }
        setOnClickListener()

        updateUI()

        binding.libUserActivityAccountSafeTitle.layoutParams =
            (binding.libUserActivityAccountSafeTitle.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        checkRealNameAuthorizationStatus()
        binding.libUserAccountSafeRealNameAuthorizationContainer.setRepeatClickListener {
//            ARouter.getInstance().build(Router.ActivityScope.realNameAuthorizationActivity)
            ARouter.getInstance().build(Router.ActivityScope.realNameAuthorizationForCompose)
                .withBoolean(CommonConstant.BundleKey.REAL_NAME_AUTHORIZATION, Cache.userInfo?.realNameAuth ?: false)
                .navigation()
        }
    }

    private fun checkRealNameAuthorizationStatus() {
        if (true == Cache.userInfo?.realNameAuth) {
            binding.libUserAccountSafeRealNameAuthorizationStatus.text = String.format("%s", "已认证")
        } else {
            binding.libUserAccountSafeRealNameAuthorizationStatus.hint = String.format("%s", "未实名")
        }
    }

    override fun onResume() {
        super.onResume()
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isNotEmpty()) {
            binding.libUserActivityAccountSafeLayout.visibility = View.VISIBLE
        } else {
            binding.libUserActivityAccountSafeLayout.visibility = View.GONE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is ThirdPartEvent -> {
                when (event.code) {
                    CommonConstant.LoginErrorCode.BANDED_WX_ERROR -> {
                        // 该手机号已绑定其他微信账号
                        LoginBindPhoneNotifyDialog.show(context = this, desc = "该微信号已绑定其他账号")
                    }

                    "200" -> {
                        // 绑定微信成功
                        isBindWeChat = true
                        binding.tvWxName.text = "已绑定"
                        binding.tvWxName.setTextColor(Color.parseColor("#333333"))
                        Cache.userInfo?.hasThirdPart = true
                        if (Cache.userInfo?.thirdPartList == null) {
                            val thirdPartList = arrayListOf<UserInfoResponse.ThirdPartInfo>()
                            thirdPartList.add(UserInfoResponse.ThirdPartInfo(thirdPartCode = ThirdPartCode.WE_CHAT))
                            Cache.userInfo?.thirdPartList = thirdPartList
                        } else {
                            Cache.userInfo?.thirdPartList?.add(
                                UserInfoResponse.ThirdPartInfo(
                                    thirdPartCode = ThirdPartCode.WE_CHAT
                                )
                            )
                        }

                        Toast.makeText(this, "绑定成功", Toast.LENGTH_SHORT).show()
                    }

                    else -> {
                        Toast.makeText(this, event.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }

            is LoginAgainEvent -> {
                finish()
            }

            is UpdateUserInfoEvent -> {
                event.areaCode?.let { setPhoneAreaCode(it) }
                event.phoneNum?.let { Cache.userInfo?.phone = it }
                updateUI()
            }

            is CloseHelperRouteActivityEvent -> {
                onBackPressed()
            }

            is RealNameAuthorizationEvent -> {
                when (event.eventType) {
                    RealNameAuthorizationEvent.RealNameAuthorizationEventType.CREATE -> {
                        checkRealNameAuthorizationStatus()
                    }

                    RealNameAuthorizationEvent.RealNameAuthorizationEventType.UPDATE -> {

                    }

                    RealNameAuthorizationEvent.RealNameAuthorizationEventType.QUERY -> {

                    }

                    RealNameAuthorizationEvent.RealNameAuthorizationEventType.DELETE -> {
                        checkRealNameAuthorizationStatus()
                    }
                }
            }
        }
    }


    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.rl_update_pwd -> {
                ARouter.getInstance().build(Router.ActivityScope.MODIFY_PASSWORD_FOR_COMPOSE).navigation()
            }

            R.id.rl_update_phone ->
                ARouter.getInstance().build(Router.ActivityScope.checkOriginPhoneForCompose).navigation()

            R.id.rl_bind_weixin -> {
                if (!isBindWeChat) {
                    // 调用微信绑定
                    ThirdPartUtils.thirdPartBind { _, msg ->
                        toast(msg)
                    }
                } else {
                    showNormalDialog(contentStr = "是否确认解绑微信？", cancelStr = "取消", confirmStr = "解绑", mFragmentManager = supportFragmentManager) {
                        if (it) {
                            // 调用微信绑定git
                            ThirdPartUtils.thirdPartUnbind(
                                success = {
                                    isBindWeChat = false
                                    binding.tvWxName.text = "去绑定"
                                    binding.tvWxName.setTextColor(Color.parseColor("#C1C1C1"))
                                    Cache.userInfo?.hasThirdPart = false
                                    Cache.userInfo?.thirdPartList?.removeIf {
                                        it.thirdPartCode == ThirdPartCode.WE_CHAT
                                    }
                                    Toast.makeText(this, "解绑成功", Toast.LENGTH_SHORT).show()
                                },
                                failure = { _, msg ->
                                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                                })
                        }
                    }
                }
            }

            R.id.rl_logout_account -> {
                //跳转注销（账号）
                val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")
                if (token.isNotEmpty()) {
                    userViewModel.requestLogoutStatus().observe(this) {
                        val response = it.response
                        //申请状态(1-等待处理中;2-通过;3-不通过;4-撤回;),可用值:WAIT_PROCESS,PASS,NOT_PASS,CANCEL
                        when (response?.data?.applyStatus) {
                            "WAIT_PROCESS" -> {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.logoutAccount2Successfully)
                                    .navigation()
                            }

                            "PASS" -> {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.logoutAccount2Successfully)
                                    .withBoolean(
                                        CommonConstant.BundleKey.IS_LOGOUTED,
                                        true
                                    )
                                    .navigation()
                            }

                            "NOT_PASS" -> {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.logoutAccount2Assets)
                                    .withBoolean(
                                        CommonConstant.BundleKey.IS_REJECTED,
                                        true
                                    )
                                    .navigation()
                            }

                            "CANCEL" -> {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.logoutAccount2Assets)
                                    .navigation()
                            }

                            else -> {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.logoutAccount2Assets)
                                    .navigation()
                            }
                        }
                    }
                } else {
                    LoginJumpUtils.oneKeyLogin(this)
                }
            }

            else -> Unit
        }
    }

    fun setOnClickListener() {
        binding.rlUpdatePwd.setRepeatClickListener(this)
        binding.rlUpdatePhone.setRepeatClickListener(this)
        binding.rlBindWeixin.setRepeatClickListener(this)
        binding.rlLogoutAccount.setRepeatClickListener(this)
    }

    private fun updateUI() {
        val userInfo = Cache.userInfo
        val phoneNum = userInfo?.phone
        val areaCodeVal = userInfo?.phoneAreaCode?.alias
        var isPassword = userInfo?.hasPassword
        if (isPassword == null) {
            isPassword = false
        }

        isBindWeChat = userInfo?.hasThirdPart ?: false

        // 设置密码状态（未设置/已设置）
        if (isPassword) {
            binding.tvPwdState.text = "已设置"
            binding.tvPwdState.setTextColor(Color.parseColor("#333333"))
            binding.rlUpdatePwd.visibility = View.VISIBLE
        } else {
            binding.tvPwdState.text = "未设置"
            binding.tvPwdState.setTextColor(Color.parseColor("#C1C1C1"))
            binding.rlUpdatePwd.visibility = View.GONE
        }
        //设置区号
        if (phoneNum != null && "" != phoneNum) {
            binding.tvPhoneState.text = String.format("%s %s", areaCodeVal, dealPhone2AddStar(StringBuilder(phoneNum)))
        }
        // 微信绑定状态
        binding.ivWxAvatar.visibility = View.GONE
        if (isBindWeChat) {
            binding.tvWxName.text = "已绑定"
            binding.tvWxName.setTextColor(Color.parseColor("#333333"))
        } else {
            binding.tvWxName.text = "去绑定"
            binding.tvWxName.setTextColor(Color.parseColor("#C1C1C1"))
        }
    }

    /**
     * 处理手机号隐私（星号代替中间4位数）
     */
    private fun dealPhone2AddStar(phoneNum: java.lang.StringBuilder): String {
        if (TextUtils.isEmpty(phoneNum)) {
            return ""
        }
        val len = phoneNum.length
        if (len > 4) {
            val bigDecimal = BigDecimal(len)
            val divisor = BigDecimal(4)
            // 使用四舍五入模式，保留两位小数，注意模式HALF_UP
            val mc = MathContext(0, RoundingMode.HALF_UP)
            val startIndex = bigDecimal.divide(divisor, mc).toDouble().toInt() + 1
            val endIndex = startIndex + 4
            phoneNum.replace(startIndex, endIndex, "****")
        }
        return phoneNum.toString()
    }

    /**
     * 设置手机区号
     */
    private fun setPhoneAreaCode(areaCode: String) {
        when (areaCode) {
            PhoneAreaCode.MAINLAND.alias -> {
                Cache.userInfo?.phoneAreaCode = PhoneAreaCode.MAINLAND
            }

            PhoneAreaCode.HK.alias -> {
                Cache.userInfo?.phoneAreaCode = PhoneAreaCode.HK
            }

            PhoneAreaCode.MACAO.alias -> {
                Cache.userInfo?.phoneAreaCode = PhoneAreaCode.MACAO
            }

            PhoneAreaCode.TAIWAN.alias -> {
                Cache.userInfo?.phoneAreaCode = PhoneAreaCode.TAIWAN
            }
        }
    }
}