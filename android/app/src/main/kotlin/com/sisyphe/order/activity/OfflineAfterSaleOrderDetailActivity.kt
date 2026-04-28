package com.sisyphe.order.activity

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.statusBarHeight
import com.gaea.viewModel.AfterSaleViewModel

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.im.SisypheRobotUtil
import com.sisyphe.order.activity.view.OfflineAfterSaleOrderProductExhibitionView
import com.sisyphe.mobile.databinding.LibOrderActivityOfflineAfterSaleOrderDetailBinding
import com.sisyphe.toolkit.*
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.math.BigDecimal
import java.math.RoundingMode

@Route(path = Router.ActivityScope.offlineAfterSaleOrderDetail, name = "线下售后订单详情")
@AndroidEntryPoint
class OfflineAfterSaleOrderDetailActivity : AppCompatActivity() {

    private val afterSaleViewModel: AfterSaleViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.AFTER_SALE_ORDERNO)
    lateinit var afterSaleCode: String

    private lateinit var binding: LibOrderActivityOfflineAfterSaleOrderDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityOfflineAfterSaleOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        binding.libOrderActivityOfflineAfterSaleOrderDetailNavBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.libOrderActivityOfflineAfterSaleOrderDetailActionBar.apply {
            layoutParams = ConstraintLayout.LayoutParams(0, statusBarHeight() + 44.roundPx()).apply {
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            }
        }

        binding.libOrderActivityOfflineAfterSaleOrderDetailHeader.apply {
            layoutParams = ConstraintLayout.LayoutParams(0, statusBarHeight() + 144.roundPx()).apply {
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            }
        }

        binding.libOrderActivityOfflineAfterSaleOrderDetailScrollView.setOnScrollChangeListener { _, _, scrollY, _, _ ->
            val offsetHeight = statusBarHeight() + 44.roundPx()
            val alphaValue = BigDecimal(scrollY).divide(BigDecimal(offsetHeight), 2, RoundingMode.HALF_EVEN).toDouble()

            binding.libOrderActivityOfflineAfterSaleOrderDetailActionBar.setBackgroundColor(alphaColor(Color.WHITE, alphaValue))

            if (1 <= alphaValue) {
                binding.libOrderActivityOfflineAfterSaleOrderDetailNavBack.setColorFilter(Color.BLACK)
                binding.libOrderActivityOfflineAfterSaleOrderDetailTitle.setTextColor(alphaColor(Color.BLACK, alphaValue))
                binding.libOrderActivityOfflineAfterSaleOrderDetailCustomService.setColorFilter(Color.BLACK)

                this@OfflineAfterSaleOrderDetailActivity.statusBarLightModeFullScreen()
                binding.libOrderActivityOfflineAfterSaleOrderDetailActionBar.elevation = 4.px()
            } else {
                binding.libOrderActivityOfflineAfterSaleOrderDetailNavBack.setColorFilter(Color.WHITE)
                binding.libOrderActivityOfflineAfterSaleOrderDetailTitle.setTextColor(alphaColor(Color.WHITE, alphaValue))
                binding.libOrderActivityOfflineAfterSaleOrderDetailCustomService.setColorFilter(Color.WHITE)

                this@OfflineAfterSaleOrderDetailActivity.statusBarDarkModeFullScreen()
                binding.libOrderActivityOfflineAfterSaleOrderDetailActionBar.elevation = 0f
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        afterSaleViewModel.getOfflineAfterSaleOrderDetail(afterSaleCode).observe(this) { response ->
            response?.response?.let {
                val offlineAfterSaleOrderRecordEntity = it.data

                binding.libOrderActivityOfflineAfterSaleOrderDetailCustomService.setRepeatClickListener {
                    SisypheRobotUtil().setOfflineAfterSaleOderDetail(this, offlineAfterSaleOrderRecordEntity)
                }

                binding.libOrderActivityOfflineAfterSaleOrderDetailStatus.text = String.format("%s", offlineAfterSaleOrderRecordEntity.orderStatusSuccessMark)
                binding.libOrderActivityOfflineAfterSaleOrderDetailExplain.text = String.format("%s", offlineAfterSaleOrderRecordEntity.orderStatusSuccessShowMark)

                binding.libOrderActivityOfflineAfterSaleOrderDetailActualPrice.text = String.format("%.2f", offlineAfterSaleOrderRecordEntity.actualProductRefundAmount)
                binding.libOrderActivityOfflineAfterSaleOrderDetailProductExhibition.setData(
                    offlineAfterSaleOrderRecordEntity,
                    OfflineAfterSaleOrderProductExhibitionView.Scene.AFTER_SALE_ORDER_DETAIL
                )
                binding.libOrderActivityOfflineAfterSaleOrderDetailOrderInfo.setData(offlineAfterSaleOrderRecordEntity)
            } ?: response?.errorResponse?.let {
                toast(it.errorMessage)
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {

    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }
}