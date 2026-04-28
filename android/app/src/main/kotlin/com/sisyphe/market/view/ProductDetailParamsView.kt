package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketViewProductDetailParamsBinding
import com.sisyphe.market.fragment.adapter.ProductDetailParamsAdapter

/**
 * 商品详情-商品参数
 */
class ProductDetailParamsView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMarketViewProductDetailParamsBinding.inflate(LayoutInflater.from(context), this, true)
    private val mAdapter = ProductDetailParamsAdapter()
    private val mData = mutableListOf<GoodsEntity.GoodsParams>()

    init {
        binding.libMarketViewProductDetailParamsRecycler.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
        }
        binding.libMarketViewProductDetailParamsFold.apply {
            setRepeatClickListener {
                isSelected = !isSelected
                if (mData.size > 3 && !isSelected) {
                    text = "展开更多"
                    mAdapter.setData(mData.subList(0, 3))
                } else {
                    text = "收起"
                    mAdapter.setData(mData)
                }
            }
        }
    }

    /**
     * 绑定数据
     */
    fun bindData(data: MutableList<GoodsEntity.GoodsParams>) {
        binding.root.apply {
            visibility = if (data.isEmpty()) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
        mData.apply {
            clear()
            addAll(data)
        }
        binding.libMarketViewProductDetailParamsFold.apply {
            visibility = if (mData.size > 3) {
                mAdapter.setData(mData.subList(0, 3))
                View.VISIBLE
            } else {
                mAdapter.setData(mData)
                View.GONE
            }
            isSelected = false
        }
    }

}