package com.sisyphe.market.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth
import com.sisyphe.mobile.databinding.LibMarketHomeActConfigBinding
import com.sisyphe.market.fragment.view.adapter.MarketHomeActConfigAdapter
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商城首页-活动配置楼层控件
 */
@AndroidEntryPoint
class MarketHomeActConfigView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs),
    ViewModelAccessor by ViewModelInjector(context) {
    val mAdapter by lazy {
        MarketHomeActConfigAdapter(context)
    }

    var binding = LibMarketHomeActConfigBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        binding.libMarketHomeActConfigRecyclerView.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mAdapter
        }

        //getData()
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
        marketHomeViewmodel.marketHomeActConfigFloor().observe(activity) { response ->
            when (response) {
                is CacheWrapResponse.Cache -> {
                    val actConfigEntity = response.cacheResponse?.data
                    if (actConfigEntity?.isNotEmpty() == true) {
                        this.visibility = VISIBLE
                        mAdapter.setData(actConfigEntity)
                    } else {
                        this.visibility = GONE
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