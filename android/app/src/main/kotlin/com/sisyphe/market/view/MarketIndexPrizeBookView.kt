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
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemPrizeBookBinding
import com.sisyphe.market.fragment.adapter.MarketPrizeBookAdapter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商城首页-大奖书系控件
 */
@AndroidEntryPoint
class MarketIndexPrizeBookView(context: Context) : ConstraintLayout(context) {
    private val prizeBookEntitys = mutableListOf<MarketHomeCommonEntity?>()

    @Inject
    lateinit var mAdapter: MarketPrizeBookAdapter

    var binding: LibMarketIndexAdapterItemPrizeBookBinding? = null

    init {
        binding = LibMarketIndexAdapterItemPrizeBookBinding.inflate(LayoutInflater.from(context), this, true)
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        with(binding?.libMarketIndexAdapterItemPrizeBookRecyclerView) {
            layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            val layoutManager = StaggeredGridLayoutManager(2, RecyclerView.HORIZONTAL)
            this?.layoutManager = layoutManager
            this?.adapter = mAdapter
        }
    }

    fun updatePrizeBook(prizeBookEntity: MarketHomeConvertEntity) {
        if(prizeBookEntity.isDiv == true){
            binding?.libMarketIndexAdapterItemPrizeBookDiv?.visibility = VISIBLE
        }else{
            binding?.libMarketIndexAdapterItemPrizeBookDiv?.visibility = GONE
        }
        binding?.libMarketIndexAdapterItemPrizeBookRecyclerView?.scrollToPosition(0)
        prizeBookEntitys.clear()
        prizeBookEntitys.addAll(prizeBookEntity.prizeBooks ?: mutableListOf())
        mAdapter.setDatas(prizeBookEntitys)
    }
}