package com.sisyphe.market.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth
import com.sisyphe.mobile.databinding.LibMarketHomeHotPlanBinding
import com.sisyphe.market.fragment.view.adapter.MarketHomeHotPlanAdapter
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商城首页-热门策划控件
 */
@AndroidEntryPoint
class MarketHomeHotPlanView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs),
    ViewModelAccessor by ViewModelInjector(context) {

    private var mAdapter = MarketHomeHotPlanAdapter()


    var binding = LibMarketHomeHotPlanBinding.inflate(LayoutInflater.from(context), this, true)


    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        initView()

        //getData()
    }

    private fun initView() {
        binding.libMarketHomeHotPlanRecyclerView.apply {
            adapter = mAdapter
        }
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
        marketHomeViewmodel.marketHomeHotPlan().observe(activity) { response ->
            when (response) {
                is CacheWrapResponse.Cache -> {
                    val dataList = response.cacheResponse?.data
                    if (dataList?.isNotEmpty() == true) {
                        visibility = VISIBLE
                        mAdapter.setData(dataList)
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