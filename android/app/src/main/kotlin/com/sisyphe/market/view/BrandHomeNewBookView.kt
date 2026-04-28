package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.lego.LegoTabBar
import com.lego.TabBarType
import com.lego.design.lego_design_spacing_m
import com.sisyphe.gaea.pojo.response.BrandHomeCommonCategoryConfigResponse
import com.sisyphe.mobile.databinding.LibMarketViewBrandHomeNewBookBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 榜单（列表）首页-新书畅销榜
 *
 * 1、点击分类切换按钮时，下方榜单内容跟随变动
 */
class BrandHomeNewBookView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibMarketViewBrandHomeNewBookBinding.inflate(LayoutInflater.from(context), this, true)

    private var supportFragmentManager: FragmentManager? = null

    /**
     * tab导航栏和页面碎片
     */
    private val indicatorTitles = mutableListOf<BrandHomeCommonCategoryConfigResponse.BrandHomeCommonCategoryConfigEntity>()

    fun requestConfig(manager: FragmentManager, brandHomeNewBookCategoryViewModel: BrandHomeNewBookCategoryViewModel) {
        supportFragmentManager = manager
        marketViewmodel.getBrandHomeNewBookCategoryConfig().observe(activity) {
            indicatorTitles.clear()
            val categoryBeans = it.response?.data ?: arrayListOf()
            if (categoryBeans.isNotEmpty()) {
                categoryBeans.add(
                    0,
                    BrandHomeCommonCategoryConfigResponse.BrandHomeCommonCategoryConfigEntity(
                        "",
                        "全部"
                    )
                )
                indicatorTitles.addAll(categoryBeans)
                initTabLayout(brandHomeNewBookCategoryViewModel, indicatorTitles)
                initVpFragment()
            } else {
                visibility = View.GONE
            }
        }
    }

    private fun initTabLayout(brandHomeNewBookCategoryViewModel: BrandHomeNewBookCategoryViewModel, categoryList: List<BrandHomeCommonCategoryConfigResponse.BrandHomeCommonCategoryConfigEntity>) {
        binding.activityBrandHomeNewBookCategoryTabLayout.apply {
            setContent {
                val tabBarList = remember { brandHomeNewBookCategoryViewModel.tabBarList }
                val selectedIndex = remember { brandHomeNewBookCategoryViewModel.selectedIndex }

                if (tabBarList.isNotEmpty()) {
                    LegoTabBar(
                        chooseIndex = selectedIndex,
                        tabBarList = tabBarList,
                        tabBarType = TabBarType.LEVEL_TAG,
                        startPadding = lego_design_spacing_m,
                        endPadding = lego_design_spacing_m,
                        itemClick = {
                            binding.libMarketActivityBrandHomeNewBookViewPager.currentItem = it
                        }
                    )
                }

                LaunchedEffect(Unit) {
                    brandHomeNewBookCategoryViewModel.insertTabBarList(categoryList.map { it.categoryName })
                }
            }
        }
    }

    /**
     * 初始化Fragment
     */
    private fun initVpFragment() {
        val mVpAdapter = supportFragmentManager?.let { PagerAdapter(it, indicatorTitles) }

        binding.libMarketActivityBrandHomeNewBookViewPager.apply {
            this.isAllowSlide(false)
            this.adapter = mVpAdapter
            this.offscreenPageLimit = 0
        }
        binding.libMarketActivityBrandHomeNewBookViewPager.adapter?.notifyDataSetChanged()
    }

    /**
     * 首页ViewPage适配器
     */
    class PagerAdapter(fm: FragmentManager, val datas: MutableList<BrandHomeCommonCategoryConfigResponse.BrandHomeCommonCategoryConfigEntity>) : FragmentPagerAdapter(fm) {

        override fun getCount(): Int {
            return datas.size
        }

        override fun getItem(position: Int): Fragment {
            return ARouter.getInstance()
                .build(Router.FragmentScope.brandNewBookFragment)
                .withString(CommonConstant.BundleKey.CATEGORY_CODE, datas[position].categoryCode)
                .navigation() as Fragment
        }
    }
}