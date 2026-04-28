package com.sisyphe.user.activity.card.dialog.view

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.NumericalCovertUtil
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.card.TransparentData
import com.sisyphe.user.activity.card.ViewType
import com.sisyphe.mobile.databinding.LibUserDialogBottomSheetFamilyCardGiveFrameBinding
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import dagger.hilt.android.AndroidEntryPoint

/**
 * 赠送亲情卡框架
 */
@AndroidEntryPoint
class FamilyCardGiveFrameView(
    context: Context,
    val fragmentManager: FragmentManager,
    var viewType: ViewType,
    private val familyCardSelectList: MutableList<StoredValueCardEntity>,
    private val transparentValue: TransparentData? = null
) : ConstraintLayout(context) {
    private lateinit var mBlock: (ViewType, StoredValueCardEntity?) -> Unit
    private var mInputBlock: ((String, String, Boolean, String) -> Unit)? = null

    var binding = LibUserDialogBottomSheetFamilyCardGiveFrameBinding.inflate(LayoutInflater.from(context), this, true)

    private var presentView: FamilyCardGiveFramePresentView? = null
    private var writeView: FamilyCardGiveFrameWriteView? = null
    private var passwordView: FamilyCardGiveFramePasswordView? = null


    private val bannerList = ArrayList<BannerInfo>()

    //当前选中卡片
    private var currentSelectCard: StoredValueCardEntity? = null

    private val familyCardList: MutableList<StoredValueCardEntity> = mutableListOf()

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        familyCardList.clear()
        familyCardList.addAll(familyCardSelectList)
        initView()
    }

    private fun initView() {
        binding.libUserDialogBottomSheetFamilyCardGiveFrameFrameCardCountContainer.visibility = GONE
        when (viewType) {
            ViewType.SelectCard -> {
                //选卡
                if (presentView == null) {
                    presentView = FamilyCardGiveFramePresentView(context, block = {
                        // 选卡，跳转填写信息页（Dialog）
                        val quantity = currentSelectCard?.availableFamilyQuantity ?: 0
                        if (quantity > 0) {
                            mBlock.invoke(ViewType.WriteCard, currentSelectCard)
                        } else {
                            context.toast("每张阅读卡最多赠送3张亲情卡")
                        }

                    })
                }
                binding.libUserDialogBottomSheetFamilyCardGiveFrameFrameCardCountContainer.visibility = View.VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveFrameCardContentContainer.addView(presentView)
            }

            ViewType.WriteCard -> {
                //填写信息
                if (writeView == null) {
                    writeView = FamilyCardGiveFrameWriteView(
                        context = context,
                        fragmentManager = fragmentManager,
                        transparentValue = transparentValue,
                        block = { phoneCode, phoneNum, moneyLimitSwitch, moneyLimitValue ->
                            // 填写信息，跳转验证支付密码页（Dialog）
                            //mBlock.invoke(ViewType.VerifyPayPassword, currentSelectCard)
                            if (mInputBlock != null) {
                                mInputBlock?.invoke(phoneCode, phoneNum, moneyLimitSwitch, moneyLimitValue)
                            }
                        }
                    )
                }
                binding.libUserDialogBottomSheetFamilyCardGiveFrameFrameCardCountContainer.visibility = View.VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveFrameCardContentContainer.addView(
                    writeView
                )
            }

            /*
            ViewType.VerifyPayPassword -> {
                //验证支付密码
                if (passwordView == null) {
                    passwordView = FamilyCardGiveFramePasswordView(
                        context,
                        block = { password ->
                            // 提交验证密码
                            if (mInputBlock != null) {
                                mInputBlock?.invoke(password, "", false, "")
                            }
                        }
                    )
                }
                binding.libUserDialogBottomSheetFamilyCardGiveFrameCardContentContainer.addView(
                    passwordView
                )
            }
             */

            else -> {}
        }

        binding.libUserDialogBottomSheetFamilyCardGiveFrameCardRecord.setRepeatClickListener {
            //跳转阅读记录页(Activity)
            ARouter.getInstance()
                .build(Router.ActivityScope.familyCardRecord)
                .withString(CommonConstant.BundleKey.CODE, currentSelectCard?.certificateCode)
                .navigation()
        }

        bindingView(bannerList = convertInternalData(familyCardList), selectCardBean = null)
    }

    fun setUpdateBinding(viewType: ViewType? = null, selectList: MutableList<StoredValueCardEntity>) {
        if (viewType != null) {
            this.viewType = viewType
        }
        familyCardList.clear()
        familyCardList.addAll(selectList)
        if (viewType == ViewType.SelectCard) {
            //仅做选中页面更新
            familyCardSelectList.clear()
            familyCardSelectList.addAll(selectList)
        }
        convertInternalData(familyCardList)

        when (viewType) {
            ViewType.SelectCard -> {

                val selectBeans = familyCardList.filter { it.certificateCode == currentSelectCard?.certificateCode }

                if (selectBeans.isNotEmpty()) {
                    currentSelectCard = selectBeans[0]
                    val quantity = currentSelectCard?.availableFamilyQuantity ?: 0
                    binding.libUserDialogBottomSheetFamilyCardGiveFrameCardCountValue.text = "$quantity"

//                    presentView?.setEnable(quantity > 0)
                }

            }

            else -> {}
        }
    }

    fun switchView(
        viewType: ViewType? = null,
        selectList: MutableList<StoredValueCardEntity>,
        selectCardBean: StoredValueCardEntity,
        isBack: Boolean = false
    ) {
        binding.libUserDialogBottomSheetFamilyCardGiveFrameFrameCardCountContainer.visibility = GONE
        when (viewType) {
            ViewType.SelectCard -> {
                //选卡
                familyCardList.clear()
                familyCardList.addAll(familyCardSelectList)
                if (!isBack) {
                    if (presentView == null) {
                        presentView = FamilyCardGiveFramePresentView(
                            context,
                            block = {
                                // 选卡，跳转填写信息页（Dialog）
                                val quantity = currentSelectCard?.availableFamilyQuantity ?: 0
                                if (quantity > 0) {
                                    mBlock.invoke(ViewType.WriteCard, currentSelectCard)
                                } else {
                                    context.toast("每张阅读卡最多赠送3张亲情卡")
                                }
                            }
                        )
                    }
                } else {
                    currentSelectCard = selectCardBean
                }
                binding.libUserDialogBottomSheetFamilyCardGiveFrameFrameCardCountContainer.visibility = VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveFrameCardContentContainer.apply {
                    removeAllViews()
                    addView(presentView)
                }
            }

            ViewType.WriteCard -> {
                //填写信息
                familyCardList.clear()
                familyCardList.addAll(selectList)
                if (!isBack) {
                    if (writeView == null) {
                        writeView = FamilyCardGiveFrameWriteView(
                            context = context,
                            fragmentManager = fragmentManager,
                            transparentValue = transparentValue,
                            block = { phoneCode, phoneNum, moneyLimitSwitch, moneyLimitValue ->
                                // 填写信息，跳转验证支付密码页（Dialog）
                                //mBlock.invoke(ViewType.VerifyPayPassword, currentSelectCard)
                                if (mInputBlock != null) {
                                    mInputBlock?.invoke(phoneCode, phoneNum, moneyLimitSwitch, moneyLimitValue)
                                }
                            }
                        )
                    } else {
                        writeView?.resetData()
                    }
                }
                binding.libUserDialogBottomSheetFamilyCardGiveFrameFrameCardCountContainer.visibility = VISIBLE
                binding.libUserDialogBottomSheetFamilyCardGiveFrameCardContentContainer.apply {
                    removeAllViews()
                    addView(writeView)
                }
            }

            ViewType.VerifyPayPassword -> {
                //验证支付密码
                familyCardList.clear()
                familyCardList.addAll(selectList)
                if (!isBack) {
                    if (passwordView == null) {
                        passwordView = FamilyCardGiveFramePasswordView(
                            context,
                            block = { password ->
                                // 提交验证密码
                                mInputBlock?.invoke(password, "", false, "")
                            }
                        )
                    } else {
                        passwordView?.resetData()
                    }
                }
                binding.libUserDialogBottomSheetFamilyCardGiveFrameCardContentContainer.apply {
                    removeAllViews()
                    addView(passwordView)
                }
            }

            else -> {}
        }

        bindingView(
            bannerList = convertInternalData(familyCardList), selectCardBean = if (isBack) {
                selectCardBean
            } else {
                null
            }
        )
    }

    /**
     * 卡片类型和选择回调
     */
    fun setBlock(block: (ViewType, StoredValueCardEntity?) -> Unit) {
        mBlock = block
    }

    /**
     * 填写卡片信息回调
     */
    fun setInputBlock(block: (String, String, Boolean, String) -> Unit) {
        mInputBlock = block
    }

    /**
     * 设置密码校验错误通知
     */
    fun setPasswordErrorNotify(isShow: Boolean, msg: String) {
        if (passwordView != null) {
            passwordView?.setCommitNotify(isShow, msg)
        }
    }

    /**
     * 处理标题
     */
    /*
    private fun dealTitle(dialog: FamilyCardGiveDialog) {
        binding.libUserDialogBottomSheetFamilyCardGiveFrameTitleBarBack.setRepeatClickListener {
            //返回
        }
        binding.libUserDialogBottomSheetFamilyCardGiveFrameTitleBarClose.setRepeatClickListener {
            //关闭弹窗
            dialog.dismiss()
        }
    }
     */


    /**
     * 绑定数据到View
     */
    private fun bindingView(bannerList: List<BannerInfo>, selectCardBean: StoredValueCardEntity?) {
        val bannerView = binding.libUserDialogBottomSheetFamilyCardGiveFrameCardBanner
        bannerView.setBannerData(R.layout.lib_user_dialog_bottom_sheet_family_card_give_banner_item, bannerList)
        //初始化第一张卡片剩余可用数量
        if (bannerList.isNotEmpty()) {
            dealSelectCard(bannerList, 0)
        }
        //加载数据
        bannerView.loadImage { _, _, view, position ->
            val bannerInfo = bannerList[position]
            val imageUrl = bannerInfo.xBannerUrl

            val balanceText = view.findViewById<TextView>(R.id.lib_user_dialog_bottom_sheet_family_card_give_banner_item_balance_value)
            val numberText = view.findViewById<TextView>(R.id.lib_user_dialog_bottom_sheet_family_card_give_banner_item_number)
            val typeText = view.findViewById<TextView>(R.id.lib_user_dialog_bottom_sheet_family_card_give_banner_item_card_type)

            val cardBalance = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                bannerInfo.banner.balance?.toDouble() ?: 0.0, 2
            )
            balanceText.text = cardBalance

            //卡号、类型脱敏
            val cardNumber = bannerInfo.banner.certificateCode
            if (cardNumber?.isNotEmpty() == true) {
                with(numberText) {
                    text = String.format("%s", cardNumber.desensitization())
                    visibility = View.VISIBLE
                }
                with(typeText) {
                    text = when (bannerInfo.banner.certificateTypeEnum) {
                        "ENTITY_CARD" -> {
                            // 实体卡
                            visibility = View.VISIBLE
                            String.format("%s", "实体卡")
                        }

                        "ELECTRONIC_CARD" -> {
                            // 电子卡
                            visibility = View.VISIBLE
                            String.format("%s", "电子卡")
                        }

                        else -> {
                            // 未知
                            visibility = View.GONE
                            ""
                        }
                    }
                }
            } else {
                numberText.visibility = View.GONE
            }

            //加载图片
            val imageView =
                view.findViewById<ImageView>(R.id.lib_user_dialog_bottom_sheet_family_card_give_banner_item_cover)
            imageView.loadSrcImage(
                url = imageUrl,
                placeResource = R.drawable.lib_framework_card_pld,
                errorResource = R.drawable.lib_framework_card_pld,
            )
        }
        bannerView.setOnPageChangeListener(object : OnPageChangeListener {
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
            }

            override fun onPageSelected(position: Int) {
                dealSelectCard(bannerList, position)
            }

            override fun onPageScrollStateChanged(state: Int) {
            }

        })
        //返回按钮中需要处理的数据
        if (selectCardBean != null) {
            val position = familyCardList.indexOfFirst { bean -> bean.certificateCode == selectCardBean.certificateCode }
            binding.libUserDialogBottomSheetFamilyCardGiveFrameCardBanner.setBannerCurrentItem(position, false)
        } else {
            //点击【赠送亲情卡】按钮，选中的卡为赠送亲情卡数>0 的第一张卡，如果都已经赠满，则按照顺序显示第一张
            val position = familyCardList.indexOfFirst { bean -> bean.availableFamilyQuantity > 0 }
            binding.libUserDialogBottomSheetFamilyCardGiveFrameCardBanner.setBannerCurrentItem(position, false)
        }
    }

    private fun dealSelectCard(bean: List<BannerInfo>, position: Int) {
        currentSelectCard = bean[position].banner
        val quantity = currentSelectCard?.availableFamilyQuantity ?: 0
        binding.libUserDialogBottomSheetFamilyCardGiveFrameCardCountValue.text = "$quantity"

//        presentView?.setEnable(quantity > 0)
    }


    /**
     * 储值卡脱敏
     */
    private fun String.desensitization(): String {
        return if (2 == this.trim().length) {
            "*${substring(1, 2)}"
        } else if (this.trim().length in 3..6) {
            "${"*".repeat(this.trim().length - 2)}${substring(this.trim().length - 2, this.trim().length)}"
        } else if (this.trim().length > 6) {
            "${"*".repeat(this.trim().length - 4)}${substring(this.trim().length - 4, this.trim().length)}"
        } else {
            this
        }
    }

    /**
     * 内部数据转换（XBanner只接受SimpleBannerInfo类型实体）
     */
    private fun convertInternalData(dataBeans: MutableList<StoredValueCardEntity>): MutableList<BannerInfo> {
        bannerList.clear()
        dataBeans.forEach { dataBean ->
            bannerList.add(
                BannerInfo(banner = dataBean)
            )
        }
        return bannerList
    }

    data class BannerInfo(val banner: StoredValueCardEntity) :
        SimpleBannerInfo() {
        override fun getXBannerUrl(): String {
            return banner.frontImgAddr ?: ""
        }
    }


}