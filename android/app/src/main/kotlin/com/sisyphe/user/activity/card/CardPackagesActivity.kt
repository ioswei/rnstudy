package com.sisyphe.user.activity.card

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.viewModel.MoneyCardViewModel
import com.gaea.viewModel.ReadViewModel
import com.gaea.viewModel.UserViewModel
import com.google.android.material.appbar.AppBarLayout
import com.sisyphe.framework.BasePagerAdapter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.CommonTabAdapter
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.initMagicIndicator
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.request.CardSendSMSRequest
import com.sisyphe.gaea.pojo.request.CardVerifyVerificationCodeRequest
import com.sisyphe.gaea.pojo.request.FamilyCardRedPointCommitRequest
import com.sisyphe.gaea.pojo.response.QueryFamilyCardRedPointResponse
import com.sisyphe.gaea.pojo.valuecard.request.BindingActionCardRequest
import com.sisyphe.gaea.pojo.valuecard.request.CheckCodeActionCardRequest
import com.sisyphe.gaea.pojo.valuecard.request.OnlyBindingCardRequest
import com.sisyphe.gaea.pojo.valuecard.request.PasswordCheckCardRequest
import com.sisyphe.gaea.pojo.valuecard.request.PasswordOldCardRequest

import com.sisyphe.framework.networkAvailable
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getValueUserReadMe
import com.sisyphe.toolkit.toast
import com.sisyphe.user.activity.card.dialog.BottomSheet2SelectCardPackagesDialog
import com.sisyphe.user.activity.card.dialog.Card2BindDialog
import com.sisyphe.user.activity.card.dialog.CardDetailEditDialog
import com.sisyphe.user.activity.card.dialog.FamilyCardGiveDialog
import com.sisyphe.user.activity.card.dialog.FamilyCardShareDialog
import com.sisyphe.mobile.databinding.LibUserActivityCardPackagesBinding
import com.sisyphe.mobile.databinding.LibUserActivityCardPackagesFloatBarBinding
import com.sisyphe.mobile.databinding.LibUserActivityCardPackagesHeaderNewBinding
import com.sisyphe.mobile.databinding.LibUserActivityCardPackagesTitleBarBinding
import com.sisyphe.user.event.CardPackagesBindingCardEvent
import com.sisyphe.user.event.CardPackagesDataTransmitEvent
import com.sisyphe.user.event.CardPackagesItemDataTransmitEvent
import com.sisyphe.user.event.CardPackagesUpdateEvent
import com.sisyphe.user.event.FamilyCardSelectUpdateEvent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.ActivityScope.cardPackages, name = "我的卡包")
@AndroidEntryPoint
class CardPackagesActivity : AppCompatActivity() {

    private lateinit var mainBinding: LibUserActivityCardPackagesBinding
    private lateinit var titleBarBinding: LibUserActivityCardPackagesTitleBarBinding
    private lateinit var headerBarBinding: LibUserActivityCardPackagesHeaderNewBinding
    private lateinit var floatBarBinding: LibUserActivityCardPackagesFloatBarBinding

    private val moneyCardViewModel: MoneyCardViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()
    private val readViewModel: ReadViewModel by viewModels()

    private var skeleton: ViewSkeletonScreen? = null

    // 查询电子卡开关(true 关闭, false 开启)
    @Autowired(name = CommonConstant.BundleKey.SWITCH_SHOW)
    @JvmField
    var isSwitchShow: Boolean = true


    // 提供ai聊天页面增加触发绑定新卡逻辑
    @Autowired(name = CommonConstant.BundleKey.IS_CLICK_NEW_CARD_BUTTON)
    @JvmField
    var isClickNewCard: Boolean = false

    //亲情卡开关
    private var isFamilyCardEnable = false

    /**
     * tab导航栏和页面碎片
     */
    private val indicators = mutableListOf<String>()
    private val mFragments = mutableListOf<Fragment>()


    /**
     * 亲情卡飘红
     */
    private val familyCardRedPointList: MutableList<QueryFamilyCardRedPointResponse.DataBean> = mutableListOf()

    /**
     * 亲情卡,选卡卡片列表
     */
    private var familyCardSelectList: MutableList<StoredValueCardEntity> = mutableListOf()

    private var bindActionDialog = Card2BindDialog(backBlock = { eventType, params ->
        dealResult(
            eventType = eventType, params = params
        )
    })

    /**
     * 绑定兑换码dialog
     */
    private var bindExchangeCodeDialog: CardDetailEditDialog? = null

    //选择卡片（亲情卡弹窗）
    private var selectFamilyCardDialog: FamilyCardGiveDialog? = null

    //编辑信息卡片（亲情卡弹窗）
    private var editorFamilyCardDialog: FamilyCardGiveDialog? = null

    //支付密码卡片（亲情卡弹窗）
    private var passwordFamilyCardDialog: FamilyCardGiveDialog? = null

    //是否锚点滚动列表（储值卡-亲情卡领卡需要）
    private var isAnchorPoint = false
    private var anchorPointCertificateCode = ""

