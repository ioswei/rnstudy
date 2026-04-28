package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.widget.TextView
import androidx.core.view.get
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import net.lucode.hackware.magicindicator.MagicIndicator
import net.lucode.hackware.magicindicator.ViewPagerHelper
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator

/**
 * 初始化TabLayout
 *
 * @param tabLayout
 * @param titleList 标题列表
 * @param viewPager
 */
fun initTabLayout(tabLayout: TabLayout, titleList: MutableList<String>, viewPager: ViewPager) {
    setTabLayout(tabLayout, titleList, viewPager)
}

fun initTabLayout(tabLayout: TabLayout, titleList: MutableList<String>, block: (Int) -> Unit) {
    setTabLayout(tabLayout, titleList, block = block)
}

fun initMagicIndicator(
    context: Context?,
    indicator: MagicIndicator,
    titleList: MutableList<String>,
    viewPager: ViewPager? = null,
    linePagerIndicatorMode: Int = LinePagerIndicator.MODE_MATCH_EDGE,
    indicatorStyle: Int? = 0,
    selectTextColor: Int = Color.parseColor("#000000"),
    unSelectTextColor: Int = Color.parseColor("#7A7A7A"),
    selectTextSize: Float = 16f,
    unSelectTextSize: Float = 16f,
    indicatorColor: Int = Color.parseColor("#048726"),
    block: ((Int) -> Unit)? = null
) {
    val commonNavigator = CommonNavigator(context)
    commonNavigator.adapter = CommonTabAdapter(
        context,
        indicator,
        titleList,
        viewPager,
        linePagerIndicatorMode,
        indicatorStyle,
        selectTextColor,
        unSelectTextColor,
        selectTextSize,
        unSelectTextSize,
        indicatorColor,
        block
    )
    //导航栏设置指示器
    indicator.navigator = commonNavigator
    if (indicatorStyle == CommonTabAdapter.INDICATOR_STYLE_EIGHT ||
        indicatorStyle == CommonTabAdapter.INDICATOR_STYLE_NINE) {
        //注意：样式特殊处理，如启用会导致下划线指示器默认无法展示
        // 解决默认加载后，滑动tab时抖动问题处理
        commonNavigator.onPageSelected(0)
        commonNavigator.isReselectWhenLayout = false
    }
    //绑定指示器与viewpager (指示器会居中)
    viewPager?.let { ViewPagerHelper.bind(indicator, it) }
}

private fun setTabLayout(tabLayout: TabLayout, titleList: MutableList<String>, viewPager: ViewPager? = null, block: ((Int) -> Unit)? = null) {
    tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
        override fun onTabSelected(tab: TabLayout.Tab?) {
            block?.let { tab?.let { it1 -> block.invoke(it1.position) } }
            updateTabTextView(tabLayout, tab, true)
        }

        override fun onTabUnselected(tab: TabLayout.Tab?) {
            updateTabTextView(tabLayout, tab, false)
        }

        override fun onTabReselected(tab: TabLayout.Tab?) {
        }
    })

    // 初始化item布局
    for (i in 0 until titleList.size) {
        tabLayout.addTab(tabLayout.newTab())
    }
    viewPager?.let { tabLayout.setupWithViewPager(it) }
    // 设置item内容
    for (i in 0 until titleList.size) {
        tabLayout.getTabAt(i)?.text = titleList[i]
    }

    updateTabTextView(tabLayout, tabLayout.getTabAt(0), true)
}

private fun updateTabTextView(tabLayout: TabLayout, tab: TabLayout.Tab?, isSelect: Boolean) {
    tab?.let {
        val tabTextView = it.view[1] as TextView
        if (isSelect) {
            //选中加粗
            tabTextView.typeface = Typeface.defaultFromStyle(Typeface.BOLD)
        } else {
            tabTextView.typeface = Typeface.defaultFromStyle(Typeface.NORMAL)
        }
    }
}