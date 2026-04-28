package com.sisyphe.market.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.LinkEnums
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity

import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemQaRecommendBinding
import com.sisyphe.market.fragment.adapter.MarketQARecommendAdapter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商城首页-品管推荐控件
 */
@AndroidEntryPoint
class MarketIndexQARecommendView(context: Context) : ConstraintLayout(context) {
    private val productEntitys = mutableListOf<GoodsEntity>()

    @Inject
    lateinit var mAdapter: MarketQARecommendAdapter

    var binding: LibMarketIndexAdapterItemQaRecommendBinding? = null

    init {
        binding = LibMarketIndexAdapterItemQaRecommendBinding.inflate(LayoutInflater.from(context), this, true)
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
        jumpPage()
    }

    private fun initView() {
        with(binding?.libMarketIndexAdapterItemQaRecommendRecyclerView) {
            layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            val layoutManager = LinearLayoutManager(context)
            layoutManager.orientation = LinearLayoutManager.HORIZONTAL
            this?.layoutManager = layoutManager
            this?.adapter = mAdapter
        }
    }

    private fun jumpPage() {
        binding?.libMarketIndexAdapterItemQaRecommendAll?.setRepeatClickListener {
            // 商品组页面跳转（品管推荐分组ID传-1）
//            JumpActFromMarket.jumpToAct(
//                skipType = 3,
//                subSkipType = null,
//                value = "-1",
//                subSkipValue = "",
//                title = "品管推荐"
//            )
            jumpNewAction(
                linkType = LinkEnums.APP_INNER_GOOD_GROUP.name,
                skipValue = "-1",
                skipName = "品管推荐",
                sourceName = "商城页",
            )
        }
    }

    fun updateQARecommend(qaRecommendEntity: MarketHomeConvertEntity) {
        binding?.libMarketIndexAdapterItemQaRecommendRecyclerView?.scrollToPosition(0)
        productEntitys.clear()
        productEntitys.addAll(qaRecommendEntity.qaRecommendBooks ?: mutableListOf())
        mAdapter.setData(productEntitys)
    }
}