    private fun dealResult(eventType: Int, params: MutableMap<String, Any>) {
        when (eventType) {
            Card2BindDialog.SHOW_BIND_CARD_CHECK_NO_MODEL -> {
                //检查储值卡、礼品卡卡号
                val cardNo = (params[Card2BindDialog.PARAMS_KEY_CARD_NO] ?: "") as String
                moneyCardViewModel.bindingCardCheckCardNo(cardNo).observe(this) {
                    if (it.response != null) {

                        val valueCardCheckCardNoEntity = it.response?.data
                        val certificateStatusEnum = valueCardCheckCardNoEntity?.certificateStatusEnum
                        val valueCardErrorEnum = valueCardCheckCardNoEntity?.valueCardErrorEnum
                        if (valueCardErrorEnum == null) {
                            when (certificateStatusEnum) {
                                "WAIT_ACTIVE" -> {
                                    //未激活卡绑定
                                    bindActionDialog.switchViewTypeModel(
                                        modelType = Card2BindDialog.SHOW_BIND_CARD_ACTION_PROCESS_MODEL, cardNo = cardNo
                                    )
                                }

                                "NORMAL" -> {
                                    //已激活卡绑定
                                    bindActionDialog.switchViewTypeModel(
                                        modelType = Card2BindDialog.SHOW_BIND_CARD_ACTIONED_PASSWORD_MODEL, cardNo = cardNo
                                    )
                                }
                            }
                        } else {
                            bindActionDialog.updateBindCardCheckNoNotify(valueCardErrorEnum.errorMsg)
                        }
                    } else {
                        val errorMsg = it.errorResponse?.errorMessage ?: "卡号校验失败"
                        bindActionDialog.updateBindCardCheckNoNotify(errorMsg)
                    }
                }
            }

            Card2BindDialog.SHOW_BIND_CARD_ACTIONED_PASSWORD_MODEL -> {
                //已激活卡绑定
                val cardNo = (params[Card2BindDialog.PARAMS_KEY_CARD_NO] ?: "") as String
                val cardPwd = (params[Card2BindDialog.PARAMS_KEY_CARD_PWD] ?: "") as String
                moneyCardViewModel.onlyBindingCard(OnlyBindingCardRequest(certificateCode = cardNo, password = cardPwd)).observe(this) {
                    if (it.response != null) {
                        val responseCode = it.response?.code
                        val onlyBindingEntity = it.response?.data
                        val badValueCard = onlyBindingEntity?.badValueCard
                        val leftVerifyTimes = onlyBindingEntity?.leftVerifyTimes
                        val notifyMsg = if (responseCode == "600001") {
                            "24小时内密码错误5次，该卡已被锁定，请前往线下门店进行解锁"
                        } else if (leftVerifyTimes == "0") {
                            "24小时内密码错误5次，该卡已被锁定，请前往线下门店进行解锁"
                        } else if (leftVerifyTimes != null && leftVerifyTimes != "") {
                            "密码错误，24小时内还能输入${leftVerifyTimes}次"
                        } else {
                            null
                        }
                        if (badValueCard == true) {
                            bindActionDialog.updateBindCardNotify(notifyMsg)
                        } else {
                            toast("绑定成功")
                            //刷新卡列表
                            requestRefresh()
                            bindActionDialog.dismiss()
                        }
                    } else {
                        val responseCode = it.errorResponse?.errorType ?: 0
                        if (ErrorType.VALUE_PASSWORD_ERROR.code == responseCode) {
                            bindActionDialog.updateBindCardNotify("24小时内密码错误5次，该卡已被锁定，请前往线下门店进行解锁")
                        } else {
                            toast("绑定失败")
                        }
                    }
                }
            }

            Card2BindDialog.SHOW_BIND_CARD_ACTION_PROCESS_MODEL -> {
                //未激活卡绑定
                val cardNo = (params[Card2BindDialog.PARAMS_KEY_CARD_NO] ?: "") as String
                val actionCode = (params[Card2BindDialog.PARAMS_KEY_CARD_ACTION_CODE] ?: "") as String
                val actionStep = (params[Card2BindDialog.PARAMS_KEY_CARD_ACTION_STEP] ?: "") as String
                if (actionStep == "1") {
                    //第一步校验激活码
                    moneyCardViewModel.bindingCardCheckActionCode(CheckCodeActionCardRequest(activationCode = actionCode, certificateCode = cardNo))//cardNo, actionCode
                        .observe(this) {
                            if (it.response != null) {
                                if (it.response?.data == true) {
                                    bindActionDialog.switchActionBindNewCardView(false)
                                } else {
                                    bindActionDialog.updateBindCardCheckActionCodeNotify("激活码错误，请重新输入")
                                }
                            } else {
                                val errorMsg = it.errorResponse?.errorMessage ?: "激活码错误，请重新输入"
                                bindActionDialog.updateBindCardCheckActionCodeNotify(errorMsg)
                            }
                        }
                } else {
                    //  第二步激活并绑定
                    val cardPwd = (params[Card2BindDialog.PARAMS_KEY_CARD_PWD] ?: "") as String
                    moneyCardViewModel.bindingActionCard(
                        BindingActionCardRequest(
                            certificateCode = cardNo, activationCode = actionCode, newPassword = cardPwd
                        )
                    ).observe(this) {
                        if (it.response != null) {
                            val cardBindingEntity = it.response?.data
                            val badPassword = cardBindingEntity?.badPassword
                            val badPasswordReason = cardBindingEntity?.badPasswordReason
                            val cardReason = cardBindingEntity?.badValueCardReason
                            val badValueCard = cardBindingEntity?.badValueCard
                            when {
                                badValueCard == false -> {
                                    toast("激活绑定成功")
                                    requestRefresh()
                                    bindActionDialog.dismiss()
                                }

                                badPassword == true -> {
                                    bindActionDialog.updateBindCardCheckPasswordNotify(badPasswordReason)
                                }

                                else -> {
                                    toast(cardReason)
                                }
                            }
                        } else {
                            toast("激活绑定失败，请稍后再试")
                        }
                    }
                }
            }

            Card2BindDialog.SHOW_UPDATE_PASSWORD_MODEL -> {
                // 无密码-设置更新密码，老卡无密码
                val actionStep = (params[Card2BindDialog.PARAMS_KEY_CARD_ACTION_STEP] ?: "") as String
                if (actionStep == "1") {
                    //验证短信验证码
                    val sendMsgType = (params[Card2BindDialog.PARAMS_KEY_SEND_MSG_TYPE] ?: "") as String
                    val phoneNum = (params[Card2BindDialog.PARAMS_KEY_SEND_MSG_PHONE] ?: "") as String
                    val phoneAreaCode = (params[Card2BindDialog.PARAMS_KEY_SEND_MSG_PHONE_AREA] ?: "") as String
                    val msgCode = (params[Card2BindDialog.PARAMS_KEY_SEND_MSG_CODE] ?: "") as String

                    userViewModel.valueCardVerifyVerificationCode(CardVerifyVerificationCodeRequest(sendMsgType, phoneNum, phoneAreaCode, msgCode)).observe(this) {
                        if (it.response != null) {
                            val result = if (it.response?.data != null) {
                                it.response?.data.toBoolean()
                            } else {
                                false
                            }
                            if (result) {
                                bindActionDialog.switchUpdatePasswordView(false)
                            } else {
                                toast("验证码错误")
                            }
                        } else {
                            val errorMsg = it.errorResponse?.errorMessage ?: "验证码错误"
                            toast(errorMsg)
                        }
                    }
                } else {
                    // 更新密码
                    val cardNo = (params[Card2BindDialog.PARAMS_KEY_CARD_NO] ?: "") as String
                    val passwrod = (params[Card2BindDialog.PARAMS_KEY_CARD_PWD] ?: "") as String

                    moneyCardViewModel.updatePassword(
                        PasswordOldCardRequest(
                            certificateCode = cardNo, newPassword = passwrod, passwordModifyType = "SMS_MODIFY"
                        )
                    ).observe(this) {
                        if (it.response != null) {
                            val badPassword = it.response?.data?.badPassword
                            val badPasswordReason = it.response?.data?.badPasswordReason
                            val updatePasswordSuccessfully = it.response?.data?.isModifyPassword
                            when {
                                updatePasswordSuccessfully == true -> {
                                    moneyCardViewModel.oldCardFirstReport(cardNo).observe(this) {
                                        //旧储值卡首次进入查询详情上报
                                    }
                                    toast("设置密码成功")
                                    ARouter.getInstance().build(Router.ActivityScope.cardDetails).withString(
                                        CommonConstant.BundleKey.STORED_VALUE_CARD_ID, cardNo
                                    ).navigation()

                                    requestRefresh()
                                    bindActionDialog.dismiss()
                                }

                                badPassword == true -> {
                                    bindActionDialog.updateCheckPasswordNotify(badPasswordReason)
                                }

                                else -> {
                                    toast("设置密码失败，请稍后再试")
                                }
                            }
                        } else {
                            val errorMsg = it.errorResponse?.errorMessage ?: "设置密码失败，请稍后再试"
                            toast(errorMsg)
                        }
                    }
                }
            }

            Card2BindDialog.SHOW_SAFE_MODEL -> {
                //有密码-安全校验，老卡密码
                val cardNo = (params[Card2BindDialog.PARAMS_KEY_CARD_NO] ?: "") as String
                val password = (params[Card2BindDialog.PARAMS_KEY_CARD_PWD] ?: "") as String
                moneyCardViewModel.checkPassword(PasswordCheckCardRequest(certificateCode = cardNo, newPassword = password)).observe(this) {
                    if (it.response != null) {
                        val responseCode = it.response?.code
                        val entity = it.response?.data
                        val isPasswordSuccessfully = entity?.verifyPassed
                        val badPassword = entity?.badPassword
                        when {
                            responseCode == "600001" -> {
                                bindActionDialog.updateSafePasswordNotify("24小时内密码错误5次，该卡已被锁定，点击忘记密码重新设置密码解锁")
                            }

                            isPasswordSuccessfully == false -> {
                                // 安全检查未通过，提示错误信息展示
                                val leftVerifyTimes = entity.leftVerifyTimes
                                val notifyMsg = if (leftVerifyTimes == "0") {
                                    "24小时内密码错误5次，该卡已被锁定，点击忘记密码重新设置密码解锁"
                                } else if (leftVerifyTimes != null && leftVerifyTimes != "") {
                                    "密码错误，24小时内还能输入${leftVerifyTimes}次"
                                } else {
                                    null
                                }

                                bindActionDialog.updateSafePasswordNotify(notifyMsg)
                            }

                            badPassword == true -> {
                                bindActionDialog.badPassword2TagVal(password)
                                //弱密码处理
                                bindActionDialog.switchViewTypeModel(
                                    modelType = Card2BindDialog.SHOW_RESET_MODEL, cardNo = cardNo
                                )
                            }

                            isPasswordSuccessfully == true -> {
                                moneyCardViewModel.oldCardFirstReport(cardNo).observe(this) {
                                    //旧储值卡首次进入查询详情上报
                                }
                                toast("验证成功")
                                ARouter.getInstance().build(Router.ActivityScope.cardDetails).withString(
                                    CommonConstant.BundleKey.STORED_VALUE_CARD_ID, cardNo
                                ).navigation()
                                bindActionDialog.dismiss()
                            }
                        }
                    } else {
                        val errorResponseCode = it.errorResponse?.errorType ?: 0
                        if (errorResponseCode == ErrorType.VALUE_PASSWORD_ERROR.code) {
                            bindActionDialog.updateSafePasswordNotify("24小时内密码错误5次，该卡已被锁定，点击忘记密码重新设置密码解锁")
                        } else {
                            val errorMsg = it.errorResponse?.errorMessage ?: "密码验证失败，请稍后重试"
                            toast(errorMsg)
                        }
                    }
                }
            }

            Card2BindDialog.SHOW_RESET_MODEL -> {
                //有密码-设置更新密码，老卡密码
                val cardNo = (params[Card2BindDialog.PARAMS_KEY_CARD_NO] ?: "") as String
                val passwrod = (params[Card2BindDialog.PARAMS_KEY_CARD_PWD] ?: "") as String
                val oldPasswrod = (params[Card2BindDialog.PARAMS_KEY_CARD_OLD_PWD] ?: "") as String
                moneyCardViewModel.updatePassword(
                    PasswordOldCardRequest(
                        certificateCode = cardNo, newPassword = passwrod, oldPassword = oldPasswrod, passwordModifyType = "OLD_PASSWORD_MODIFY"
                    )
                ).observe(this) {
                    if (it.response != null) {
                        val updatePasswordSuccessfully = it.response?.data?.isModifyPassword
                        val badPassword = it.response?.data?.badPassword
                        val badPasswordReason = it.response?.data?.badPasswordReason
                        when {
                            updatePasswordSuccessfully == true -> {
                                moneyCardViewModel.oldCardFirstReport(cardNo).observe(this) {
                                    //旧储值卡首次进入查询详情上报
                                }
                                toast("设置密码成功")
                                ARouter.getInstance().build(Router.ActivityScope.cardDetails).withString(
                                    CommonConstant.BundleKey.STORED_VALUE_CARD_ID, cardNo
                                ).navigation()

                                requestRefresh()
                                bindActionDialog.dismiss()
                            }

                            badPassword == true -> {
                                bindActionDialog.updateResetPasswordNotify(badPasswordReason)
                            }

                            else -> {
                                toast("设置密码失败，请稍后再试")
                            }
                        }
                    } else {
                        val errorMsg = it.errorResponse?.errorMessage ?: "设置密码失败，请稍后再试"
                        toast(errorMsg)
                    }
                }
            }

            Card2BindDialog.BUTTON_ACTION_SEND_MESSAGE -> {
                //发送验证码
                val sendMsgType = (params[Card2BindDialog.PARAMS_KEY_SEND_MSG_TYPE] ?: "") as String
                val phoneNum = (params[Card2BindDialog.PARAMS_KEY_SEND_MSG_PHONE] ?: "") as String
                val phoneAreaCode = (params[Card2BindDialog.PARAMS_KEY_SEND_MSG_PHONE_AREA] ?: "") as String

                userViewModel.valueCardSendSMS(CardSendSMSRequest(sendMsgType, phoneNum, phoneAreaCode)).observe(this) {
                    if (it.response != null) {
                        //  验证码倒计时
                        it.response?.let {
                            bindActionDialog.updateSmsCodeTimerView(60 * 1000)
                            toast("发送成功")
                        } ?: it.errorResponse?.let {
                            toast("获取验证码失败，请稍后再试")
                        }
                    } else {
                        val errorMsg = it.errorResponse?.errorMessage ?: "获取验证码失败，请稍后再试"
                        toast(errorMsg)
                    }
                }
            }

            Card2BindDialog.BUTTON_ACTION_BAD_PASSWORD -> {
                //请求校验弱密码
                val password = (params[Card2BindDialog.PARAMS_KEY_CARD_PWD] ?: "") as String
                val currentModel = (params[Card2BindDialog.PARAMS_KEY_CURRENT_MODEL] ?: 0) as Int
                moneyCardViewModel.badPasswrodCheck(password).observe(this) {
                    if (it.response != null) {
                        val badPassword = it.response?.data?.badPassword
                        val badPasswordReason = it.response?.data?.badPasswordReason ?: ""
                        if (badPassword == true) {
                            bindActionDialog.updateBadPasswordNotify(
                                modelType = currentModel, badPassword = badPassword, reason = badPasswordReason
                            )
                        }
                    } else {
                        // 弱密码校验，是否执行错误提醒
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        mainBinding = LibUserActivityCardPackagesBinding.inflate(layoutInflater)
        titleBarBinding = LibUserActivityCardPackagesTitleBarBinding.bind(mainBinding.root)
        headerBarBinding = LibUserActivityCardPackagesHeaderNewBinding.bind(mainBinding.root)
        floatBarBinding = LibUserActivityCardPackagesFloatBarBinding.bind(mainBinding.root)
        setContentView(mainBinding.root)
        initSkeleton()

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        //设置监听
        monitorScrollChangedListener()
        dealClickListener()

        //初始化布局
        initVpFragment()
        initIndicatorViewPager()

        initFailed()
        onFailed(FailedView.FAILED_NORMAL)
        //请求数据
        requestRefresh(true)

        if (isClickNewCard) {
            lifecycleScope.launch {
                delay(500)
                mainBinding.libUserFragmentCardPackagesBindNew.performClick()
            }
        }
    }

    override fun onRestart() {
        super.onRestart()
        getTotalMoney()
    }

    private fun getTotalMoney() {
        moneyCardViewModel.getCardAmountMoney().observe(this) {
            it.response?.let { response ->
                headerBarBinding.libUserActivityCardPackagesHeaderAmountMoney.text = String.format("%.2f", response.data.totalBalance)
            }
        }
    }

    /**
     * 亲情卡开关
     */
    private fun familyCardEnable() {
        moneyCardViewModel.isFamilyCardEnable().observe(this) {
            isFamilyCardEnable = it.response?.data ?: false
            if (isFamilyCardEnable) {
                //顶部亲情卡提示
                headerBarBinding.libUserActivityCardPackagesHeaderFamilyCardNotify.visibility = View.VISIBLE

                //底部按钮
                mainBinding.libUserFragmentCardPackagesBindFamilyCardBtnContainer.visibility = View.VISIBLE
                mainBinding.libUserFragmentCardPackagesBindFamilyCardSingleBtnContainer.visibility = View.VISIBLE
            } else {
                //顶部亲情卡提示
                headerBarBinding.libUserActivityCardPackagesHeaderFamilyCardNotify.visibility = View.GONE

                //底部按钮
                mainBinding.libUserFragmentCardPackagesBindFamilyCardBtnContainer.visibility = View.GONE
                mainBinding.libUserFragmentCardPackagesBindFamilyCardSingleBtnContainer.visibility = View.GONE
            }

        }
    }

    private fun initSkeleton() {
        skeleton = SkeletonUtil.show(mainBinding.libUserActivityCardPackagesSkeleton, com.sisyphe.framework.R.layout.lib_skeleton_include_user_activity_card_packages)
    }

    private fun hideSkeleton() {
        if (skeleton != null) {
            skeleton?.hide()
            skeleton = null
            mainBinding.libUserActivityCardPackagesSkeleton.visibility = View.GONE
        }
    }

    override fun onDestroy() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is CardPackagesItemDataTransmitEvent -> {
                val valueCardEntity = event.cardBeansKeyValue
                if (valueCardEntity != null) {
                    val isOldCard = valueCardEntity.signOldCard
                    val cardNo = valueCardEntity.certificateCode ?: ""
                    val signHadPwd = valueCardEntity.signHadPwd
                    if (isOldCard == true) {
                        // 请求查询旧储值卡是否首次查询详情
                        moneyCardViewModel.oldCardFirstEntry(cardNo).observe(this) { wrapResponse ->
                            val isFirst = wrapResponse.response?.data
                            if (isFirst == true && signHadPwd == true) {
                                // 首次并且已设密码
                                bindActionDialog.switchViewTypeModel(
                                    modelType = Card2BindDialog.SHOW_SAFE_MODEL, cardNo = cardNo
                                )
                                if (!bindActionDialog.isAdded && !bindActionDialog.isVisible && !bindActionDialog.isRemoving) {
                                    bindActionDialog.show(supportFragmentManager, null)
                                }
                            } else if (isFirst == true) {
                                // 首次并且未设密码
                                bindActionDialog.switchViewTypeModel(
                                    modelType = Card2BindDialog.SHOW_UPDATE_PASSWORD_MODEL, cardNo = cardNo
                                )
                                if (!bindActionDialog.isAdded && !bindActionDialog.isVisible && !bindActionDialog.isRemoving) {
                                    bindActionDialog.show(supportFragmentManager, null)
                                }
                            } else {
                                jumpCardDetail(valueCardEntity)
                            }
                        }
                    } else {
                        jumpCardDetail(valueCardEntity)
                    }
                }
            }

            is CardPackagesBindingCardEvent -> {
                BottomSheet2SelectCardPackagesDialog(block = {
                    if (it == 1) {
                        showBindNewDialog()
                    } else if (it == 2) {
                        showBindExchangeCodeDialog()
                    }
                }).show(supportFragmentManager, null)
            }

            is CardPackagesUpdateEvent -> {
                anchorPointCertificateCode = event.certificateCode ?: ""
                if (event.certificateCode != null && event.certificateCode != "") {
                    isAnchorPoint = true
                    behaviorCeilingToTop(true)
                }
                requestRefresh()
            }

            is FamilyCardSelectUpdateEvent -> {
                requestFamilyCardSelectList()
            }
        }
    }

    /**
     * 直接回到页面顶部
     */
    private fun behaviorCeilingToTop(isSoonCeiling: Boolean) {
        mainBinding.appBar.apply {
            val behavior = (layoutParams as CoordinatorLayout.LayoutParams).behavior
            if (behavior is AppBarLayout.Behavior) {
                if (isSoonCeiling) {
                    //快速滑动实现吸顶效果
                    behavior.topAndBottomOffset = -this.height
                } else {
                    //快速滑动到顶部
                    if (behavior.topAndBottomOffset != 0) {
                        behavior.topAndBottomOffset = 0
                    }
                }
            }
        }
    }

    private fun jumpCardDetail(cardEntity: StoredValueCardEntity) {
        val certificateCode = cardEntity.certificateCode ?: ""
        if (cardEntity.accountLevel == "SUB_ACCOUNT") {
            //亲情卡详情
            ARouter.getInstance().build(Router.ActivityScope.familyCardDetails)
                .withString(CommonConstant.BundleKey.STORED_VALUE_CARD_ID, certificateCode)
                .navigation()
        } else {
            ARouter.getInstance().build(Router.ActivityScope.cardDetails)
                .withString(CommonConstant.BundleKey.STORED_VALUE_CARD_ID, certificateCode)
                .navigation()
        }

    }

    private fun dealClickListener() {
        titleBarBinding.libUserActivityCardPackagesTitle.apply {
            setTitleContent("我的卡包")
            setStateBarVisible(View.VISIBLE)
            setBgTransparency(0f)
            if (!isSwitchShow) setTitleRightStr(content = "已购电子卡")
            setClickBlock {
                when (it) {
                    0 -> {
                        finish()
                    }

                    1 -> {
                        if (!isSwitchShow) ARouter.getInstance().build(Router.ActivityScope.eCardPurchased).navigation()
                    }
                }
            }
        }
        if (!isSwitchShow) {
            mainBinding.libUserFragmentCardPackagesBottomTwo.visibility = View.VISIBLE
            mainBinding.libUserFragmentCardPackagesBottomSingle.visibility = View.GONE
        } else {
            mainBinding.libUserFragmentCardPackagesBottomTwo.visibility = View.GONE
            mainBinding.libUserFragmentCardPackagesBottomSingle.visibility = View.VISIBLE
        }
        val titleLayoutWidth = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        val titleLayoutHeight = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        titleBarBinding.libUserActivityCardPackagesTitle.measure(titleLayoutWidth, titleLayoutHeight)
        val mLayoutParams = mainBinding.toolbar.layoutParams
        mLayoutParams.apply {
            width = ViewGroup.LayoutParams.MATCH_PARENT
            height = titleBarBinding.libUserActivityCardPackagesTitle.measuredHeight
        }
        mainBinding.toolbar.layoutParams = mLayoutParams

        //单按钮（很早以前的事件）
        mainBinding.libUserFragmentCardPackagesBindNewSingle.setRepeatClickListener {
            if (!bindActionDialog.isAdded && !bindActionDialog.isVisible && !bindActionDialog.isRemoving) {
                bindActionDialog.show(supportFragmentManager, null)
            }
        }

        mainBinding.libUserFragmentCardPackagesFamilyCardSingle.setRepeatClickListener {
            //亲情卡
            dealFamilyCardClick()
        }
        mainBinding.libUserFragmentCardPackagesFamilyCard.setRepeatClickListener {
            //亲情卡
            dealFamilyCardClick()
        }
        mainBinding.libUserFragmentCardPackagesBindNew.setRepeatClickListener {
            //储值卡
            BottomSheet2SelectCardPackagesDialog(block = {
                if (it == 1) {
                    showBindNewDialog()
                } else if (it == 2) {
                    showBindExchangeCodeDialog()
                }
            }).show(supportFragmentManager, null)
        }
        headerBarBinding.libUserActivityCardPackagesHeaderQuestion.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.websiteAct).withString(CommonConstant.BundleKey.TITLE, "使用说明")
                .withString(CommonConstant.BundleKey.TURN_URL, getValueUserReadMe()) // 充值卡使用说明URL
                .navigation()
        }
    }

