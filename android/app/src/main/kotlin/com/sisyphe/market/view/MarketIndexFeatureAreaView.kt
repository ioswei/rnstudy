package com.sisyphe.market.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.pocket.doraemon.screenWidth
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemFeatureAreaBinding
import com.sisyphe.market.fragment.adapter.MarketFeatureAreaAdapter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商城首页-特色专区控件
 */
@AndroidEntryPoint
class MarketIndexFeatureAreaView(context: Context) : ConstraintLayout(context) {

    private val featureAreaEntitys = mutableListOf<MarketHomeCommonEntity?>()

    @Inject
    lateinit var mAdapter: MarketFeatureAreaAdapter

    var binding: LibMarketIndexAdapterItemFeatureAreaBinding? = null

    init {
        binding = LibMarketIndexAdapterItemFeatureAreaBinding.inflate(LayoutInflater.from(context), this, true)
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        with(binding?.libMarketIndexAdapterItemFeatureAreaRecyclerView) {
            layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            val layoutManager = LinearLayoutManager(context)
            layoutManager.orientation = LinearLayoutManager.HORIZONTAL
            this?.layoutManager = layoutManager
            this?.adapter = mAdapter
        }
    }

    fun updateFeatureArea(featureAreaEntity: MarketHomeConvertEntity) {
        if (featureAreaEntity.isDiv == true) {
            binding?.libMarketIndexAdapterItemFeatureAreaDiv?.visibility = VISIBLE
        } else {
            binding?.libMarketIndexAdapterItemFeatureAreaDiv?.visibility = GONE
        }
        binding?.libMarketIndexAdapterItemFeatureAreaRecyclerView?.scrollToPosition(0)
        featureAreaEntitys.clear()
        featureAreaEntitys.addAll(featureAreaEntity.featureAreas ?: mutableListOf())
        mAdapter.setDatas(featureAreaEntitys)
    }
}