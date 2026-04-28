package com.sisyphe.market.fragment.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.findFragment
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.BasePagerAdapter
import com.sisyphe.framework.view.CommonTabAdapter
import com.sisyphe.framework.view.initMagicIndicator
import com.sisyphe.gaea.pojo.market.entity.MarketHomeHotWordEntity
import com.sisyphe.mobile.databinding.LibMarketHomeHotWordsBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商城首页-热门策划控件
 */
@AndroidEntryPoint
class MarketHomeHotWordsView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs),
    ViewModelAccessor by ViewModelInjector(context) {

    private val categoryList = ArrayList<MarketHomeHotWordEntity>()

    private val mFragments = mutableListOf<Fragment>()

    var binding = LibMarketHomeHotWordsBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    /**
     * 分类楼层Table
     */
    private fun loadTableIndicator() {
        //设置顶部分类
        val titleList = mutableListOf<String>()
        categoryList.forEach {
            titleList.add(it.hotSearchWordsCategoryName)
        }
        initMagicIndicator(
            context = context,
            indicator = binding.libMarketHomeHotWordsTableIndicator,
            titleList = titleList,
            viewPager = binding.libMarketHomeHotWordsViewPager,
            indicatorStyle = CommonTabAdapter.INDICATOR_STYLE_ELEVEN,
            selectTextColor = Color.parseColor("#FFFFFF"),
            unSelectTextColor = Color.parseColor("#D9FFFFFF"),
            selectTextSize = 13f,
            unSelectTextSize = 13f,
            indicatorColor = Color.parseColor("#FFFFFF")
        )
        //添加分类VP
        mFragments.clear()
        val viewPagerAdapter = BasePagerAdapter(
            findFragment<Fragment>().childFragmentManager,
            mFragments
        )
        binding.libMarketHomeHotWordsViewPager.adapter = viewPagerAdapter
        categoryList.forEach { hotWord ->
            mFragments.add(
                ARouter.getInstance()
                    .build(Router.FragmentScope.hotWordsFragment)
                    .withParcelable(CommonConstant.BundleKey.HOT_WORD_INFO, hotWord)
                    .navigation() as Fragment
            )
        }
        viewPagerAdapter.notifyDataSetChanged()
    }


    /**
     * 更新数据
     */
    fun upData(block: (() -> Unit)? = null) {
        getData(block)
    }

    /**
     * 请求banner数据
     */
    private fun getData(block: (() -> Unit)? = null) {
        marketHomeViewmodel.marketHomeHotWord().observe(activity) { response ->
            when (response) {
                is CacheWrapResponse.Cache -> {
                    val dataList = response.cacheResponse?.data
                    categoryList.clear()
                    if (dataList?.isNotEmpty() == true) {
                        visibility = VISIBLE
                        categoryList.addAll(dataList)

                        loadTableIndicator()
                    } else {
                        visibility = GONE
                    }
                    block?.invoke()
                }

                is CacheWrapResponse.Error -> {
                    block?.invoke()
                }
            }
        }
    }

}