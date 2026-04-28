package com.sisyphe.user.activity

import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.viewModel.UserViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.statusBarHeight
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.click
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.LoginUserSuccessEvent
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.gaea.pojo.response.UserDynamicQRCodeResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityUserMemberCodeBinding
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.user.dialog.MemberCodeAlertDialog
import com.sisyphe.user.util.UserCodeCache
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.Timer
import java.util.TimerTask

@Route(path = Router.ActivityScope.userCode, name = "会员码")
@AndroidEntryPoint
class UserMemberCodeActivity : AppCompatActivity() {

    private lateinit var mainBinding: LibUserActivityUserMemberCodeBinding

    private val userViewModel: UserViewModel by viewModels()

    private var mainDispatchers = Dispatchers.Main

    /**
     * 每次刷新1分钟后，需要重新拉取一次最新的动态码并刷新二维码
     */
    private val intervalTime = 1000 * 60 * 1L

    private var timer = Timer()

    private fun initTimerTask(): TimerTask {
        val timerTask = object : TimerTask() {
            override fun run() {
                lifecycleScope.launch(mainDispatchers) {
                    requestDynamicQRCode()
                }
            }
        }
        return timerTask
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        EventBus.getDefault().register(this)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        val lp = window.attributes
        lp.screenBrightness = 0.8f
        window.setAttributes(lp)
        super.onCreate(savedInstanceState)
        mainBinding = LibUserActivityUserMemberCodeBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        systemBarAppearance {
            systemWindowFits(true)
            statusBarColor(Color.TRANSPARENT)
            navigationBarColor(Color.TRANSPARENT)
            statusBarIconAppearance(SystemBarIconAppearance.WHITE)
        }

        LoginJumpUtils.isLoginJump(this) {
            UserCodeCache.getUserCodeCacheData()?.let {
                updateDynamicQRCode(
                    packagesName = it.packagesName,
                    dynamicQrcode = it.dynamicQrcode,
                    memberType = it.type
                )
                if (it.packagesName.isNullOrEmpty()) {
                    mainBinding.libUserMemberUserTypeLayout.visibility = View.INVISIBLE
                } else {
                    mainBinding.libUserMemberUserTypeLayout.visibility = View.VISIBLE
                }
            }
            refreshDynamicQRCode()
        }

        bindView()
        mainBinding.libUserMemberCodeTitle.layoutParams =
            (mainBinding.libUserMemberCodeTitle.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is LoginUserSuccessEvent -> {
                refreshDynamicQRCode()
            }
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        timer.cancel()
        super.onDestroy()
    }


    private fun bindView() {
        mainBinding.libUserMemberCodeTitleBack.setOnClickListener { finish() }

        mainBinding.libUserMemberCodeNumberRefreshLayout.setRepeatClickListener {
            refreshDynamicQRCode()
        }
    }

    private fun refreshDynamicQRCode() {
        timer.cancel()
        timer = Timer()
        timer.schedule(initTimerTask(), 0, intervalTime)
    }

    /**
     * 获取用户动态码
     */
    private fun requestDynamicQRCode() {
        loadingRefresh()
        userViewModel.getDynamicQRCode().observe(this) {
            if (null != it.response) {
                val bean: UserDynamicQRCodeResponse.DataBean? = it.response?.data
                val packagesName = bean?.rightsPackagesName
                val dynamicQrcode = bean?.userCode
                val type = bean?.type

                if (type == 4) {
                    mainBinding.libUserMemberUserTypeBg.setImageResource(R.drawable.member_code_bg_orange)
                } else {
                    mainBinding.libUserMemberUserTypeBg.setImageResource(R.drawable.member_code_bg_green)
                }

                UserCodeCache.updateUserCodeCacheData(
                    packagesName = packagesName,
                    dynamicQrcode = dynamicQrcode,
                    type = type
                )

                updateDynamicQRCode(
                    packagesName = packagesName,
                    dynamicQrcode = dynamicQrcode,
                    memberType = type,
                    bean
                )
                if (packagesName.isNullOrEmpty()) {
                    mainBinding.libUserMemberUserTypeLayout.visibility = View.INVISIBLE
                } else {
                    mainBinding.libUserMemberUserTypeLayout.visibility = View.VISIBLE
                }
            } else {
                mainBinding.libUserMemberCodeNumber.visibility = View.INVISIBLE
                mainBinding.libUserMemberUserTypeLayout.visibility = View.INVISIBLE
            }
            mainBinding.libUserMemberCodeNumberRefreshProgress.clearAnimation()
        }
    }

    /**
     * 刷新动画
     */
    private fun loadingRefresh() {
        mainBinding.libUserMemberCodeNumberRefreshProgress.startAnimation(
            AnimationUtils.loadAnimation(
                this,
                R.anim.lib_user_anim_progress_rotate
            )
        )
    }

    /**
     * 更新动态二维码
     */
    private fun updateDynamicQRCode(
        packagesName: String?,
        dynamicQrcode: String?,
        memberType: Int? = 2,
        bean: UserDynamicQRCodeResponse.DataBean? = null
    ) {
        // 西西弗类型
        if (packagesName == "") {
            mainBinding.libUserMemberCodeType.visibility = View.GONE
        } else {
            mainBinding.libUserMemberCodeType.text = packagesName
        }
        when (memberType) {
            //西西弗会员
            1 -> {
                mainBinding.libUserMemberCodeArrow.visibility = View.GONE
                mainBinding.libUserMemberCodeTypeImage.visibility = View.VISIBLE
                mainBinding.libUserMemberCodeTypeImage.setImageResource(R.drawable.lib_user_activity_user_member_code_vip)
                mainBinding.libUserMemberCodeType.compoundDrawablePadding = 5f.roundPx()
                mainBinding.libUserMemberCodeType.setTextColor(Color.parseColor("#D7A462"))
                mainBinding.libUserMemberCodeType.click {
                }
            }

            //西西弗书友
            2 -> {
                mainBinding.libUserMemberCodeArrow.visibility = View.GONE
                mainBinding.libUserMemberCodeTypeImage.visibility = View.VISIBLE
                mainBinding.libUserMemberCodeTypeImage.setImageResource(R.drawable.lib_user_activity_user_member_code_friend)
                mainBinding.libUserMemberCodeType.compoundDrawablePadding = 5f.roundPx()
                mainBinding.libUserMemberCodeType.setTextColor(Color.parseColor("#046626"))
                mainBinding.libUserMemberCodeType.click {
                }
            }

            //员工会员
            3 -> {
                mainBinding.libUserMemberCodeArrow.visibility = View.GONE
                mainBinding.libUserMemberCodeTypeImage.visibility = View.VISIBLE
                mainBinding.libUserMemberCodeTypeImage.setImageResource(R.drawable.lib_user_activity_user_member_code_staff)
                mainBinding.libUserMemberCodeType.compoundDrawablePadding = 5f.roundPx()
                mainBinding.libUserMemberCodeType.setTextColor(Color.parseColor("#046626"))
                mainBinding.libUserMemberCodeType.click {
                }
            }

            //25会员
            4 -> {
                mainBinding.libUserMemberCodeTypeImage.visibility = View.VISIBLE
                mainBinding.libUserMemberCodeTypeImage.setImageResource(R.drawable.lib_user_activity_user_member_code_25vip)
                mainBinding.libUserMemberCodeArrow.visibility = View.VISIBLE
                mainBinding.libUserMemberCodeType.compoundDrawablePadding = 5f.roundPx()
                mainBinding.libUserMemberCodeType.setTextColor(Color.parseColor("#564227"))
                bean?.let {
                    if (it.displayValidityPeriod && it.remainingDays >= 0) {
                        mainBinding.libUserMemberCodeExpirationTime.visibility = View.VISIBLE
                        when (val days = it.remainingDays) {
                            in 1..15 -> {
                                mainBinding.libUserMemberCodeExpirationTime.text = String.format("%s 天后到期", days)
                            }

                            0 -> {
                                mainBinding.libUserMemberCodeExpirationTime.text = "今天到期"
                            }

                            else -> {
                                mainBinding.libUserMemberCodeExpirationTime.text = String.format("%s 到期", it.effectiveEndTime)
                            }
                        }
                    }
                }

                mainBinding.libUserMemberCodeType.click {
                    MemberCodeAlertDialog().open(supportFragmentManager, bean)
                }
                mainBinding.libUserMemberCodeArrow.click {
                    MemberCodeAlertDialog().open(supportFragmentManager, bean)
                }
            }
        }
        dynamicQrcode?.let { dealLowResolution(it) }
    }

    /**
     * 处理显示qr文案
     */
    private fun dealCodeShow(memberCode: String) {
        mainBinding.libUserMemberCodeNumber.removeAllViews()
        for (i in memberCode.indices) {
            val memberItem: String = memberCode.substring(i, i + 1)
            val textView = TextView(this@UserMemberCodeActivity)
            textView.setTextColor(Color.BLACK)
            textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14.0f)
            textView.gravity = Gravity.CENTER
            textView.text = String.format("%s", memberItem)
            val layoutParams =
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            mainBinding.libUserMemberCodeNumber.addView(textView, layoutParams)
        }
    }

    /**
     * 低分屏处理
     */
    private fun dealLowResolution(memberCode: String) {
        mainBinding.libUserMemberCodeQrCodeNormalView.setImageBitmap(
            QRCodeCreate.createQRCode(memberCode, 230, 230, 0, "#000000", false)
        )
        mainBinding.libUserMemberCodeBarCodeNormalView.setImageBitmap(
            QRCodeCreate.createBarCode(memberCode)
        )
        dealCodeShow(memberCode)
        mainBinding.libUserMemberCodeNumber.visibility = View.VISIBLE
    }
}