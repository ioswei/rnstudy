package com.sisyphe.market.activity.view.cultural

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.sisyphe.gaea.entity.GoodsCategoryEntity
import com.sisyphe.market.activity.view.adapter.NormalMuseumClassifyAdapter
import com.sisyphe.mobile.databinding.LibMarketViewNormalMuseumClassifyBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 通用馆分类楼层控件
 */
@AndroidEntryPoint
class NormalMuseumClassifyView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMarketViewNormalMuseumClassifyBinding.inflate(LayoutInflater.from(context), this, true)
    private val mAdapter = NormalMuseumClassifyAdapter()

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        binding.libMarketViewNormalMuseumClassifyRecycle.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
        }
    }

    fun bindData(data: MutableList<GoodsCategoryEntity>) {
        mAdapter.setData(data)
    }

}