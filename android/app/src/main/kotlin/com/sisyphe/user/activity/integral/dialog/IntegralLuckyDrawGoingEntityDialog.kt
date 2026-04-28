package com.sisyphe.user.activity.integral.dialog

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.UserViewModel
import com.pocket.doraemon.screenHeight
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.AddressSelectedEvent
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.request.UserLuckyDrawConfirmAddressRequest
import com.sisyphe.gaea.pojo.response.LuckyDrawResponse
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.mobile.tool.PhoneNumUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogIntegralLuckyDrawGoingEntityBinding
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import kotlin.math.roundToInt


/**
 * 抽奖弹窗-实物奖品
 */
class IntegralLuckyDrawGoingEntityDialog(
    private val mLuckyDrawBean: LuckyDrawResponse.DataBean,
    private val mDefaultAddressBean: UserAddressListResponseX.DataBean?
) : BaseDialogFragment() {
    private val userViewModel: UserViewModel by viewModels()

    private var binding: LibUserDialogIntegralLuckyDrawGoingEntityBinding? = null
    private var scrollViewHeight = 0
    private var extViewHeight = 0

    private var addressBean: UserAddressListResponseX.DataBean? = null
    override fun onStart() {
        super.onStart()
        if (dialog != null && dialog?.window != null) {
            dialog?.window?.setWindowAnimations(0)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibUserDialogIntegralLuckyDrawGoingEntityBinding.inflate(inflater)
        return binding?.root
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getAnimationRes(): Int {
        return 0
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        updateUI()
        binding?.libUserDialogIntegralLuckyDrawGoingEntityTransparent?.setOnClickListener { dismiss() }
        //初始化窗口高度
        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterContent?.viewTreeObserver?.addOnGlobalLayoutListener(
            object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    val topViewHeight =
                        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgTop?.height ?: 0
                    val contentViewHeight =
                        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterContent?.height
                            ?: 0
                    extViewHeight = binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddress?.height ?: 0
                    scrollViewHeight =
                        if ((topViewHeight + contentViewHeight) > screenHeight) {
                            (screenHeight * 0.8f).roundToInt() - topViewHeight
                        } else {
                            contentViewHeight
                        }

                    binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenter?.layoutParams?.height =
                        scrollViewHeight

                    binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenter?.requestLayout()

                    binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterContent?.viewTreeObserver?.removeOnGlobalLayoutListener(
                        this
                    )
                }

            })


        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterExt?.apply {
            setRepeatClickListener {
                binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddress.apply {
                    if (this?.isVisible == true) {
                        this.visibility = View.GONE

                        val drawable = ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_user_integral_action_lucky_entity_arrow_down,
                            null
                        )
                        drawable?.setBounds(0, 0, drawable.minimumWidth, drawable.minimumHeight)
                        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterExt?.setCompoundDrawables(
                            null,
                            drawable,
                            null,
                            null
                        )
                        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterExt?.text =
                            "展开以确认收货地址"

                        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenter?.layoutParams?.height =
                            scrollViewHeight - extViewHeight
                    } else {
                        this?.visibility = View.VISIBLE

                        val drawable = ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_user_integral_action_lucky_entity_arrow_top, null
                        )
                        drawable?.setBounds(0, 0, drawable.minimumWidth, drawable.minimumHeight)
                        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterExt?.setCompoundDrawables(
                            null,
                            drawable,
                            null,
                            null
                        )
                        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterExt?.text = "收起"


                        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenter?.layoutParams?.height =
                            scrollViewHeight
                    }
                }
            }
        }

        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddressUpdate?.setRepeatClickListener {
            // 地址管理页面
            ARouter.getInstance().build(Router.ActivityScope.addressManagerAct)
                .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, true)
                .withBoolean(CommonConstant.BundleKey.SIMPLE_SELECT, false)
                .withBoolean(CommonConstant.BundleKey.IS_LUCKY_DRAW, true)
                .withString(CommonConstant.BundleKey.ADDRESSID, addressBean?.addressId)
                .navigation()
        }
        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterCommit?.setRepeatClickListener {
            // 抽奖信息提交
            requestAddressCommit()
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is AddressSelectedEvent -> {
                val currentAddressBean = event.addressBean
                val addressBeans = event.addressBeans

                if (currentAddressBean != null) {
                    //点击选择
                    updateAddressUI(currentAddressBean)
                } else {
                    val resultAddressBean = if (addressBeans.size == 0) {
                        //没有数据
                        null
                    } else if (diffAddressBean(addressBeans) != null) {
                        //查询旧地址是否存在
                        diffAddressBean(addressBeans)
                    } else {
                        //判断当前地址数据是否正常，不正常则展示默认或者第一条数据
                        getDefaultAddressBean(addressBeans)
                    }
                    updateAddressUI(resultAddressBean)
                }
            }
        }
    }

    override fun onDestroy() {
        binding = null
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onDestroy()
    }

    /**
     * 获取默认地址信息
     */
    private fun getDefaultAddressBean(addressBeans: MutableList<UserAddressListResponseX.DataBean>): UserAddressListResponseX.DataBean? {
        var defaultAddressBean: UserAddressListResponseX.DataBean? = null
        addressBeans.forEach { bean ->
            if (bean.isDefault == 1) {
                defaultAddressBean = bean
                return@forEach
            }
        }
        if (defaultAddressBean == null && addressBeans.size > 0) {
            defaultAddressBean = addressBeans[0]
        }

        return defaultAddressBean
    }

    /**
     * 查询相同地址
     */
    private fun diffAddressBean(addressBeans: MutableList<UserAddressListResponseX.DataBean>): UserAddressListResponseX.DataBean? {
        val oldAddressId = addressBean?.addressId
        addressBeans.forEach { bean ->
            if (oldAddressId == bean.addressId) {
                return bean
            }
        }
        return null
    }

    /**
     * 提交中奖收货信息
     */
    private fun requestAddressCommit() {
        val defaultAddress =
            addressBean?.provinceName + addressBean?.cityName + addressBean?.areaName + addressBean?.address
        val consigneeName = addressBean?.addressee ?: ""
        val areaCodeVal = PhoneNumUtils.switchAreaCode(addressBean?.areaCode)
        val consigneeTel = areaCodeVal + " " + addressBean?.telephone
        val recordId = mLuckyDrawBean.recordId + ""

        val request = UserLuckyDrawConfirmAddressRequest(
            consigneeAddress = defaultAddress,
            consigneeName = consigneeName,
            consigneeTel = consigneeTel,
            recordId = recordId,
            addressDetail = addressBean?.address,
            cityCode = "${addressBean?.cityId}",
            cityName = addressBean?.cityName,
            consignee = addressBean?.addressee,
            consigneePhone = addressBean?.telephone,
            consigneePhoneAreaCode = addressBean?.areaCode,
            districtCode = "${addressBean?.areaId}",
            districtName = addressBean?.areaName,
            provinceCode = "${addressBean?.provinceId}",
            provinceName = addressBean?.provinceName,
            receiptLongitude = addressBean?.lng ?: 0.0,
            receiptLatitude = addressBean?.lat ?: 0.0,
        )
        userViewModel.luckyDrawConfirmAddress(request).observe(this) {
            if (it.response != null) {
                activity?.toast("提交成功")
                dismiss()
            } else if (it.errorResponse != null) {
                activity?.toast(it.errorResponse?.errorMessage)
            }
        }
    }

    /**
     * 更新奖品信息
     */
    private fun updatePrizeUI(
        drawableTop: Drawable,
        drawableTopDiv: Drawable,
        centerRid: Int,
        drawableBottom: Drawable,
        drawBean: LuckyDrawResponse.DataBean
    ) {
        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgTop?.setImageDrawable(drawableTop)
        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgTopTitleDiv?.setImageDrawable(
            drawableTopDiv
        )
        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenter?.setBackgroundResource(centerRid)
        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgBottom?.setImageDrawable(drawableBottom)
        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterTitle?.text =
            drawBean.name
        if ("" != drawBean.hitShow) {
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterDesc?.visibility =
                View.VISIBLE
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterDescImage?.visibility =
                View.VISIBLE
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterDesc?.text =
                drawBean.hitShow
        } else {
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterDesc?.visibility =
                View.GONE
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterDescImage?.visibility =
                View.GONE
        }
        binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterCoverImage?.loadSrcImage(
            url = drawBean.imgUrl,
            errorResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld,
            placeResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld
        )
    }

    /**
     * 更新地址信息
     */
    private fun updateAddressUI(defaultAddressBean: UserAddressListResponseX.DataBean?) {
        addressBean = defaultAddressBean
        // 更新收货地址
        if (defaultAddressBean == null) {
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddressContent?.visibility =
                View.INVISIBLE
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddressEmpty?.visibility =
                View.VISIBLE

            //新增地址、修改地址切换
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddressUpdateAdd?.visibility =
                View.VISIBLE
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddressUpdateChange?.visibility =
                View.GONE

            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterCommit?.setBackgroundResource(
                R.drawable.lib_framework_shape_gray_button_bg
            )
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterCommit?.setTextColor(
                android.graphics.Color.parseColor(
                    "#7A7A7A"
                )
            )
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterCommit?.isEnabled = false
        } else {
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddressContent?.visibility =
                View.VISIBLE
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddressEmpty?.visibility =
                View.GONE

            //新增地址、修改地址切换
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddressUpdateAdd?.visibility =
                View.GONE
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddressUpdateChange?.visibility =
                View.VISIBLE

            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterCommit?.setBackgroundResource(
                R.drawable.lib_framework_shape_green_button_bg
            )
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterCommit?.setTextColor(
                android.graphics.Color.parseColor(
                    "#FFFFFF"
                )
            )
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterCommit?.isEnabled = true

            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddressConsigneeName?.text =
                defaultAddressBean.addressee
            val length: Int = defaultAddressBean.telephone.length
            if (defaultAddressBean.telephone.length > 10) {
                // 地址管理列表区号
                val areaCodeVal = PhoneNumUtils.switchAreaCode(defaultAddressBean.areaCode)
                binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddressConsigneePhoneNumber?.text =
                    "$areaCodeVal " + defaultAddressBean.telephone.substring(
                        0,
                        3
                    ) + "****" + defaultAddressBean.telephone.substring(7, length)
            }
            val defaultAddress =
                defaultAddressBean.provinceName + defaultAddressBean.cityName + defaultAddressBean.areaName + defaultAddressBean.address
            binding?.libUserDialogIntegralLuckyDrawGoingEntityBgCenterAddressConsigneeDetailName?.text =
                defaultAddress
        }
    }

    /**
     * 数据更新
     */
    private fun updateUI() {
        updateAddressUI(mDefaultAddressBean)
        when (mLuckyDrawBean.prizeGrade?.value) {
            "ONE" -> {
                //一等奖（红色）
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_user_integral_action_lucky_dialog_bg_top_red,
                    null
                )?.let { drawableTop ->
                    ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_user_integral_action_lucky_dialog_title_bg_red,
                        null
                    )?.let { drawableTopDiv ->
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_user_integral_action_lucky_dialog_bg_bottom_red,
                            null
                        )?.let { drawableBottom ->
                            updatePrizeUI(
                                drawableTop = drawableTop,
                                drawableTopDiv = drawableTopDiv,
                                centerRid = R.drawable.lib_user_integral_action_lucky_dialog_bg_center_red,
                                drawableBottom = drawableBottom,
                                drawBean = mLuckyDrawBean
                            )
                        }
                    }
                }
                binding?.libUserDialogIntegralLuckyDrawGoingEntityBgTopTitle?.setTextColor(Color.parseColor("#6D0000"))
            }

            "TWO" -> {
                //二等奖（橙黄色）
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_user_integral_action_lucky_dialog_bg_top_orange,
                    null
                )?.let { drawableTop ->
                    ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_user_integral_action_lucky_dialog_title_bg_orange,
                        null
                    )?.let { drawableTopDiv ->
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_user_integral_action_lucky_dialog_bg_bottom_orange,
                            null
                        )?.let { drawableBottom ->
                            updatePrizeUI(
                                drawableTop = drawableTop,
                                drawableTopDiv = drawableTopDiv,
                                centerRid = R.drawable.lib_user_integral_action_lucky_dialog_bg_center_orange,
                                drawableBottom = drawableBottom,
                                drawBean = mLuckyDrawBean
                            )
                        }
                    }
                }
                binding?.libUserDialogIntegralLuckyDrawGoingEntityBgTopTitle?.setTextColor(Color.parseColor("#542F00"))
            }

            "THREE" -> {
                //三等奖（绿色）
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_user_integral_action_lucky_dialog_bg_top_green,
                    null
                )?.let { drawableTop ->
                    ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_user_integral_action_lucky_dialog_title_bg_green,
                        null
                    )?.let { drawableTopDiv ->
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_user_integral_action_lucky_dialog_bg_bottom_green,
                            null
                        )?.let { drawableBottom ->
                            updatePrizeUI(
                                drawableTop = drawableTop,
                                drawableTopDiv = drawableTopDiv,
                                centerRid = R.drawable.lib_user_integral_action_lucky_dialog_bg_center_green,
                                drawableBottom = drawableBottom,
                                drawBean = mLuckyDrawBean
                            )
                        }
                    }
                }
                binding?.libUserDialogIntegralLuckyDrawGoingEntityBgTopTitle?.setTextColor(Color.parseColor("#053C25"))
            }

            else -> {
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_user_integral_action_lucky_dialog_bg_top_green,
                    null
                )?.let { drawableTop ->
                    ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_user_integral_action_lucky_dialog_title_bg_green,
                        null
                    )?.let { drawableTopDiv ->
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_user_integral_action_lucky_dialog_bg_bottom_green,
                            null
                        )?.let { drawableBottom ->
                            updatePrizeUI(
                                drawableTop = drawableTop,
                                drawableTopDiv = drawableTopDiv,
                                centerRid = R.drawable.lib_user_integral_action_lucky_dialog_bg_center_green,
                                drawableBottom = drawableBottom,
                                drawBean = mLuckyDrawBean
                            )
                        }
                    }
                }
                binding?.libUserDialogIntegralLuckyDrawGoingEntityBgTopTitle?.setTextColor(Color.parseColor("#053C25"))
            }
        }
    }
}