package com.sisyphe.market.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.pocket.doraemon.screenWidth
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemChoiceRecommendBinding
import com.sisyphe.market.fragment.adapter.MarketChoiceRecommendAdapter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商城首页-精选推荐控件
 */
@AndroidEntryPoint
class MarketIndexChoiceRecommendView(context: Context) : ConstraintLayout(context) {
    val recommendEntitys = mutableListOf<MarketHomeCommonEntity?>()

    @Inject
    lateinit var mAdapter: MarketChoiceRecommendAdapter

    var binding: LibMarketIndexAdapterItemChoiceRecommendBinding? = null

    init {
        binding = LibMarketIndexAdapterItemChoiceRecommendBinding.inflate(LayoutInflater.from(context), this, true)
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        visibility = GONE

        initView()
    }

    private fun initView() {
        with(binding?.libMarketIndexAdapterItemChoiceRecommendRecyclerView) {
            layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            val layoutManager = LinearLayoutManager(context)
            layoutManager.orientation = LinearLayoutManager.HORIZONTAL
            this?.layoutManager = layoutManager
            this?.adapter = mAdapter
        }
    }

    fun updateChoiceRecommend(recommendEntity: MarketHomeConvertEntity) {
        if(recommendEntity.isDiv == true){
            binding?.libMarketIndexAdapterItemChoiceRecommendDiv?.visibility = VISIBLE
        }else{
            binding?.libMarketIndexAdapterItemChoiceRecommendDiv?.visibility = GONE
        }
        binding?.libMarketIndexAdapterItemChoiceRecommendRecyclerView?.scrollToPosition(0)
        recommendEntitys.clear()
        recommendEntitys.addAll(recommendEntity.recommends ?: mutableListOf())
        mAdapter.setData(recommendEntitys)
    }
}