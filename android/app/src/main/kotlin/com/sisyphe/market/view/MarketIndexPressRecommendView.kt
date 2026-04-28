package com.sisyphe.market.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.pocket.doraemon.screenWidth
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemPressRecommendBinding
import com.sisyphe.market.fragment.adapter.MarketPressRecommendAdapter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商城首页-出版社推荐控件
 */
@AndroidEntryPoint
class MarketIndexPressRecommendView(context: Context) : ConstraintLayout(context) {
    private val pressRecommendEntitys = mutableListOf<MarketHomeCommonEntity?>()

    @Inject
    lateinit var mAdapter: MarketPressRecommendAdapter

    var binding: LibMarketIndexAdapterItemPressRecommendBinding? = null

    init {
        binding = LibMarketIndexAdapterItemPressRecommendBinding.inflate(LayoutInflater.from(context), this, true)
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        with(binding?.libMarketIndexAdapterItemPressRecommendRecyclerView) {
            layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            val layoutManager = StaggeredGridLayoutManager(2, RecyclerView.HORIZONTAL)
            this?.layoutManager = layoutManager
            this?.adapter = mAdapter
        }
    }

    fun updatePressRecommend(pressRecommendEntity: MarketHomeConvertEntity, isQa: Boolean) {
        if(pressRecommendEntity.isDiv == true){
            binding?.libMarketIndexAdapterItemPressRecommendDiv?.visibility = VISIBLE
        }else{
            binding?.libMarketIndexAdapterItemPressRecommendDiv?.visibility = GONE
        }
        binding?.libMarketIndexAdapterItemPressRecommendRecyclerView?.scrollToPosition(0)
        pressRecommendEntitys.clear()
        pressRecommendEntitys.addAll(pressRecommendEntity.pressRecommends ?: mutableListOf())
        mAdapter.setDatas(pressRecommendEntitys)
    }
}