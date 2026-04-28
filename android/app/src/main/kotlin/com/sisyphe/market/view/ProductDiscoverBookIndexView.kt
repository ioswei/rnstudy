package com.sisyphe.market.view

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.gaea.pojo.request.ProductDetailThemesRequest
import com.sisyphe.mobile.databinding.LibMarketViewProductDiscoverBookIndexBinding
import com.sisyphe.market.view.adapter.ProductDiscoverBookIndexAdapter
import com.sisyphe.toolkit.roundPx

/**
 * 商品详情-发现-书单
 */
class ProductDiscoverBookIndexView(context: Context, attributeSet: AttributeSet? = null) :
    ConstraintLayout(context, attributeSet), ViewModelAccessor by ViewModelInjector(context) {


    private val mAdapter by lazy {
        ProductDiscoverBookIndexAdapter(context)
    }

    private val binding = LibMarketViewProductDiscoverBookIndexBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )

    init {
        initView()
    }

    private fun initView() {

        binding.libMarketViewProductDiscoverBookIndexRv.apply {
            layoutManager = LinearLayoutManager(context).apply {
                orientation = LinearLayoutManager.HORIZONTAL
            }
            adapter = mAdapter
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(
                    outRect: Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State
                ) {
                    if (parent.getChildLayoutPosition(view) == 0){
                        outRect.left = 16f.roundPx()
                    }
                    outRect.right = 12f.roundPx()
                }
            })
        }

    }


    fun setSpuCode(spuCode: String) {
        productViewModel.getArticleRecommend(
            ProductDetailThemesRequest(
                onlyRelease = true,
                pageNum = 1,
                pageSize = 10,
                spuCode = spuCode,
                style = "book"
            )
        ).observe(activity) {
            hideSelf()
            it.response?.let { res ->
                res.data?.let { goods ->
                    if (goods.isNotEmpty()) {
                        showSelf()
                        mAdapter.setData(goods)
                    }
                }
            }
        }
    }

    private fun showSelf() {
        visibility = View.VISIBLE
    }

    private fun hideSelf() {
        visibility = View.GONE
    }
}