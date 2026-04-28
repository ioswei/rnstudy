package com.sisyphe.user.activity.integral

import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.UserViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.Cache

import com.sisyphe.framework.event.AddressSelectedEvent
import com.sisyphe.framework.event.MainSwitchTabEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.gaea.pojo.request.BaseRequest
import com.sisyphe.gaea.pojo.request.LuckyDrawOneRecordRequest
import com.sisyphe.gaea.pojo.request.UserLuckyDrawConfirmAddressRequest
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.im.SisypheRobotUtil

import com.sisyphe.framework.networkAvailable
import com.sisyphe.mobile.tool.PhoneNumUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.integral.adapter.LuckyDrawRecordsAdapter
import com.sisyphe.mobile.databinding.LibUserActivityLuckyDrawRecordsBinding
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.ActivityScope.luckyDrawRecordsActivity, name = "抽奖记录")
@AndroidEntryPoint
class LuckyDrawRecordsActivity : AppCompatActivity() {

    private var binding: LibUserActivityLuckyDrawRecordsBinding? = null

    private val userViewModel: UserViewModel by viewModels()

    private var mAdapter: LuckyDrawRecordsAdapter? = null
    private var mCurrentEditorAddressRecordId: String? = null
    private var pageSize = 10
    private var pageIndex = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityLuckyDrawRecordsBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)

        initView()
        initData()
    }

    private fun initView() {
        initFailedView(FailedView.FAILED_NORMAL)
        binding?.libUserActivityLuckyDrawRecordsTitle?.apply {
            setTitleContent("我的中奖记录")
            setTitleRightImg(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_customer_service_two, null))
            setStateBarVisible(View.VISIBLE)
            setClickBlock {
                when (it) {
                    NormalTitleView.CLICK_LEFT -> {
                        finish()
                    }

                    NormalTitleView.CLICK_RIGHT -> {
                        jumpCustomer()
                    }
                }
            }
        }

        binding?.libUserActivityLuckyDrawRecordsRefresh?.apply {
            setOnRefreshListener {
                requestLuckyDrawRecord(true)
            }
            setOnLoadMoreListener {
                requestLuckyDrawRecord()
            }
        }
    }

    private fun initData() {
        mAdapter = LuckyDrawRecordsAdapter { type, bean ->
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

                "ADDRESS_MANAGER" -> {
                    //地址管理
                    mCurrentEditorAddressRecordId = bean.id
                    jumpAddressManager()
                }
            }

        }

        binding?.libUserActivityLuckyDrawRecordsContent?.apply {
            layoutManager = LinearLayoutManager(this@LuckyDrawRecordsActivity)
            adapter = mAdapter
            addItemDecoration(object : ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    super.getItemOffsets(outRect, view, parent, state)
                    outRect.top = 8f.roundPx()
                }
            })
        }

        requestLuckyDrawRecord(true)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is AddressSelectedEvent -> {
                val resultAddressBean = event.addressBean
                resultAddressBean?.let { bean -> requestAddressCommit(bean) }
            }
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
     * 跳转我的客服
     * */
    private fun jumpCustomer() {
        SisypheRobotUtil().initSisypheRobot(this, SisypheRobotUtil.ENTER_PERSONAL, "")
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

    /**
     * 提交中奖收货信息
     */
    private fun requestAddressCommit(addressBean: UserAddressListResponseX.DataBean) {
        val defaultAddress = addressBean.provinceName + addressBean.cityName + addressBean.areaName + addressBean.address
        val consigneeName = addressBean.addressee
        val areaCodeVal = PhoneNumUtils.switchAreaCode(addressBean.areaCode)
        val consigneeTel = areaCodeVal + addressBean.telephone

        val recordId = mCurrentEditorAddressRecordId
        val request = mCurrentEditorAddressRecordId?.let {
            UserLuckyDrawConfirmAddressRequest(
                consigneeAddress = defaultAddress,
                consigneeName = consigneeName,
                consigneeTel = consigneeTel,
                recordId = it,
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
                    recordId?.let { it1 -> requestLuckyDrawOneRecord(it1) }
                } else if (it.errorResponse != null) {
                    toast(it.errorResponse?.errorMessage)
                }
            }
        }
    }

    private fun requestLuckyDrawOneRecord(id: String) {
        userViewModel.luckyDrawOneRecord(
            LuckyDrawOneRecordRequest(
                id = id,
            )
        ).observe(this) {
            it.response?.let { response ->
                response.data?.let { it1 -> mAdapter?.updateOneData(it1) }
                initFailedView(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
                initFailedView(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    /**
     * 中奖记录列表
     */
    private fun requestLuckyDrawRecord(isFirstPage: Boolean = false) {
        if (isFirstPage) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        userViewModel.luckyDrawRecordPage(
            BaseRequest(
                pageNum = pageIndex,
                pageSize = pageSize
            )
        ).observe(this) {
            it.response?.let { response ->
                if (isFirstPage) {
                    response.data?.records?.let { it1 -> mAdapter?.setData(it1) }
                } else {
                    response.data?.records?.let { it1 -> mAdapter?.updateData(it1) }
                }
                binding?.libUserActivityLuckyDrawRecordsRefresh?.apply {
                    finishLoadMore()
                    finishRefresh()
                    setEnableLoadMore(
                        response.data?.hasNextPage == true
                    )
                }
                initFailedView(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
                initFailedView(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    private fun initFailedView(failType: Int) {
        if (this.networkAvailable()) {
            if ((mAdapter?.itemCount ?: 0) <= 0) {
                when (failType) {
                    FailedView.V2_FAILED_FAIL -> {
                        binding?.libUserActivityLuckyDrawRecordsFailed?.setFailedType(FailedView.V2_FAILED_FAIL)
                    }

                    else -> {
                        binding?.libUserActivityLuckyDrawRecordsFailed?.apply {
                            setFailedDataTips("当前暂无中奖记录")
                            setFailedType(FailedView.V2_NO_DATA)
                        }
                    }
                }
            } else {
                binding?.libUserActivityLuckyDrawRecordsFailed?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            binding?.libUserActivityLuckyDrawRecordsFailed?.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        }
    }
}