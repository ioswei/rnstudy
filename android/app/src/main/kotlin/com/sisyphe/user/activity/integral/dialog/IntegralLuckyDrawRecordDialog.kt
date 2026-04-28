package com.sisyphe.user.activity.integral.dialog

import android.os.Bundle
import android.os.Handler
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.UserViewModel
import com.pocket.doraemon.screenWidth
import com.poseidon.Poseidon
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.AddressSelectedEvent
import com.sisyphe.framework.event.MainSwitchTabEvent
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.request.UserLuckyDrawConfirmAddressRequest
import com.sisyphe.gaea.pojo.response.LuckyDrawRecordResponse
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.im.SisypheRobotUtil
import com.sisyphe.mobile.tool.PhoneNumUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.user.activity.integral.adapter.IntegralLuckDrawRecordAdapter
import com.sisyphe.mobile.databinding.LibUserDialogIntegralLuckyDrawRecordBinding
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 奖品记录
 */
@AndroidEntryPoint
class IntegralLuckyDrawRecordDialog(val activityId: String, val activityStatus: String) :
    BaseDialogFragment() {

    private val userViewModel: UserViewModel by viewModels()

    private var binding: LibUserDialogIntegralLuckyDrawRecordBinding? = null

    private var mAdapter: IntegralLuckDrawRecordAdapter? = null

    private var mRecordBeans: MutableList<LuckyDrawRecordResponse.DataBean>? = null
    private var mCurrentEditorAddressRecordId: String? = null

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getWidth(): Int {
        return screenWidth - (38 * 2).roundPx()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibUserDialogIntegralLuckyDrawRecordBinding.inflate(inflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        mAdapter = context?.let {
            IntegralLuckDrawRecordAdapter(it) { type, bean ->
                when (type) {
                    "INTEGRAL" -> {
                        //积分明细
                        ARouter.getInstance().build(Router.ActivityScope.vipIntegralList)
                            .navigation()
                    }

                    "ELECTRONIC_CARD" -> {
                        //点击后校验该用户是否实名认证、是否同意授权储值卡功能，1）都满足：直接进入我的卡包，注意该抽奖活动页面并没有被关闭，2）不满足，点击后返回到我的tab，注意此时活动页面直接被关闭
                        requestAllowJumpValueCard()
                    }

                    "COUPON" -> {
                        //优惠券
                        val userInfo = Cache.userInfo
                        ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
                            .withString(CommonConstant.BundleKey.MEMBERCODE, userInfo?.userCode)
                            .navigation()
                    }

                    "CUSTOMER" -> {
                        //客服
                        jumpCustomer()
                    }

                    "ADDRESS_MANAGER" -> {
                        //地址管理
                        mCurrentEditorAddressRecordId = bean.id
                        jumpAddressManager()
                    }
                }

            }
        }
        binding?.libUserDialogIntegralLuckyDrawRecordRecyclerView?.apply {
            val layoutManager = LinearLayoutManager(context)
            layoutManager.orientation = LinearLayoutManager.VERTICAL
            this.layoutManager = layoutManager
            adapter = mAdapter
        }
        requestLuckyDrawRecord()

        binding?.libUserDialogIntegralLuckyDrawRecordCommit?.setRepeatClickListener { dismiss() }
    }

    private fun updateUI() {
        if (mRecordBeans != null && (mRecordBeans?.size ?: 0) > 0) {
            mRecordBeans?.let { recordBeans ->
                mAdapter?.update(
                    recordBeans = recordBeans,
                    activityStatus = activityStatus
                )
            }
        } else {
            Handler().post {
                binding?.libUserDialogIntegralLuckyDrawRecordEmptyView?.visibility = View.VISIBLE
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

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is AddressSelectedEvent -> {
                val resultAddressBean = //点击选择
                    event.addressBean
                resultAddressBean?.let { bean -> requestAddressCommit(bean) }

            }
        }
    }

    /**
     * 中奖记录
     */
    private fun requestLuckyDrawRecord() {
        userViewModel.luckyDrawRecord(activityId).observe(this) {
            mRecordBeans = it.response?.data
            updateUI()
        }
    }

    /**
     * 判断是否允许跳转储值卡
     */
    private fun requestAllowJumpValueCard() {
        userViewModel.getValueCardRecordInfo().observe(this) {
            //校验该用户是否实名认证、是否同意授权储值卡功能
            val isAllowAuthorizationCard = Poseidon.getBoolean(CommonConstant.SpKey.IS_VALUE_CARD_ALLOW) || it.response?.data == true

            val isRealNameAuth = Cache.userInfo?.realNameAuth
            val isAllow = isRealNameAuth == true && isAllowAuthorizationCard

            if (isAllow) {
                //都满足：直接进入我的卡包，注意该抽奖活动页面并没有被关闭
                requestJumpValueCard()
            } else {
                //不满足，点击后返回到我的tab，注意此时活动页面直接被关闭
                ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY).navigation()
                EventBus.getDefault().post(MainSwitchTabEvent(3))
                dismiss()
            }
        }
    }

    /**
     * 跳转储值卡
     */
    private fun requestJumpValueCard() {
        userViewModel.getValueCardSwitch().observe(this) {
            ARouter.getInstance().build(Router.ActivityScope.cardPackages)
                .withFlags(1)
                .withBoolean(CommonConstant.BundleKey.SWITCH_SHOW, it.response?.data == true)
                .navigation()
        }
    }

    /**
     * 提交中奖收货信息
     */
    private fun requestAddressCommit(addressBean: UserAddressListResponseX.DataBean) {
        val defaultAddress =
            addressBean.provinceName + addressBean.cityName + addressBean.areaName + addressBean.address
        val consigneeName = addressBean.addressee
        val areaCodeVal = PhoneNumUtils.switchAreaCode(addressBean.areaCode)
        val consigneeTel = areaCodeVal + addressBean.telephone

        val request = mCurrentEditorAddressRecordId?.let { recordId ->
            UserLuckyDrawConfirmAddressRequest(
                consigneeAddress = defaultAddress,
                consigneeName = consigneeName,
                consigneeTel = consigneeTel,
                recordId = recordId,
                addressDetail = addressBean.address,
                cityCode = "${addressBean.cityId}",
                cityName = addressBean.cityName,
                consignee = addressBean.addressee,
                consigneePhone = addressBean.telephone,
                consigneePhoneAreaCode = addressBean.areaCode,
                districtCode = "${addressBean.areaId}",
                districtName = addressBean.areaName,
                provinceCode = "${addressBean.provinceId}",
                provinceName = addressBean.provinceName,
                receiptLongitude = addressBean.lng,
                receiptLatitude = addressBean.lat,
            )
        }
        request?.let { addressRequest ->
            userViewModel.luckyDrawConfirmAddress(addressRequest).observe(this) {
                mCurrentEditorAddressRecordId = null
                if (it.response != null) {
                    requestLuckyDrawRecord()
                } else if (it.errorResponse != null) {
                    activity?.toast(it.errorResponse?.errorMessage)
                }
            }
        }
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
     * 跳转我的客服
     * */
    private fun jumpCustomer() {
        context?.let {
            SisypheRobotUtil().initSisypheRobot(it, SisypheRobotUtil.ENTER_PERSONAL, "")
        }
    }

    /**
     * 跳转地址管理
     */
    private fun jumpAddressManager() {
        ARouter.getInstance().build(Router.ActivityScope.addressManagerAct)
            .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, true)
            .withBoolean(CommonConstant.BundleKey.SIMPLE_SELECT, false)
            .withBoolean(CommonConstant.BundleKey.IS_LUCKY_DRAW, true)
            .navigation()
    }

}