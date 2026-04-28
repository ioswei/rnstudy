package com.sisyphe.order.activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.PopupWindow
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.CommonTabAdapter
import com.sisyphe.framework.view.initMagicIndicator
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.adapter.OrderListPagerAdapter
import com.sisyphe.mobile.databinding.LibOrderActivityOrderListBinding
import com.sisyphe.mobile.databinding.LibOrderWindowOrderListMoreBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint


@Route(path = Router.ActivityScope.orderListActivity, name = "订单列表")
@AndroidEntryPoint
class OrderListActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.POSITION)
    @JvmField
    var currentPosition: Int = -1

    private val titleList by lazy { mutableListOf("线上订单", "线下订单") }

    private var currentOrderPosition = OrderPosition.ONLINE

    enum class OrderPosition {
        ONLINE, OFFLINE
    }

    /**
     * 显示更多弹框
     */
    private var popupWindow: PopupWindow? = null

    private var windowBinding: LibOrderWindowOrderListMoreBinding? = null

    private lateinit var binding: LibOrderActivityOrderListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityOrderListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)

        initView()
    }

    private fun initView() {
        binding.libOrderActivityOrderListNavBack.setRepeatClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.libOrderActivityOrderListTitle.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.orderListSearchActivity)
                .withSerializable(CommonConstant.BundleKey.POSITION, currentOrderPosition)
                .navigation()
        }

        binding.libOrderActivityOrderListMoreButton.setRepeatClickListener {
            showMore()
        }

        initFragments()

        initIndicatorLayout()
    }

    private fun initFragments() {
        binding.libOrderActivityOrderListViewPager.adapter = OrderListPagerAdapter(
            supportFragmentManager,
            mutableListOf(
                ARouter.getInstance()
                    .build(Router.FragmentScope.onlineOrderListParentFragment)
                    .withInt(CommonConstant.BundleKey.POSITION, currentPosition)
                    .navigation() as Fragment,

                ARouter.getInstance()
                    .build(Router.FragmentScope.offlineOrderListFragment)
                    .navigation() as Fragment,
            )
        )
    }

    private fun initIndicatorLayout() {
        initMagicIndicator(
            this,
            binding.libOrderActivityOrderListTabLayout,
            titleList,
            binding.libOrderActivityOrderListViewPager,
            indicatorStyle = CommonTabAdapter.INDICATOR_STYLE_TEN
        ) {
            currentOrderPosition = if (0 == it) {
                OrderPosition.ONLINE
            } else {
                OrderPosition.OFFLINE
            }
        }
    }

    private fun showMore() {
        if (popupWindow == null) {
            popupWindow = PopupWindow(this)
            popupWindow?.setOnDismissListener {
                isBackground(false)
            }
            windowBinding = LibOrderWindowOrderListMoreBinding.inflate(LayoutInflater.from(this), null, false)
            windowBinding?.libOrderAfterSales?.setRepeatClickListener {
                ARouter.getInstance().build(Router.ActivityScope.afterSaleOrderList).navigation()
                popupWindow?.dismiss()
            }
            popupWindow?.apply {
                setBackgroundDrawable(ResourcesCompat.getDrawable(resources, android.R.color.transparent, null))
                contentView = windowBinding?.root
                isOutsideTouchable = true
                isFocusable = true

                val w = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                val h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                windowBinding?.root?.measure(w, h)
                animationStyle = R.style.lib_order_theme_popup_scale_animation
            }
        }
        val width = windowBinding?.root?.measuredWidth ?: 0
        popupWindow?.showAsDropDown(binding.libOrderActivityOrderListActionBar, binding.libOrderActivityOrderListActionBar.measuredWidth - width - 16f.roundPx(), (-22f).roundPx())
        isBackground(true)
    }

    private fun isBackground(isShow: Boolean) {
        val lp = window.attributes
        if (isShow) {
            lp.alpha = 0.8f
        } else {
            lp.alpha = 1f
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        window.attributes = lp
    }
}