    /**
     * 切换请情况弹窗
     */
    private fun switchFamilyCardGiveDialog(
        viewType: ViewType,
        selectList: MutableList<StoredValueCardEntity>,
        transparentValue: TransparentData? = null
    ) {
        val giveDialog = FamilyCardGiveDialog(
            block = { childViewType, cardBean, transparentData ->
                val selectCardBeanList = mutableListOf<StoredValueCardEntity>()
                cardBean?.let { bean -> selectCardBeanList.add(bean) }

                when (childViewType) {
                    ViewType.WriteCard -> {
                        //切换到填写信息
                        switchFamilyCardGiveDialog(childViewType, selectCardBeanList, null)
                    }

                    ViewType.VerifyPayPassword -> {
                        //切换到验证支付密码
                        switchFamilyCardGiveDialog(childViewType, selectCardBeanList, transparentData)
                    }

                    ViewType.SHARE -> {
                        // 去分享
                        transparentData?.let { data ->
                            // 刷新数据
                            requestFamilyCardSelectList()
                            FamilyCardShareDialog(
                                bean = data,
                                block = { isCloseAll, dialog ->
                                    if (isCloseAll) {
                                        selectFamilyCardDialog?.dismiss()
                                        editorFamilyCardDialog?.dismiss()
                                        passwordFamilyCardDialog?.dismiss()
                                        dialog.dismiss()
                                    }
                                }
                            ).show(supportFragmentManager, FamilyCardShareDialog::class.simpleName)
                        }
                        Handler(Looper.getMainLooper()).postDelayed(
                            {
                                editorFamilyCardDialog?.dismiss()
                                passwordFamilyCardDialog?.dismiss()
                            }, 1200
                        )

                    }

                    else -> {}
                }
            },
            viewType = viewType,
            sourceType = SourceType.CARD_PACKAGE,
            allCardList = selectList,
            transparentValue = transparentValue
        )
        giveDialog.show(supportFragmentManager, viewType.type)
        //处理弹窗关闭按钮
        giveDialog.setCloseBlock { currentViewType, isCloseAll ->
            if ((currentViewType == ViewType.SelectCard
                        || currentViewType == ViewType.WriteCard
                        || currentViewType == ViewType.VerifyPayPassword
                        ) && isCloseAll
            ) {
                selectFamilyCardDialog?.dismiss()
                editorFamilyCardDialog?.dismiss()
                passwordFamilyCardDialog?.dismiss()
            }
        }
        //保存弹窗对象，方便返回按钮处理
        when (viewType) {
            ViewType.SelectCard -> {

                selectFamilyCardDialog = giveDialog
            }

            ViewType.WriteCard -> {
                editorFamilyCardDialog = giveDialog
            }

            ViewType.VerifyPayPassword -> {
                passwordFamilyCardDialog = giveDialog
            }

            else -> {}
        }
    }

