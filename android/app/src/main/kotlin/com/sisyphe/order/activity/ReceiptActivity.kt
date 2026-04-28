package com.sisyphe.order.activity

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.OrderViewModel
import com.sisyphe.framework.R
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.CommonTabAdapter
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.initMagicIndicator
import com.sisyphe.im.adapter.ReceiptFragmentAdapter

import com.sisyphe.framework.networkAvailable
import com.sisyphe.mobile.databinding.LibOrderActivityReceiptLayoutBinding
import com.sisyphe.order.event.ReceiptEvent
import com.sisyphe.order.fragment.InvoicedFragment
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 *Created by chm
 *on 2020/11/26
 */
@Route(path = Router.ActivityScope.receiptSearch, name = "发票查询")
@AndroidEntryPoint
class ReceiptActivity : AppCompatActivity(), CoroutineScope by MainScope() {

    private val orderViewModel: OrderViewModel by viewModels()

    private var indicatorList: MutableList<String> = mutableListOf()

    private var type = 1

    private val fragmentList = arrayListOf<Fragment>()

    private val fragmentAdapter by lazy { ReceiptFragmentAdapter(supportFragmentManager) }

    private lateinit var binding: LibOrderActivityReceiptLayoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityReceiptLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        indicatorList = mutableListOf(*resources.getStringArray(R.array.lib_im_receipt_indicator_tab))

        initViewPager(initFragments())
        initIndicator()

        binding.libOrderReceiptTitle.apply {
            setTitleContent(contentStr = "发票服务", fontSize = 18f)
            setStateBarVisible(View.VISIBLE)
            setClickBlock {
                finish()
            }
        }

        getOrderList()

        launch(Dispatchers.IO) {
            delay(1500)
            withContext(Dispatchers.Main) {
                binding.libOrderReceiptHint.requestFocus()
            }
        }
    }

    private fun initFragments(): MutableList<Fragment> {
        fragmentList.add(
            ARouter.getInstance()
                .build(Router.FragmentScope.invoicedFragment)
                .withInt(CommonConstant.BundleKey.NUM, InvoicedFragment.UN_INVOICED)
                .withInt(CommonConstant.BundleKey.WINDOW_HEIGHT, binding.root.measuredHeight)
                .navigation() as Fragment
        )
        fragmentList.add(
            ARouter.getInstance()
                .build(Router.FragmentScope.invoicedFragment)
                .withInt(CommonConstant.BundleKey.NUM, InvoicedFragment.INVOICING)
                .withInt(CommonConstant.BundleKey.WINDOW_HEIGHT, binding.root.measuredHeight)
                .navigation() as Fragment
        )
        fragmentList.add(
            ARouter.getInstance()
                .build(Router.FragmentScope.invoicedFragment)
                .withInt(CommonConstant.BundleKey.NUM, InvoicedFragment.INVOICED)
                .withInt(CommonConstant.BundleKey.WINDOW_HEIGHT, binding.root.measuredHeight)
                .navigation() as Fragment
        )
        return fragmentList
    }

    private fun initIndicator() {
        initMagicIndicator(
            this,
            binding.libOrderReceiptMagicIndicator,
            indicatorList,
            binding.libOrderReceiptViewPager,
            indicatorStyle = CommonTabAdapter.INDICATOR_STYLE_CUSTOM,
            selectTextSize = 16f,
            unSelectTextSize = 16f
        )
    }

    private fun initViewPager(fragmentList: MutableList<Fragment>) {
        with(binding.libOrderReceiptViewPager) {
            fragmentAdapter.initData(fragmentList)
            adapter = fragmentAdapter
            addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                    binding.libOrderReceiptMagicIndicator.onPageScrolled(position, positionOffset, positionOffsetPixels)
                    type = position
                }

                override fun onPageSelected(position: Int) {
                    binding.libOrderReceiptMagicIndicator.onPageSelected(position)
                }

                override fun onPageScrollStateChanged(state: Int) {
                    binding.libOrderReceiptMagicIndicator.onPageScrollStateChanged(state)
                }
            })
        }
    }

    private fun getOrderList() {
        orderViewModel.getReceiptList().observe(this) {
            it.response?.let { response ->
                val notInvoice = response.data.filter { entity ->
                    if (entity.invoiceCompatibleHandleResultDTO?.isOldOrder == true) {
                        entity.invoiceCompatibleHandleResultDTO?.isMakeInvoice != true
                    } else {
                        (entity.orderInvoiceDetailV2DTO?.appInvoiceStatusEnum == "NOT_INVOICE")
                    }
                }
                val applyInvoice = response.data.filter { entity ->
                    (entity.orderInvoiceDetailV2DTO?.appInvoiceStatusEnum == "APPLY_INVOICE") ||
                            (entity.orderInvoiceDetailV2DTO?.appInvoiceStatusEnum == "PROCESSING_INVOICE")
                }
                val processedInvoice = response.data.filter { entity ->
                    if (entity.invoiceCompatibleHandleResultDTO?.isOldOrder == true) {
                        entity.invoiceCompatibleHandleResultDTO?.isMakeInvoice == true
                    } else {
                        (entity.orderInvoiceDetailV2DTO?.appInvoiceStatusEnum == "PROCESSED_INVOICE")
                    }
                }
                fragmentList.forEachIndexed { index, fragment ->
                    if (fragment is InvoicedFragment) {
                        fragment.setOrderList(
                            when (index) {
                                0 -> notInvoice
                                1 -> applyInvoice
                                else -> processedInvoice
                            }
                        )
                    }
                }
                onFailed(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let {
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun myEvent(event: Any) {
        when (event) {
            is ReceiptEvent -> {
                getOrderList()
            }
        }
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            binding.libOrderReceiptFailed.setFailedType(failType)
        } else {
            binding.libOrderReceiptFailed.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        }
    }

}