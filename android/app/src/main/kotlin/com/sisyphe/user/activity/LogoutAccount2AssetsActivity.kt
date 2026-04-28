package com.sisyphe.user.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sisyphe.framework.Cache

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.gaea.pojo.user.response.LogoutItemStatusResponse
import com.sisyphe.gaea.pojo.user.response.QueryRetainResponse
import com.sisyphe.toolkit.*
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.adapter.LogoutAccount2AssetsAdapter
import com.sisyphe.mobile.databinding.LibUserActivityLogoutAccountAssetsBinding
import com.sisyphe.user.event.CloseApplyLogoutEvent
import com.sisyphe.user.fragment.LogoutAccountDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.math.BigDecimal
import javax.inject.Inject

@Route(path = Router.ActivityScope.logoutAccount2Assets, name = "注销账号清单页面")
@AndroidEntryPoint
class LogoutAccount2AssetsActivity : AppCompatActivity(),
    LogoutAccount2AssetsAdapter.AdapterClickListener {
    //是否已经注销该账号
    @Autowired(name = CommonConstant.BundleKey.IS_REJECTED)
    @JvmField
    var isRejected: Boolean = false

    @Inject
    lateinit var userViewModel: UserViewModel

    lateinit var mainBinding: LibUserActivityLogoutAccountAssetsBinding

    private val mAdapter by lazy { LogoutAccount2AssetsAdapter() }
    private val mLayoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibUserActivityLogoutAccountAssetsBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        setStatusBarColor(R.color.lib_framework_transparent)
        statusBarLightModeFullScreen()
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        mainBinding.libUserActivityLogoutAccountAssetsNestScroll.setOnScrollChangeListener { _, _, scrollY, _, _ ->
            if (scrollY >= 80f.px()) {
                mainBinding.libUserActivityLogoutAccountAssetsTitleBarBackground.alpha = 1f
            } else {
                val offset = BigDecimalUtils.div(scrollY.toString(), 80f.px().toString(), BigDecimal.ROUND_HALF_DOWN).toDouble()
                mainBinding.libUserActivityLogoutAccountAssetsTitleBarBackground.alpha = offset.toFloat()
            }
        }

        mainBinding.libUserActivityLogoutAccountAssetsContentRecyclerView.apply {
            layoutManager = mLayoutManager
            adapter = mAdapter
        }

        mAdapter.setAdapterClickListener(this)
        mainBinding.libUserActivityLogoutAccountAssetsTitleBarBack.setOnClickListener { onBackPressed() }
        mainBinding.libUserActivityLogoutAccountAssetsAgreementLink.setRepeatClickListener {
            //跳转西西弗APP账号注销须知
            ARouter.getInstance()
                .build(Router.ActivityScope.logoutProtocol)
                .withString(CommonConstant.BundleKey.HYBRID_TITLE, "西西弗APP账号注销须知")
                .withString(CommonConstant.BundleKey.HYBRID_URL, getLogoutProtocol())
                .navigation()
        }
        mainBinding.libUserActivityLogoutAccountAssetsNextStep.setRepeatClickListener {
            //是否去下一页校验
            if (verificationAllPress(true)) {
//                ARouter.getInstance().build(Router.ActivityScope.logoutAccount2Retain).navigation()
                requestQueryRetain()
            }
        }

        mainBinding.libUserActivityLogoutAccountAssetsAgreementCheckbox.setOnCheckedChangeListener { _, b ->
            checkNextStepEnabled()
        }

        requestLogoutItemStatus()

        // 是否驳回注销申请，提示驳回重新申请
        isLogoutAccountReject(isRejected)

        mainBinding.libUserActivityLogoutAccountAssetsTitleBar.layoutParams =
            (mainBinding.libUserActivityLogoutAccountAssetsTitleBar.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
    }

    private fun checkNextStepEnabled() {
        val isChecked = mainBinding.libUserActivityLogoutAccountAssetsAgreementCheckbox.isChecked
        if (isChecked && verificationAllPress(true)) {
            mainBinding.libUserActivityLogoutAccountAssetsNextStep.isEnabled = true
            mainBinding.libUserActivityLogoutAccountAssetsNextStep.setBackgroundResource(R.drawable.lib_user_shape_green_button)
        } else {
            mainBinding.libUserActivityLogoutAccountAssetsNextStep.isEnabled = false
            mainBinding.libUserActivityLogoutAccountAssetsNextStep.setBackgroundResource(R.drawable.lib_user_shape_green_disable_button)
        }
    }

    /**
     * 固定数据与后端状态转换
     */
    private fun covertBean(itemStatus: LogoutItemStatusResponse.LogoutItemStatus?): MutableList<LogoutAccount2AssetsAdapter.AssetBean> {
        val safeStatus = itemStatus?.accountIsSafe ?: false
        val disputeStatus = itemStatus?.disputeIsPass ?: false
        val orderStatus = itemStatus?.orderIsClear ?: false
        val cardStatus = itemStatus?.storedValueCardIsClear ?: false

        val assetBeans = mutableListOf<LogoutAccount2AssetsAdapter.AssetBean>()
        val assetBean1 = LogoutAccount2AssetsAdapter.AssetBean(title = "账号处于安全状态", desc = "账号处于正常状态，没有发生被盗、被封等风险", isPress = safeStatus, isShowDetailJump = false)
        val assetBean2 =
            LogoutAccount2AssetsAdapter.AssetBean(title = "账号无任何进行中的纠纷", desc = "账号无尚未被处理的举报或被举报记录、被举报成功已超过7天", isPress = disputeStatus, isShowDetailJump = false)
        val assetBean3 = LogoutAccount2AssetsAdapter.AssetBean(
            title = "账号内无未完成状态订单",
            desc = "不存在订单状态为待发货、已部分发货、待收货、售后中、确认收货时间<15天的订单（确认订单后，15天内用户还有申请售后的权益）",
            isPress = orderStatus,
            isShowDetailJump = false
        )
        val assetBean4 = LogoutAccount2AssetsAdapter.AssetBean(
            title = "账号内财产已结清",
            desc = "卡包内无尚有余额的阅读卡、礼品卡。如有，请前往“我的卡包”进行解绑操作；如果您的卡为电子卡，将不支持解绑，需将余额使用完毕，或联系您购卡的门店或工作人员，申请退卡内余额。\n如有余额的卡为您购买的尚未绑定的电子卡，请前往“我的卡包”-“已购电子卡”复制兑换码赠送他人，或联系您购卡的门店或工作人员，申请退卡内余额",
            isPress = cardStatus,
            isShowDetailJump = false
        )
        val assetBean5 = LogoutAccount2AssetsAdapter.AssetBean(
            title = "确认账号信息、会员权益、订单、内容等信息将被删除",
            desc = "需手动确认该账户在西西弗内的身份、实名信息以及会员权益、虚拟资产、订单记录、内容、关注关系等信息注销后将被删除",
            isPress = false,
            isShowDetailJump = true
        )

        assetBeans.add(assetBean1)
        assetBeans.add(assetBean2)
        assetBeans.add(assetBean3)
        assetBeans.add(assetBean4)
        assetBeans.add(assetBean5)

        return assetBeans
    }

    override fun onDetailConfirm(position: Int) {
        //用于弹窗，可以参考ProtocolDialogFragment
        val dialog = LogoutAccountDialogFragment.instance()
        val items = mAdapter.getAllData()
        val isAgreement = items[position].isPress
        dialog.isAgreementSet(isAgreement)
        dialog.show(supportFragmentManager, object : LogoutAccountDialogFragment.OnDialogListener {
            override fun onCancel() {
            }

            override fun onSure() {
                requestDelConfirm(position)
            }
        })
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: CloseApplyLogoutEvent) {
        onBackPressed()
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    /**
     * 校验是否全部通过
     * @param isVerification 是否校验
     */
    private fun verificationAllPress(isVerification: Boolean): Boolean {
        if (!isVerification) {
            return true
        }
        val items = mAdapter.getAllData()
        if (items.size == 0) {
            return false
        }
        items.forEach {
            if (!it.isPress) {
                return false
            }
        }
        return true
    }

    /**
     * 申请注销驳回提示
     */
    private fun isLogoutAccountReject(isReject: Boolean) {
        var userCode = Cache.userInfo?.userCode
        if (userCode == null || "" == userCode) {
            userCode = Cache.userInfo?.cardCode
        }
        val isShowDialog = userCode?.let { Poseidon.getBoolean(it, true) }
        if (isShowDialog == false) {
            return
        }
        if (!isReject) {
            return
        }
        showNormalDialog(contentStr = "您的上次注销申请被驳回，如需注销请重新申请。", confirmStr = "我知道了", mFragmentManager = supportFragmentManager)
        userCode?.let { Poseidon.putBoolean(it, false) }
    }

    /**
     * 请求删除确认
     */
    private fun requestDelConfirm(position: Int) {
        val items = mAdapter.getAllData()
        items[position].isPress = true
        mAdapter.notifyItemChanged(position)

        checkNextStepEnabled()
    }

    /**
     * 账号注销项状态
     */
    private fun requestLogoutItemStatus() {
        userViewModel.requestLogoutItemStatus().observe(this) {
            val response = it.response
            val assetBeans = covertBean(response?.data)
            assetBeans.let { beans -> mAdapter.addAllData(beans) }
        }
    }

    /**
     * 查询权益
     */
    private fun requestQueryRetain() {
        userViewModel.requestQueryRetain2LogoutAccount().observe(this) {
            val response = it.response
            var isToRetain = false
            if (null != response) {
                val dataBean: QueryRetainResponse.DataBean = response.data
                val packageBeans = dataBean.rightsPackages
                val integralBean = dataBean.userIntegralAmountStatisticsDTO?.totalAmount ?: "0"
                val couponBean = dataBean.couponsCountDTO?.unusedDiscountedPrice ?: 0
                val isExistValueCard = dataBean.valueCardExists
                if (packageBeans.size > 0 || integralBean.toFloat() > 0f || couponBean > 0 || isExistValueCard == true) {
                    isToRetain = true
                }
            }
            if (isToRetain) {
                // 去往挽留
                ARouter.getInstance().build(Router.ActivityScope.logoutAccount2Retain).navigation()
            } else {
                // 去往注销原因
                ARouter.getInstance()
                    .build(Router.ActivityScope.logoutAccount2Reason)
                    .navigation()
            }
        }
    }
}