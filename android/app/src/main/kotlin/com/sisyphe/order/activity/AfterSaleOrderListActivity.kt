package com.sisyphe.order.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.CommonTabAdapter
import com.sisyphe.framework.view.initMagicIndicator
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderActicityNewAfterSaleListLayoutBinding
import com.sisyphe.order.fragment.adapter.AfterSaleOrderListAdapter
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

/**
 * 售后订单列表
 */
@Route(path = Router.ActivityScope.afterSaleOrderList, name = "退换/售后")
@AndroidEntryPoint
class AfterSaleOrderListActivity : AppCompatActivity() {

    private var fragmentList = arrayListOf<Fragment>()

    lateinit var binding: LibOrderActicityNewAfterSaleListLayoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActicityNewAfterSaleListLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)

        binding.libOrderActivityNewAfterSaleNavBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val indicatorList = arrayListOf(*resources.getStringArray(R.array.lib_order_new_list_indicator_tab))

        initFragment()
        initIndicator(indicatorList)
        initViewPager(indicatorList)
    }

    private fun initFragment() {
        fragmentList.add(
            ARouter.getInstance().build(Router.FragmentScope.onlineAfterSaleOrderListParentFragment).navigation() as Fragment
        )
        fragmentList.add(
            ARouter.getInstance().build(Router.FragmentScope.offlineAfterSaleOrderListFragment).navigation() as Fragment
        )
        binding.libOrderNewAfterSaleViewPager.offscreenPageLimit = (binding.libOrderNewAfterSaleViewPager.adapter?.count ?: 0) - 1
    }

    private fun initIndicator(titleList: ArrayList<String>) {
        initMagicIndicator(
            this,
            binding.libOrderNewAfterSaleMagicIndicator,
            titleList,
            binding.libOrderNewAfterSaleViewPager,
            indicatorStyle = CommonTabAdapter.INDICATOR_STYLE_TEN,
            selectTextSize = 16f,
            unSelectTextSize = 16f
        )
    }

    private fun initViewPager(titleList: ArrayList<String>) {
        with(binding.libOrderNewAfterSaleViewPager) {
            adapter = AfterSaleOrderListAdapter(supportFragmentManager, titleList).apply {
                initData(fragmentList)
            }
        }
    }
}