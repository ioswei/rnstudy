package com.sisyphe.user.activity.card.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MoneyCardViewModel
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.gaea.pojo.request.FamilyCardGiftingRequest
import com.sisyphe.gaea.pojo.request.FamilyCardOpenVerificationRequest
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getFamilyCardServiceProtocol
import com.sisyphe.toolkit.getFamilyUseRedMeProtocol
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.card.SourceType
import com.sisyphe.user.activity.card.TransparentData
import com.sisyphe.user.activity.card.ViewType
import com.sisyphe.user.activity.card.dialog.view.FamilyCardGiveDescView
import com.sisyphe.user.activity.card.dialog.view.FamilyCardGiveFrameView
import com.sisyphe.user.activity.card.dialog.view.FamilyCardGiveNotifyView
import com.sisyphe.mobile.databinding.LibUserDialogBottomSheetFamilyCardGiveBinding
import com.sisyphe.user.event.CardPackagesBindingCardEvent
import com.sisyphe.user.event.FamilyCardGiftingEvent
import org.greenrobot.eventbus.EventBus


/**
 * 亲情卡赠送弹窗
 */
class FamilyCardGiveDialog(
    private val block: (ViewType, StoredValueCardEntity?, TransparentData?) -> Unit,
    private var viewType: ViewType,
    private val sourceType: SourceType,
    private val allCardList: MutableList<StoredValueCardEntity>,
    private var transparentValue: TransparentData? = null
) : DialogFragment() {
    private val moneyCardViewModel: MoneyCardViewModel by viewModels()

    private lateinit var mCloseBlock: (ViewType, Boolean) -> Unit

    private lateinit var binding: LibUserDialogBottomSheetFamilyCardGiveBinding

    private var frameView: FamilyCardGiveFrameView? = null

    private var currentCardBean: StoredValueCardEntity? = null
    private var currentViewType: ViewType? = null

    private val selectCardList: MutableList<StoredValueCardEntity> = mutableListOf()

    private var mPhoneCode: String = ""
    private var mPhoneNum: String = ""
    private var mMoneyLimitSwitch: Boolean = false
    private var mMoneyLimitValue: String = ""

    override fun onStart() {
        super.onStart()
        //禁用点空白处关闭
        dialog?.setCancelable(true)
        dialog?.setCanceledOnTouchOutside(false)
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        // 设置动画
        dialog?.window?.setWindowAnimations(R.style.lib_user_dialog_anim_200)

        val params: WindowManager.LayoutParams? = dialog?.window?.attributes
        params?.gravity = Gravity.BOTTOM
        params?.width = resources.displayMetrics.widthPixels
        params?.height = (resources.displayMetrics.widthPixels * (732f / 375f)).toInt()
        dialog?.window?.attributes = params
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = LibUserDialogBottomSheetFamilyCardGiveBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.libUserDialogBottomSheetFamilyCardGiveTitleBarBack.visibility = View.GONE
        binding.libUserDialogBottomSheetFamilyCardGiveTitleBarClose.visibility = View.GONE

        currentViewType = viewType
        when (viewType) {
            ViewType.DescCard -> {
                //卡片描述
                binding.libUserDialogBottomSheetFamilyCardGiveTitleBarClose.visibility = View.VISIBLE
                //binding.libUserDialogBottomSheetFamilyCardGiveCardActivate.visibility = View.VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveDescContainer.apply {
                    visibility = View.VISIBLE
                    addView(context?.let { context ->
                        //描述
                        FamilyCardGiveDescView(context = context, block = {
                            // 处理(有阅读卡跳转选卡页面，没有阅读卡跳转提示页面)
                            dismiss()
                            if (allCardList.size > 0) {
                                //有卡（关闭当前弹窗，进入选卡弹窗）
                                block.invoke(ViewType.SelectCard, null, null)
                            } else {
                                //无卡,跳转没有阅读卡（关闭当前弹窗，打开没有阅读卡弹窗）
                                block.invoke(ViewType.NoCard, null, null)
                            }
                        })
                    })
                }
            }

            ViewType.NoCard -> {
                //无卡页面
                binding.libUserDialogBottomSheetFamilyCardGiveTitleBarClose.visibility = View.VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveCardActivate.visibility = View.GONE
                binding.libUserDialogBottomSheetFamilyCardGiveDescContainer.apply {
                    visibility = View.VISIBLE
                    addView(context?.let { context ->
                        //无卡
                        FamilyCardGiveNotifyView(context).apply {
                            setBlock {
                                //直接关闭，返回卡包页面
                                EventBus.getDefault().post(CardPackagesBindingCardEvent())
                                dismiss()
                            }
                        }
                    })
                }
            }

            ViewType.SelectCard -> {
                //选卡页面
                //binding.libUserDialogBottomSheetFamilyCardGiveTitleBarBack.visibility = View.VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveTitleBarClose.visibility = View.VISIBLE

                frameView = context?.let {
                    FamilyCardGiveFrameView(it, childFragmentManager, viewType, allCardList).apply {
                        if (allCardList.size > 0) {
                            //选卡页面，更新选中卡片(一般familyCardSelectList只有一条数据)
                            currentCardBean = allCardList[0]
                        }
                        setBlock { viewType, cardBean ->
                            //选卡页面，更新编辑卡片
                            //block.invoke(viewType, cardBean, null)
                            //currentCardBean = cardBean
                            cardBean?.let { bean -> switchUIView(switchViewType = viewType, cardBean = bean) }
                        }
                    }
                }
            }

            ViewType.WriteCard -> {
                //填写信息
                if (sourceType == SourceType.CARD_PACKAGE) {
                    binding.libUserDialogBottomSheetFamilyCardGiveTitleBarBack.visibility = View.VISIBLE
                }
                binding.libUserDialogBottomSheetFamilyCardGiveTitleBarClose.visibility = View.VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveAgreementContainer.visibility = View.VISIBLE
                dataShow2Editor()
                frameView = context?.let {
                    FamilyCardGiveFrameView(it, childFragmentManager, viewType, allCardList, transparentValue).apply {
                        if (allCardList.size > 0) {
                            //填写信息页面，更新选中卡片（一般familyCardSelectList只有一条数据）
                            currentCardBean = allCardList[0]
                        }
                        setInputBlock { phoneCode, phoneNum, moneyLimitSwitch, moneyLimitValue ->
                            //填写信息页面，填写卡片信息实时回调
                            mPhoneCode = phoneCode
                            mPhoneNum = phoneNum
                            mMoneyLimitSwitch = moneyLimitSwitch
                            mMoneyLimitValue = moneyLimitValue

                            verificationCardEnable()
                        }
                        setBlock { viewType, cardBean ->
                            //填写信息页面，更新编辑卡片（一般familyCardSelectList只有一条数据）
                            currentCardBean = cardBean
                            block.invoke(viewType, cardBean, null)
                            //dismiss()
                        }
                    }
                }

            }

            /*
            ViewType.VerifyPayPassword -> {
                //验证密码
                binding.libUserDialogBottomSheetFamilyCardGiveTitleBarBack.visibility = View.VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveTitleBarClose.visibility = View.VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveAgreementContainer.visibility = View.GONE
                frameView = context?.let {
                    FamilyCardGiveFrameView(it, childFragmentManager, viewType, allCardList).apply {
                        if (allCardList.size > 0) {
                            //验证码页面，更新选中卡片（一般allCardList只有一条数据）
                            currentCardBean = allCardList[0]
                        }

                        setInputBlock { password, _, _, _ ->
                            if (transparentValue != null) {
                                transparentValue?.password = password
                                requestFamilyCardGifting(ViewType.SHARE, currentCardBean)
                            }
                        }
                        setBlock { viewType, cardBean ->
                            //验证码页面，更新编辑卡片
                            currentCardBean = cardBean
                            block.invoke(viewType, cardBean, null)
                            //dismiss()
                        }
                    }
                }
            }
             */

            else -> {
            }
        }

        binding.libUserDialogBottomSheetFamilyCardGiveBindContainer.apply {
            if (frameView != null) {
                visibility = View.VISIBLE
                addView(
                    //选卡
                    frameView
                )
            }
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        binding.libUserDialogBottomSheetFamilyCardGiveTitleBarBack.setRepeatClickListener {
            when (currentViewType) {
                ViewType.WriteCard -> {
                    currentCardBean?.let { cardBean ->
                        switchUIView(switchViewType = ViewType.SelectCard, cardBean = cardBean, isBack = true)
                    }
                }

                ViewType.VerifyPayPassword -> {
                    currentCardBean?.let { cardBean ->
                        switchUIView(switchViewType = ViewType.WriteCard, cardBean = cardBean, transparentData = transparentValue, isBack = true)
                    }
                }

                else -> {
                    //返回
                    dismiss()
                }
            }
        }
        binding.libUserDialogBottomSheetFamilyCardGiveTitleBarClose.setRepeatClickListener {
            //关闭弹窗
            if (
                viewType == ViewType.NoCard
                || viewType == ViewType.DescCard
                || viewType == ViewType.SelectCard
            ) {
                dismiss()
            } else {
                mCloseBlock.invoke(viewType, true)
            }
        }

        /*
        binding.libUserDialogBottomSheetFamilyCardGiveCardActivate.setRepeatClickListener {
            // 处理(有阅读卡跳转选卡页面，没有阅读卡跳转提示页面)
            dismiss()
            if (allCardList.size > 0) {
                //有卡（关闭当前弹窗，进入选卡弹窗）
                block.invoke(ViewType.SelectCard, null, null)
            } else {
                //无卡,跳转没有阅读卡（关闭当前弹窗，打开没有阅读卡弹窗）
                block.invoke(ViewType.NoCard, null, null)
            }
        }
         */

        binding.libUserDialogBottomSheetFamilyCardGiveAgreementCheck.setOnCheckedChangeListener { _, isChecked ->
            verificationCardEnable()
        }
        binding.libUserDialogBottomSheetFamilyCardGiveAgreementCommit.setRepeatClickListener {
            // 跳转验证支付密码弹窗
            currentCardBean?.let { bean -> requestFamilyCardOpenVerification(ViewType.VerifyPayPassword, bean) }
        }
        binding.libUserDialogBottomSheetFamilyCardGiveAgreementContent.setRepeatClickListener {
            //WebsiteActivity 页面跳转(西西弗亲情卡服务协议)
            ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "西西弗亲情卡服务协议")
                .withString(CommonConstant.BundleKey.TURN_URL, getFamilyCardServiceProtocol())
                .navigation()
        }

        binding.libUserDialogBottomSheetFamilyCardGiveBottomRead.setRepeatClickListener {
            //WebsiteActivity 页面跳转(亲情卡使用说明)
            ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "亲情卡使用说明")
                .withString(CommonConstant.BundleKey.TURN_URL, getFamilyUseRedMeProtocol())
                .navigation()
        }

    }


    /**
     * 选卡领卡步奏页面内部切换
     * @param switchViewType
     * @param cardBean
     * @param transparentData
     * @param isBack
     */
    private fun switchUIView(switchViewType: ViewType, cardBean: StoredValueCardEntity, transparentData: TransparentData? = null, isBack: Boolean = false) {
        currentCardBean = cardBean
        currentViewType = switchViewType
        transparentValue = transparentData

        when (switchViewType) {
            ViewType.SelectCard -> {
                //选卡页面
                binding.libUserDialogBottomSheetFamilyCardGiveTitleBarBack.visibility = View.GONE
                binding.libUserDialogBottomSheetFamilyCardGiveTitleBarClose.visibility = View.VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveAgreementContainer.visibility = View.GONE

                frameView?.apply {
                    //更新改变UI
                    switchView(viewType = switchViewType, selectList = allCardList, selectCardBean = cardBean, isBack = isBack)
                    //监听界面输入实时变化
                    setInputBlock { phoneCode, phoneNum, moneyLimitSwitch, moneyLimitValue ->
                        //填写信息页面，填写卡片信息实时回调
                        mPhoneCode = phoneCode
                        mPhoneNum = phoneNum
                        mMoneyLimitSwitch = moneyLimitSwitch
                        mMoneyLimitValue = moneyLimitValue

                        verificationCardEnable()
                    }
                }
            }

            ViewType.WriteCard -> {
                //选卡页面，卡片编辑
                //内部切换到编辑页面
                selectCardList.clear()
                cardBean.let { bean -> selectCardList.add(bean) }

                binding.libUserDialogBottomSheetFamilyCardGiveTitleBarBack.apply {
                    visibility = if (sourceType == SourceType.CARD_PACKAGE) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
                binding.libUserDialogBottomSheetFamilyCardGiveTitleBarClose.visibility = View.VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveAgreementContainer.visibility = View.VISIBLE
                if (!isBack) {
                    binding.libUserDialogBottomSheetFamilyCardGiveAgreementCheck.isChecked = false
                }
                frameView?.apply {
                    //更新改变UI
                    switchView(viewType = switchViewType, selectList = selectCardList, selectCardBean = cardBean, isBack = isBack)
                    //监听界面输入实时变化
                    setInputBlock { phoneCode, phoneNum, moneyLimitSwitch, moneyLimitValue ->
                        //填写信息页面，填写卡片信息实时回调
                        mPhoneCode = phoneCode
                        mPhoneNum = phoneNum
                        mMoneyLimitSwitch = moneyLimitSwitch
                        mMoneyLimitValue = moneyLimitValue

                        verificationCardEnable()
                    }
                }
                dataShow2Editor()
            }

            ViewType.VerifyPayPassword -> {
                //选卡页面，卡片赠卡密码
                //内部切换到编辑页面
                selectCardList.clear()
                cardBean.let { bean -> selectCardList.add(bean) }

                binding.libUserDialogBottomSheetFamilyCardGiveTitleBarBack.visibility = View.VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveTitleBarClose.visibility = View.VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveAgreementContainer.visibility = View.GONE
                frameView?.apply {
                    //更新改变UI
                    switchView(viewType = switchViewType, selectList = selectCardList, selectCardBean = cardBean, isBack = isBack)
                    //监听界面输入实时变化
                    setInputBlock { password, _, _, _ ->
                        if (transparentValue != null) {
                            transparentValue?.password = password
                            requestFamilyCardGifting(ViewType.SHARE, currentCardBean)
                        }
                    }

                }
            }

            else -> {}
        }
    }

    /**
     * 数据回显-领卡信息编辑
     */
    private fun dataShow2Editor() {
        if (transparentValue?.isEchoShow == true) {
            //填写信息页面，填写卡片信息实时回调(由于block未初始化，这里手动赋回显数据值)
            mPhoneCode = transparentValue?.phoneAreaCode ?: ""
            mPhoneNum = transparentValue?.phone ?: ""

            val moneyLimitValue = transparentValue?.dailyLimitAmount ?: "0.00"
            if (moneyLimitValue == "0" || moneyLimitValue == "0.0" || moneyLimitValue == "0.00") {
                mMoneyLimitSwitch = false
                mMoneyLimitValue = ""
            } else {
                mMoneyLimitSwitch = true
                mMoneyLimitValue = moneyLimitValue
            }

            binding.libUserDialogBottomSheetFamilyCardGiveAgreementCheck.isChecked = true

            binding.libUserDialogBottomSheetFamilyCardGiveAgreementCommit.isEnabled = true
            binding.libUserDialogBottomSheetFamilyCardGiveAgreementCommit.setBackgroundResource(R.drawable.lib_framework_shape_green_radius_4_commit)
        }
    }

    /**
     * 数据更新后刷新界面
     */
    fun setUpdateBinding(selectList: MutableList<StoredValueCardEntity>) {
        allCardList.clear()
        allCardList.addAll(selectList)
        when (viewType) {
            ViewType.SelectCard -> {
                //选卡页面
                frameView?.setUpdateBinding(viewType = viewType, selectList = selectList)
            }


            else -> {}
        }
    }

    /**
     * 关闭按钮回调
     */
    fun setCloseBlock(block: (ViewType, Boolean) -> Unit) {
        mCloseBlock = block
    }

    /**
     * 校验卡片同意协议并赠卡
     */
    private fun verificationCardEnable() {
        //协议是否勾选
        val isAgreementChecked = binding.libUserDialogBottomSheetFamilyCardGiveAgreementCheck.isChecked

        binding.libUserDialogBottomSheetFamilyCardGiveAgreementCommit.apply {
            if (mMoneyLimitSwitch && mMoneyLimitValue != "" && isAgreementChecked && mPhoneNum != "") {
                binding.libUserDialogBottomSheetFamilyCardGiveAgreementCommit.isEnabled = true
                binding.libUserDialogBottomSheetFamilyCardGiveAgreementCommit.setBackgroundResource(R.drawable.lib_framework_shape_green_radius_4_commit)
            } else if (!mMoneyLimitSwitch && isAgreementChecked && mPhoneNum != "") {
                binding.libUserDialogBottomSheetFamilyCardGiveAgreementCommit.isEnabled = true
                binding.libUserDialogBottomSheetFamilyCardGiveAgreementCommit.setBackgroundResource(R.drawable.lib_framework_shape_green_radius_4_commit)
            } else {
                binding.libUserDialogBottomSheetFamilyCardGiveAgreementCommit.isEnabled = false
                binding.libUserDialogBottomSheetFamilyCardGiveAgreementCommit.setBackgroundResource(R.drawable.lib_framework_shape_gray_radius_4_commit)
            }
        }

    }


    /**
     * 亲情卡-开卡前校验
     * @param viewType 跳转页面类型（非当前页面类型）
     */
    private fun requestFamilyCardOpenVerification(viewType: ViewType, cardBean: StoredValueCardEntity) {
        if (mMoneyLimitValue != "" && mMoneyLimitValue.toDouble() > 5000) {
            context?.toast("每日消费限额不能超过 5000 元")
            return
        }
        moneyCardViewModel.familyCardOpenVerification(
            FamilyCardOpenVerificationRequest(
                certificateCode = cardBean.certificateCode ?: "",
                dailyLimitAmount = mMoneyLimitValue,
                phone = mPhoneNum,
                phoneAreaCode = dealPhoneCode(mPhoneCode)
            )
        ).observe(this) {
            val transparentData = TransparentData(
                certificateCode = cardBean.certificateCode ?: "",
                dailyLimitAmount = mMoneyLimitValue,
                phone = mPhoneNum,
                phoneAreaCode = dealPhoneCode(mPhoneCode),
            )
            if (it.response != null) {
                //校验成功
                //dismiss()
                //block.invoke(viewType, cardBean, transparentData)

                //更新改变UI
                switchUIView(switchViewType = viewType, cardBean = cardBean, transparentData = transparentData)
            } else if (it.errorResponse != null) {
                context?.toast(it.errorResponse?.errorMessage)
            }
        }
    }


    /**
     * 亲情卡-开卡赠送亲情卡
     * @param viewType 跳转页面类型（非当前页面类型）
     */
    private fun requestFamilyCardGifting(viewType: ViewType, cardBean: StoredValueCardEntity?) {
        moneyCardViewModel.familyCardGifting(
            FamilyCardGiftingRequest(
                certificateCode = transparentValue?.certificateCode ?: "",
                dailyLimitAmount = transparentValue?.dailyLimitAmount,
                phone = transparentValue?.phone ?: "",
                phoneAreaCode = transparentValue?.phoneAreaCode ?: "0086",//dealPhoneCode(transparentValue?.phoneAreaCode ?: "+86"),
                password = transparentValue?.password ?: ""
            )
        ).observe(this) {
            if (it.response != null) {
                val transparentData = TransparentData(
                    expirationTimeStamp = it.response?.data?.expirationTimeStamp ?: 0L,
                    shareUrl = it.response?.data?.url ?: "",
                    cardCoverUrl = it.response?.data?.frontImgAddr ?: "",
                    name = it.response?.data?.name ?: "",
                    nickName = it.response?.data?.nickName ?: "",
                )
                EventBus.getDefault().post(FamilyCardGiftingEvent())
                block.invoke(viewType, cardBean, transparentData)
            } else if (it.errorResponse != null) {
                frameView?.setPasswordErrorNotify(true, it.errorResponse?.errorMessage ?: "")
            }

        }
    }

    /**
     * 处理手机区号
     */
    private fun dealPhoneCode(normalPhoneCode: String): String {
        var code = PhoneAreaCode.MAINLAND
        when {
            PhoneAreaCode.MAINLAND.alias == normalPhoneCode -> {
                code = PhoneAreaCode.MAINLAND
            }

            PhoneAreaCode.HK.alias == normalPhoneCode -> {
                code = PhoneAreaCode.HK
            }

            PhoneAreaCode.MACAO.alias == normalPhoneCode -> {
                code = PhoneAreaCode.MACAO
            }

            PhoneAreaCode.TAIWAN.alias == normalPhoneCode -> {
                code = PhoneAreaCode.TAIWAN
            }
        }
        return code.code
    }
}