package com.sisyphe.market.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import com.pocket.doraemon.screenWidth
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemMoreBookBinding
import com.sisyphe.market.fragment.adapter.MarketMoreBookAdapter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商城首页-更多好书控件
 */
@AndroidEntryPoint
class MarketIndexMoreBookView(context: Context) : ConstraintLayout(context) {

    @Inject
    lateinit var mAdapter: MarketMoreBookAdapter

    var binding: LibMarketIndexAdapterItemMoreBookBinding? = null

    init {
        binding = LibMarketIndexAdapterItemMoreBookBinding.inflate(LayoutInflater.from(context), this, true)
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        with(binding?.libMarketIndexAdapterItemMoreBookRecyclerView) {
            layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            val layoutManager = GridLayoutManager(context, 3)
            this?.layoutManager = layoutManager
            this?.adapter = mAdapter
        }
    }

    fun updateMoreBook(moreBookEntity: MarketHomeConvertEntity) {
        val moreBookEntitys = moreBookEntity.moreBooks ?: mutableListOf()
        mAdapter.setDatas(moreBookEntitys)
    }
}