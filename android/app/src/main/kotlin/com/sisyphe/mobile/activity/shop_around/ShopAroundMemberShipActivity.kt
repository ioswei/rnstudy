package com.sisyphe.mobile.activity.shop_around

import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.UserViewModel
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.click
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setNavigatorBarColor
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.gaea.pojo.response.UserDynamicQRCodeResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.ViewShopAroundMembershipBinding
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.user.dialog.MemberCodeAlertDialog
import com.sisyphe.user.util.UserCodeCache
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Timer
import java.util.TimerTask

@AndroidEntryPoint
@Route(path = Router.ActivityScope.storeAroundMemberShipActivity, name = "逛店会员码")
class ShopAroundMemberShipActivity : AppCompatActivity() {

    private lateinit var mainBinding: ViewShopAroundMembershipBinding
    private val userViewModel: UserViewModel by viewModels()
    private var mainDispatchers = Dispatchers.Main

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)
        setNavigatorBarColor(R.color.color_f5f5f5)
        ARouter.getInstance().inject(this)

        mainBinding = ViewShopAroundMembershipBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)


        mainBinding.viewShopAroundMembershipParents.setOnClickListener {
            finish()
        }

        mainBinding.viewShopAroundMembershipBg.setOnClickListener {

        }

        val slideIn: Animation = AnimationUtils.loadAnimation(this, R.anim.slide_in)
        slideIn.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {
                // 动画开始时的操作
            }

            override fun onAnimationEnd(animation: Animation?) {
                LoginJumpUtils.isLoginJump(this@ShopAroundMemberShipActivity) {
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
                    requestDynamicQRCode()
                }
            }

            override fun onAnimationRepeat(animation: Animation?) {
                // 动画重复时的操作
            }
        })
        mainBinding.viewShopAroundMembershipBg.startAnimation(slideIn)
        bindView()
    }

    /**
     * 每次刷新1分钟后，需要重新拉取一次最新的动态码并刷新二维码
     */
    private val intervalTime = 1000 * 60 * 1L

    private var timer = Timer()

    private fun bindView() {
        mainBinding.libUserMemberCodeNumberRefreshLayout.setRepeatClickListener {
            refreshDynamicQRCode()
        }
    }

    private fun refreshDynamicQRCode() {
        timer.cancel()
        timer = Timer()
        timer.schedule(initTimerTask(), 0, intervalTime)
    }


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
                    MemberCodeAlertDialog().open(this.supportFragmentManager, bean)
                }
                mainBinding.libUserMemberCodeArrow.click {
                    MemberCodeAlertDialog().open(supportFragmentManager, bean)
                }
            }
        }
        dynamicQrcode?.let { dealLowResolution(it) }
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

    /**
     * 处理显示qr文案
     */
    private fun dealCodeShow(memberCode: String) {
        mainBinding.libUserMemberCodeNumber.removeAllViews()
        for (i in memberCode.indices) {
            val memberItem: String = memberCode.substring(i, i + 1)
            val textView = TextView(this)
            textView.setTextColor(Color.BLACK)
            textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14.0f)
            textView.gravity = Gravity.CENTER
            textView.text = String.format("%s", memberItem)
            val layoutParams =
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            mainBinding.libUserMemberCodeNumber.addView(textView, layoutParams)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        val slideIn: Animation = AnimationUtils.loadAnimation(this, R.anim.slide_out)
        mainBinding.viewShopAroundMembershipBg.startAnimation(slideIn)
    }

}