    /**
     * 吸顶联动监听事件处理
     */
    private fun monitorScrollChangedListener() {
        mainBinding.appBar.addOnOffsetChangedListener(AppBarLayout.OnOffsetChangedListener { appBarLayout, verticalOffset ->
            val translationHeight = appBarLayout.totalScrollRange.toFloat()

            val offset = -verticalOffset / translationHeight
            headerBarBinding.libUserActivityCardPackagesHeaderMantle.alpha = offset
        })
    }

    /**
     * 初始化tab已经vp
     */
    private fun initIndicatorViewPager() {
        indicators.clear()
        indicators.add("阅读卡")
        indicators.add("礼品卡")
        initMagicIndicator(
            this, floatBarBinding.libUserActivityCardPackagesFloatBarIndicator, indicators, mainBinding.libUserActivityCardPackagesViewPager, CommonTabAdapter.INDICATOR_STYLE_ONE
        )
    }

    /**
     * 初始化Fragment
     */
    @SuppressLint("Range")
    private fun initVpFragment() {
        mFragments.clear()
        mFragments.add(
            ARouter.getInstance().build(Router.FragmentScope.storeCardFragment)
                .navigation() as Fragment
        )
        mFragments.add(
            ARouter.getInstance().build(Router.FragmentScope.giftCardFragment).navigation() as Fragment
        )

        val mVpAdapter = BasePagerAdapter(supportFragmentManager, mFragments)

        //解决因高度问题无法正常显示ViewPager的问题
        mainBinding.libUserActivityCardPackagesScrollView.viewTreeObserver.addOnPreDrawListener { //view 渲染完毕，在这获取view的尺寸
            val height = mainBinding.libUserActivityCardPackagesScrollView.height
            mainBinding.libUserActivityCardPackagesScrollView.post {
                val layoutParams = ViewPager.LayoutParams()
                layoutParams.width = ViewPager.LayoutParams.MATCH_PARENT
                layoutParams.height = height
                mainBinding.libUserActivityCardPackagesViewPager.layoutParams = layoutParams
            }
            true
        }

        mainBinding.libUserActivityCardPackagesViewPager.apply {
            isAllowSlide(false)
            adapter = mVpAdapter
            addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                override fun onPageScrolled(
                    position: Int, positionOffset: Float, positionOffsetPixels: Int
                ) {
                }

                override fun onPageSelected(position: Int) {
                    when (position) {
                        0 -> {
                            // 储值卡
                        }

                        1 -> {
                            // 礼品卡
                        }
                    }
                }

                override fun onPageScrollStateChanged(state: Int) {
                }
            })
            offscreenPageLimit = 0
        }
        mainBinding.libUserActivityCardPackagesViewPager.adapter?.notifyDataSetChanged()
    }

    /**
     * 更新Tab总卡片数量
     */
    private fun updateTabTitle(valueCardsCount: String, familyCardsCount: String, giftCardsCount: String) {
        val commonNavigator = floatBarBinding.libUserActivityCardPackagesFloatBarIndicator.navigator
        if (commonNavigator is CommonNavigator) {
            val commonTabAdapter = commonNavigator.adapter
            if (commonTabAdapter is CommonTabAdapter) {
                indicators.clear()
                if ((valueCardsCount == "" || valueCardsCount == "0") && (familyCardsCount == "" || familyCardsCount == "0")) {
                    indicators.add("阅读卡")
                } else {
                    val count = valueCardsCount.toInt() + familyCardsCount.toInt()
                    indicators.add("阅读卡 (${count})")
                }
                if (giftCardsCount == "" || giftCardsCount == "0") {
                    indicators.add("礼品卡")
                } else {
                    indicators.add("礼品卡 (${giftCardsCount})")
                }
                commonTabAdapter.updateIndicators(indicators)
            }
        }
    }

    /**
     * 处理亲情卡点击
     */
    private fun dealFamilyCardClick() {
        val newFunList = familyCardRedPointList.filter { bean -> bean.type == 3 }
        if (newFunList.isNotEmpty()) {
            //第一次进入卡片介绍页，后端控制
            FamilyCardGiveDialog(
                block = { viewType, _, _ ->
                    if (ViewType.NoCard == viewType) {
                        //切换到无卡提示页面
                        switchFamilyCardGiveDialog(viewType, familyCardSelectList)
                    } else if (ViewType.SelectCard == viewType) {
                        //切换到选卡页面
                        switchFamilyCardGiveDialog(viewType, familyCardSelectList)
                    }
                },
                viewType = ViewType.DescCard,
                sourceType = SourceType.CARD_PACKAGE,
                allCardList = familyCardSelectList
            ).show(supportFragmentManager, "DescCard")
        } else if (familyCardSelectList.size > 0) {
            //跳转有卡片弹窗
            switchFamilyCardGiveDialog(ViewType.SelectCard, familyCardSelectList)
        } else {
            //跳转无卡片弹窗
            switchFamilyCardGiveDialog(ViewType.NoCard, familyCardSelectList)
        }

        //点击之后记录到后端，下次不必展示介绍页和飘红
        requestFamilyCardRedPoint()
    }

    /**
     * 亲情卡-查询亲情卡飘红
     */
    private fun queryFamilyCardRedPoint() {
        readViewModel.queryFamilyCardRedPoint().observe(this) {
            familyCardRedPointList.clear()
            it.response?.data?.let { list -> familyCardRedPointList.addAll(list) }
            val newFunList = familyCardRedPointList.filter { bean -> bean.type == 3 }
            if (newFunList.isNotEmpty()) {
                mainBinding.libUserFragmentCardPackagesFamilyCardNewFun.visibility = View.VISIBLE
                mainBinding.libUserFragmentCardPackagesFamilyCardSingleNewFun.visibility = View.VISIBLE
            } else {
                mainBinding.libUserFragmentCardPackagesFamilyCardNewFun.visibility = View.INVISIBLE
                mainBinding.libUserFragmentCardPackagesFamilyCardSingleNewFun.visibility = View.INVISIBLE
            }
        }
    }


    /**
     * 亲情卡-请求亲情卡确认点击飘红
     */
    private fun requestFamilyCardRedPoint() {
        readViewModel.requestFamilyCardClickPoint(FamilyCardRedPointCommitRequest(3)).observe(this) {
            //不做处理
            queryFamilyCardRedPoint()
        }
    }

    /**
     * 亲情卡-获取亲情卡卡片选卡列表
     */
    private fun requestFamilyCardSelectList() {
        moneyCardViewModel.queryFamilyCardSelectList().observe(this) {
            familyCardSelectList = it.response?.data ?: mutableListOf()

            //领取成功后需要刷新
            selectFamilyCardDialog?.setUpdateBinding(familyCardSelectList)
        }
    }


    /**
     * 获取储值卡、礼品卡列表
     */
    private fun requestUserValueCard() {
        val deferredValueCards = lifecycleScope.async {
            with(moneyCardViewModel.userCardListWithoutSchedule("PREPAID_CARD")) {
                when {
                    response == null -> {
                        null
                    }

                    response?.data == null -> {
                        null//StoredValueCardEntity()
                    }

                    else -> {
                        response?.data
                    }
                }
            }
        }
        val deferredGiftCards = lifecycleScope.async {
            with(moneyCardViewModel.userCardListWithoutSchedule("GIFT_CARD")) {
                when {
                    response == null -> {
                        null
                    }

                    response?.data == null -> {
                        null//StoredValueCardEntity()
                    }

                    else -> {
                        response?.data
                    }
                }
            }
        }

        lifecycleScope.launch {
            val valueCardEntity = deferredValueCards.await()
            val giftCardEntity = deferredGiftCards.await()
            withContext(Dispatchers.Main) {
                loading(false)
                hideSkeleton()
                headerBarBinding.libUserActivityCardPackagesHeaderAmountWhiteBg.visibility = View.GONE
                onFailed(FailedView.FAILED_NORMAL)
                dealSyncData(valueCardEntity, giftCardEntity)
            }
        }
    }


    private fun dealSyncData(valueCardEntity: StoredValueCardEntity?, giftCardEntity: StoredValueCardEntity?) {
        val valueCards = valueCardEntity?.valueCardListDTOList
        val giftCards = giftCardEntity?.valueCardListDTOList
        val familyCards = valueCardEntity?.familyCertificateAwaitGetRecordDTOList
        familyCards?.forEach {
            it.isFamilyCard = true
        }

        //储值卡 - 总余额
        val totalBalance = (valueCardEntity?.prepaidTotalBalance ?: "0").toBigDecimal() + (giftCardEntity?.giftTotalBalance ?: "0").toBigDecimal()

        val balanceEntity = StoredValueCardEntity(
            giftTotalBalance = giftCardEntity?.giftTotalBalance,
            prepaidTotalBalance = valueCardEntity?.prepaidTotalBalance,
            totalBalance = totalBalance.toString(),
            prepaidTotalQuantity = valueCardEntity?.prepaidTotalQuantity ?: 0,
            giftTotalQuantity = giftCardEntity?.giftTotalQuantity ?: 0,
            familyTotalQuantity = valueCardEntity?.familyTotalQuantity ?: 0
        )

        compreTotal(balanceEntity)
        updateShowData(
            valueCount = valueCardEntity?.prepaidTotalQuantity ?: 0,
            familyCount = valueCardEntity?.familyQuantity ?: 0,
            giftCount = giftCardEntity?.giftTotalQuantity ?: 0
        )
        dealSyncCard(
            balanceEntity = balanceEntity,
            valueCards = valueCards,
            giftCards = giftCards,
            familyCards = familyCards,
        )
    }

    /**
     * 综合计算，由于当前后端无法提供totalBalance，这里采用prepaidTotalBalance+giftTotalBalance方式
     */
    private fun compreTotal(balanceEntity: StoredValueCardEntity?) {
        val valueMoney = balanceEntity?.prepaidTotalBalance ?: "0"
        val giftMoney = balanceEntity?.giftTotalBalance ?: "0"
        val totalBalance = if (valueMoney != "" && giftMoney != "") {
            (valueMoney.toDouble() + giftMoney.toDouble()).toString()
        } else if (valueMoney != "") {
            valueMoney
        } else if (giftMoney != "") {
            giftMoney
        } else {
            "0"
        }
        balanceEntity?.totalBalance = totalBalance
    }

    /**
     * 显示兑换码绑定dialog
     */
    private fun showBindNewDialog() {
        if (!bindActionDialog.isAdded && !bindActionDialog.isVisible && !bindActionDialog.isRemoving) {
            bindActionDialog.show(supportFragmentManager, null)
        }
    }

    /**
     * 显示兑换码绑定dialog
     */
    private fun showBindExchangeCodeDialog() {
        bindExchangeCodeDialog = CardDetailEditDialog(
            showType = CardDetailEditDialog.ShowType.BIND_EXCHANGE_CODE, verificationCode = ""
        ) {
            bindExchangeCodeDialog?.dismiss()
            requestRefresh()
        }
        bindExchangeCodeDialog?.show(supportFragmentManager, "bindExchangeCodeDialog")
    }

    /**
     * 更新请求的接口数据到页面
     */
    private fun updateShowData(valueCount: Int, familyCount: Int, giftCount: Int) {
        updateTabTitle(
            valueCardsCount = valueCount.toString(), familyCardsCount = familyCount.toString(), giftCardsCount = giftCount.toString()
        )
    }

    /**
     * 处理充值卡/礼品卡数据同步
     */
    private fun dealSyncCard(
        balanceEntity: StoredValueCardEntity?,
        valueCards: MutableList<StoredValueCardEntity>?,
        giftCards: MutableList<StoredValueCardEntity>?,
        familyCards: MutableList<StoredValueCardEntity>?
    ) {

        val tempValues = mutableListOf<StoredValueCardEntity>()
        val tempGifts = mutableListOf<StoredValueCardEntity>()

        if (balanceEntity != null) {
            val valueCardAmountEntity = StoredValueCardEntity(
                isValueOrGiftTotalAmountEntity = true,
                prepaidTotalBalance = balanceEntity.prepaidTotalBalance,
                giftTotalBalance = balanceEntity.giftTotalBalance,
                accountType = "ACCOUNT_PREPAID_CARD",
                prepaidTotalQuantity = balanceEntity.prepaidTotalQuantity,
                giftTotalQuantity = balanceEntity.giftTotalQuantity,
                familyTotalQuantity = balanceEntity.familyTotalQuantity
            )
            val giftCardAmountEntity = StoredValueCardEntity(
                isValueOrGiftTotalAmountEntity = true,
                prepaidTotalBalance = balanceEntity.prepaidTotalBalance,
                giftTotalBalance = balanceEntity.giftTotalBalance,
                accountType = "ACCOUNT_GIFT_CARD",
                prepaidTotalQuantity = balanceEntity.prepaidTotalQuantity,
                giftTotalQuantity = balanceEntity.giftTotalQuantity,
                familyTotalQuantity = balanceEntity.familyTotalQuantity
            )
            tempValues.add(0, valueCardAmountEntity)
            tempGifts.add(0, giftCardAmountEntity)
        }

        familyCards?.let { tempValues.addAll(it) }
        valueCards?.let { tempValues.addAll(it) }
        giftCards?.let { tempGifts.addAll(it) }

        val beansMap = HashMap<String, MutableList<StoredValueCardEntity>?>()

        if (tempValues.size > 0) {
            beansMap[CARD_TYPE_VALUE] = tempValues
        }
        if (giftCards != null && giftCards.size > 0) {
            beansMap[CARD_TYPE_GIFT] = tempGifts
        }
        if (!isAnchorPoint) {
            anchorPointCertificateCode = ""
        }
        EventBus.getDefault().post(CardPackagesDataTransmitEvent(beansMap, anchorPointCertificateCode))
    }

    private fun loading(isLoading: Boolean) {
        if (isLoading) {
            mainBinding.libUserActivityCardPackagesLoading.visibility = View.VISIBLE
            mainBinding.libUserActivityCardPackagesLoading.setAnimation("book_flipping_green.json")
            mainBinding.libUserActivityCardPackagesLoading.repeatCount = Animation.INFINITE
            mainBinding.libUserActivityCardPackagesLoading.playAnimation()
        } else {
            mainBinding.libUserActivityCardPackagesLoading.pauseAnimation()
            mainBinding.libUserActivityCardPackagesLoading.visibility = View.GONE
        }
    }

    /**
     * 刷新数据请求
     */
    private fun requestRefresh(isLoading: Boolean? = true) {
        if (!this.networkAvailable()) {
            onFailed(FailedView.FAILED_DEFAULT)
            toast("网络不可用，请稍后再试")
        } else {
            loading(isLoading ?: true)

            queryFamilyCardRedPoint()
            requestFamilyCardSelectList()
            requestUserValueCard()
            getTotalMoney()
            familyCardEnable()
        }
    }

    private fun initFailed() {
        mainBinding.libUserActivityCardPackagesFaile.setRefreshShow(true)
        mainBinding.libUserActivityCardPackagesFaile.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                loading(true)

                queryFamilyCardRedPoint()
                requestFamilyCardSelectList()
                requestUserValueCard()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            //没有网络
            mainBinding.libUserActivityCardPackagesFaile.setFailedType(FailedView.FAILED_NET)
            headerBarBinding.libUserActivityCardPackagesHeaderAmountWhiteBg.visibility = View.VISIBLE
            toast("网络不可用，请稍后再试")
        } else {
            //有网络
            when (failType) {
                FailedView.V2_NET_FAIL -> {
                    //没有网络
                    mainBinding.libUserActivityCardPackagesFaile.setFailedType(FailedView.V2_NET_FAIL)
                    headerBarBinding.libUserActivityCardPackagesHeaderAmountWhiteBg.visibility = View.VISIBLE
                }

                FailedView.FAILED_NORMAL -> {
                    mainBinding.libUserActivityCardPackagesFaile.setFailedType(FailedView.FAILED_NORMAL)
                    headerBarBinding.libUserActivityCardPackagesHeaderAmountWhiteBg.visibility = View.GONE
                }
            }
        }
    }

    companion object {
        const val CARD_TYPE_VALUE = "valueCards"
        const val CARD_TYPE_GIFT = "giftCards"
    }
}