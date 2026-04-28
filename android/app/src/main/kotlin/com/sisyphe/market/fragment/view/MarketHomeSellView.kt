package com.sisyphe.market.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth
import com.sisyphe.mobile.databinding.LibMarketHomeSellBinding
import com.sisyphe.market.fragment.view.adapter.MarketHomeSellAdapter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商城首页-营销(促销)活动楼层控件
 */
@AndroidEntryPoint
class MarketHomeSellView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    @Inject
    lateinit var mAdapter: MarketHomeSellAdapter

    private var binding =
        LibMarketHomeSellBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        initView()

        //getData()
    }

    private fun initView() {
        binding.libMarketHomeSellRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
        }
        mAdapter.setData(mutableListOf())
    }

    override fun onDetachedFromWindow() {
        mAdapter.cancelAllTimers()
        super.onDetachedFromWindow()
    }


    /**
     * 更新数据
     */
    fun upData(block: (() -> Unit)? = null) {
        getData(block)
    }

    /**
     * 请求营销（促销）楼层数据
     */
    private fun getData(block: (() -> Unit)? = null) {
        marketHomeViewmodel.marketHomeSell().observe(activity) { response ->
            when (response) {
                is CacheWrapResponse.Cache -> {
                    val sellFloorList = response.cacheResponse?.data
                    if (sellFloorList != null && sellFloorList.size > 0) {
                        visibility = VISIBLE

                        mAdapter.setData(sellFloorList)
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