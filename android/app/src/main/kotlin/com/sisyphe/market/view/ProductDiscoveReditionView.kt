package com.sisyphe.market.view

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.gaea.pojo.market.request.PageMultiVersionBySpuRequest
import com.sisyphe.mobile.databinding.LibMarketFragmentProductDiscoverReditionBinding
import com.sisyphe.market.view.adapter.ProducrDiscoverReditionAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx

/**
 * 商品详情-发现-其他版本
 */
class ProductDiscoveReditionView(context: Context, attributeSet: AttributeSet? = null) :
    ConstraintLayout(context, attributeSet), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibMarketFragmentProductDiscoverReditionBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )


    private val mAdapter by lazy {
        ProducrDiscoverReditionAdapter(context)
    }

    private var spuCode: String? = null
    private var goodsList: MutableList<GoodsEntity>? = null

    init {

        initView()

    }


    private fun initView() {
        binding.libMarketViewProductDiscoverReditionRv.apply {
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
                        outRect.left = 12f.roundPx()
                    }
                    outRect.right = 4f.roundPx()
                }
            })
        }
        binding.libMarketViewProductDiscoverReditionMoreCl.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.otherVersionBookListActivity)
                .withString(
                    CommonConstant.BundleKey.SPU_CODE,
                    spuCode
                )
                .navigation()
        }
    }

    fun bindData(spuCode: String, goodsList: MutableList<GoodsEntity>) {
        this.spuCode = spuCode
        this.goodsList = goodsList
    }


    fun setSpuCode(spuCode: String) {
        requestProductVersons(spuCode)
    }


    private fun requestProductVersons(spuCode: String) {
        val params = PageMultiVersionBySpuRequest(
            pageNum = 1,
            pageSize = 10,
            spuCode = spuCode
        )
        marketHomeViewmodel.pageMultiVersionBySpu(params).observe(activity){
            it.response?.let { res ->
                if (res.data == null){
                    hideSelf()
                } else{
                    res.data?.let { goods ->
                        if (goods.records.isNotEmpty()) {
                            mAdapter.setData(goods.records)
                            showSelf()
                        } else {
                            hideSelf()
                        }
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