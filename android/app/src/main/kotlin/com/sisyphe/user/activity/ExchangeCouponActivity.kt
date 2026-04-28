package com.sisyphe.user.activity

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.CouponViewModel

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.gaea.pojo.request.RedeemCodeCollectCouponRequest
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.databinding.LibUserActivityCouponExchangeBinding
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.exchangeCouponActivity, name = "兑换优惠券")
@AndroidEntryPoint
class ExchangeCouponActivity : AppCompatActivity() {

    private lateinit var binding: LibUserActivityCouponExchangeBinding

    private val couponViewModel: CouponViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityCouponExchangeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)

        binding.libUserActivityCouponExchangeTitle.apply {
            setTitleContent("兑换优惠券")
            setClickBlock {
                when (it) {
                    NormalTitleView.CLICK_LEFT -> {
                        onBackPressed()
                    }
                }
            }
        }

        binding.libUserActivityCouponExchangeConfirm.apply {
            setRepeatClickListener {
                binding.libUserActivityCouponExchangeCode.text.toString().trim().let {
                    if (it.isNullOrEmpty()) {
                        toast("请输入兑换码")
                    } else if (it.length != 8) {
                        toast("兑换码仅可输入英文、数字，请重新填写")
                    } else {
                        commitData(it)
                    }
                }
            }
        }
    }

    private fun commitData(params: String) {
        couponViewModel.redeemCodeCollectCoupon(
            RedeemCodeCollectCouponRequest(params)
        ).observe(this) {
            it.response?.let {
                toast("领取成功")
                binding.libUserActivityCouponExchangeCode.setText("")
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
            }
        }
    }
}