package com.sisyphe.market.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.pocket.doraemon.screenWidth
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemWriterBinding
import com.sisyphe.market.fragment.adapter.MarketWriterAdapter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商城首页-名家作品控件
 */
@AndroidEntryPoint
class MarketIndexWriterView(context: Context) : ConstraintLayout(context) {
    private val writerEntitys = mutableListOf<MarketHomeCommonEntity?>()

    @Inject
    lateinit var mAdapter: MarketWriterAdapter

    var binding: LibMarketIndexAdapterItemWriterBinding? = null

    init {
        binding =
            LibMarketIndexAdapterItemWriterBinding.inflate(LayoutInflater.from(context), this, true)
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        with(binding?.libMarketIndexAdapterItemWriterRecyclerView) {
            layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            val layoutManager = LinearLayoutManager(context)
            layoutManager.orientation = LinearLayoutManager.HORIZONTAL
            this?.layoutManager = layoutManager
            this?.adapter = mAdapter
        }
    }

    fun updateWriter(writerEntity: MarketHomeConvertEntity) {
        if(writerEntity.isDiv == true){
            binding?.libMarketIndexAdapterItemWriterDiv?.visibility = VISIBLE
        }else{
            binding?.libMarketIndexAdapterItemWriterDiv?.visibility = GONE
        }
        binding?.libMarketIndexAdapterItemWriterRecyclerView?.scrollToPosition(0)
        writerEntitys.clear()
        writerEntitys.addAll(writerEntity.writerBooks ?: mutableListOf())
        mAdapter.setDatas(writerEntitys)
    }
}