package com.sisyphe.user.activity

import android.os.Bundle
import android.view.View
import android.view.animation.Animation
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.Cache

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.NumericalCovertUtil
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.user.response.QueryRetainResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.adapter.LogoutAccount2RetainAdapter
import com.sisyphe.mobile.databinding.LibUserActivityLogoutAccountRetainBinding
import com.sisyphe.user.event.CloseApplyLogoutEvent
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@Route(path = Router.ActivityScope.logoutAccount2Retain, name = "注销账号挽留页面")
@AndroidEntryPoint
class LogoutAccount2RetainActivity : AppCompatActivity(),
    LogoutAccount2RetainAdapter.AdapterClickListener {

    @Inject
    lateinit var userViewModel: UserViewModel

    lateinit var mainBinding: LibUserActivityLogoutAccountRetainBinding

    private val mAdapter by lazy { LogoutAccount2RetainAdapter() }
    private val mLayoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibUserActivityLogoutAccountRetainBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        setStatusBarColor(R.color.lib_framework_transparent)
        statusBarLightModeFullScreen()
        EventBus.getDefault().register(this)

        mainBinding.libUserActivityLogoutAccountRetainContentRecyclerView.apply {
            layoutManager = mLayoutManager
            adapter = mAdapter
        }

        mAdapter.setAdapterClickListener(this)
        mainBinding.libUserActivityLogoutAccountRetainTitleBarBack.setOnClickListener { onBackPressed() }
        mainBinding.libUserActivityLogoutAccountRetainConfirm.setRepeatClickListener {
            //跳转注销原因+身份验证页，审核状态 0 未申请； 1 待审核； 2 已审核； 3 已取消
            ARouter.getInstance()
                .build(Router.ActivityScope.logoutAccount2Reason)
                .navigation()
        }

        loading(true)
    }

    override fun onResume() {
        super.onResume()
        requestQuery()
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
     * 转换数据
     */
    private fun covertBean(dataBean: QueryRetainResponse.DataBean): MutableList<LogoutAccount2RetainAdapter.RetainBean> {
        val packageBeans = dataBean.rightsPackages
        val integralBean = dataBean.userIntegralAmountStatisticsDTO
        val couponBean = dataBean.couponsCountDTO
        val valueCardExists = dataBean.valueCardExists

        val retainBeans = mutableListOf<LogoutAccount2RetainAdapter.RetainBean>()
        if (packageBeans.size > 0) {
            val bean = packageBeans[0]
            val packages = LogoutAccount2RetainAdapter.RetainBean(
                title = "西西弗会员身份（门店将无法使用）",
                desc = bean.visibleDescription ?: "",
                moreTitle = "",
                isShowMoreJump = false,
                type = 0
            )
            retainBeans.add(packages)
        }
        if (integralBean != null) {
            val totalIntegral = integralBean.totalAmount
            val integralNum = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                totalIntegral?.toDouble() ?: 0.0, 2
            )
            if (integralNum.toFloat() > 0f) {
                val integral = LogoutAccount2RetainAdapter.RetainBean(
                    title = "会员积分${integralNum}分",
                    desc = "会员积分可以在APP内兑换礼品，后续还有更多精彩的积分活动等您参与哦",
                    moreTitle = "去兑换",
                    isShowMoreJump = true,
                    type = 1
                )
                retainBeans.add(integral)
            }
        }
        if ((couponBean != null) && (couponBean.unusedDiscountedPrice ?: 0) > 0) {
            val coupon = LogoutAccount2RetainAdapter.RetainBean(
                title = "优惠券${couponBean.unusedDiscountedPrice}张",
                desc = "您还有${couponBean.unusedDiscountedPrice}张优惠券未使用",
                moreTitle = "去查看",
                isShowMoreJump = true,
                type = 2
            )
            retainBeans.add(coupon)
        }
        if (valueCardExists == true) {
            val notify = LogoutAccount2RetainAdapter.RetainBean(
                title = "温馨提示",
                desc = "您的账户中绑定有储值卡，如注销，卡片实名信息将被删除。根据相关法律规定，余额超过1000元的储值卡必须进行实名认证，如您之后充值较大金额，届时需要绑定一个新账号作为实名认证方式。\n如果您的储值卡为实体卡，注销后该卡将与该账号解绑，实体卡本身依旧可以正常充值使用；如果为电子卡，注销后该卡将被作废，无法再次使用。",
                moreTitle = "",
                isShowMoreJump = false,
                type = 3
            )
            retainBeans.add(notify)
        }

        return retainBeans
    }

    private fun loading(isLoading: Boolean) {
        if (isLoading) {
            mainBinding.libUserActivityLogoutAccountRetainLoading.visibility = View.VISIBLE
            mainBinding.libUserActivityLogoutAccountRetainLoading.setAnimation("book_flipping_green.json")
            mainBinding.libUserActivityLogoutAccountRetainLoading.repeatCount = Animation.INFINITE
            mainBinding.libUserActivityLogoutAccountRetainLoading.playAnimation()
        } else {
            mainBinding.libUserActivityLogoutAccountRetainLoading.pauseAnimation()
            mainBinding.libUserActivityLogoutAccountRetainLoading.visibility = View.GONE
        }
    }

    private fun requestQuery() {
        userViewModel.requestQueryRetain2LogoutAccount().observe(this) {
            val response = it.response
            if (null != response) {
                val dataBean: QueryRetainResponse.DataBean = response.data
                val allBeans = covertBean(dataBean)
                if (allBeans.size > 0) {
                    mAdapter.addAllData(allBeans)
                } else {
                    finish()
                }
            } else {
                toast(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
            }

            loading(false)
        }
    }

    override fun onMoreJumpListener(type: Int) {
        if (type == 1) {
            //积分商城首页
            ARouter.getInstance().build(Router.ActivityScope.vipIntegral)
                .navigation()
        } else if (type == 2) {
            //优惠券列表
            val userInfo = Cache.userInfo
            ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
                .withString(CommonConstant.BundleKey.MEMBERCODE, userInfo?.userCode)
                .navigation()
        }
    }
}