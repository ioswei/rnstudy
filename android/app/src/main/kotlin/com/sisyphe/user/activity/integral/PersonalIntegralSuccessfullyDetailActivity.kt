package com.sisyphe.user.activity.integral

import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.UserViewModel
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.gaea.pojo.user.request.UserIntegralRecordConversionRequest
import com.sisyphe.im.SisypheRobotUtil
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.poseidon.Poseidon
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.integral.adapter.PersonalIntegralSuccessfullyDetailAdapter
import com.sisyphe.mobile.databinding.LibUserActivityPersonalIntegralSuccessfullyDetailBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 积分兑换成功详情
 */
@Route(path = Router.ActivityScope.vipIntegralSuccessfullyDetail, name = "兑换成功详情")
@AndroidEntryPoint
class PersonalIntegralSuccessfullyDetailActivity : AppCompatActivity() {
    lateinit var mainBinding: LibUserActivityPersonalIntegralSuccessfullyDetailBinding
    private val mAdapter by lazy { PersonalIntegralSuccessfullyDetailAdapter() }

    @Autowired(name = CommonConstant.BundleKey.INTEGRAL_ORDER_CODE)
    @JvmField
    var orderCode = ""

    private val userViewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibUserActivityPersonalIntegralSuccessfullyDetailBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()
        ARouter.getInstance().inject(this)

        initTitle()
        initRecyclerView()
        dealOnClickListener()
        requestIntegralRecordConversion()
    }

    private fun initTitle() {
        mainBinding.libUserPersonalIntegralSuccessfullyDetailTitle.apply {
            setStateBarVisible(View.VISIBLE)
            setBgColor(Color.parseColor("#FFFFFF"))
            setTitleContent(contentStr = "", contentColor = Color.parseColor("#000000"), fontSize = 18f)
            val mDrawable = context?.resources?.let { ResourcesCompat.getDrawable(it, R.drawable.lib_user_home_ic_tool_customer_white, null) }
            setTitleRightImg(mDrawable)
            setClickBlock {
                when (it) {
                    NormalTitleView.CLICK_LEFT -> finish()
                    NormalTitleView.CLICK_RIGHT -> jumpCustomer()
                }
            }
        }
    }

    private fun initRecyclerView() {
        mainBinding.libUserPersonalIntegralSuccessfullyDetailRecyclerView.apply {
            val layoutManager = LinearLayoutManager(context)
            layoutManager.orientation = LinearLayoutManager.VERTICAL
            this.layoutManager = layoutManager
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, itemPosition: Int, parent: RecyclerView) {
                    outRect.bottom = 8f.roundPx()
                }
            })
            adapter = mAdapter
        }
    }

    private fun dealOnClickListener() {
        mainBinding.libUserPersonalIntegralSuccessfullyDetailCoupon.setRepeatClickListener {
            // 查看优惠券
            val userInfo = Cache.userInfo
            ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
                .withString(CommonConstant.BundleKey.MEMBERCODE, userInfo?.userCode)
                .navigation()
        }
    }

    /**
     * 通过订单编号查询订单券包
     */
    private fun requestIntegralRecordConversion() {
        userViewModel.requestIntegralRecordConversion(UserIntegralRecordConversionRequest(pageNum = 1, pageSize = 1, orderCode = orderCode)).observe(this) {
            val response = it.response
            if (null != response) {
                val recordConversionBean = response.data
                val integralOrderBeans = recordConversionBean?.records

                integralOrderBeans?.let { beans -> mAdapter.addAllData(beans) }
            }
        }
    }

    /**
     * 跳转我的客服
     * */
    private fun jumpCustomer() {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isEmpty()) {
            LoginJumpUtils.oneKeyLogin(this)
        } else {
            SisypheRobotUtil().initSisypheRobot(this, SisypheRobotUtil.ENTER_PERSONAL, "")
        }
    }
}