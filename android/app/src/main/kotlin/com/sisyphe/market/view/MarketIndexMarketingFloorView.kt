package com.sisyphe.market.view

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemMarketingFloorBinding
import com.sisyphe.market.fragment.adapter.MarketingFloorAdapter
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商城首页-运营楼层控件
 */
@AndroidEntryPoint
class MarketIndexMarketingFloorView(context: Context) : ConstraintLayout(context) {
    private val productEntitys = mutableListOf<GoodsEntity>()

    @Inject
    lateinit var mAdapter: MarketingFloorAdapter

    var binding: LibMarketIndexAdapterItemMarketingFloorBinding? = null

    init {
        binding = LibMarketIndexAdapterItemMarketingFloorBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        with(binding?.libMarketIndexAdapterItemMarketingFloorRecyclerView) {
            layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            val layoutManager = LinearLayoutManager(context)
            layoutManager.orientation = LinearLayoutManager.HORIZONTAL
            this?.layoutManager = layoutManager
            this?.adapter = mAdapter
        }
    }

    /**
     * 最后一次更新毫秒级
     */
    private var lastUpdateTimeMillis = 0L

    /**
     * 数据更新加载，优化高频率页面刷新（暂定5000毫秒）
     */
    fun updateMarketingFloor(marketingFloorEntity: MarketHomeConvertEntity) {
        val currentTimeMillis = System.currentTimeMillis()
        if (marketingFloorEntity.marketingFloor != null && (currentTimeMillis - lastUpdateTimeMillis) > 5000
        ) {
            lastUpdateTimeMillis = currentTimeMillis
            if (marketingFloorEntity.isDiv == true) {
                binding?.libMarketIndexAdapterItemMarketingFloorDiv?.visibility = VISIBLE
            } else {
                binding?.libMarketIndexAdapterItemMarketingFloorDiv?.visibility = GONE
            }

            val bgImageUrl = marketingFloorEntity.marketingFloor?.bgImage
            val title = marketingFloorEntity.marketingFloor?.title
            val subTitle = marketingFloorEntity.marketingFloor?.subTitle
            val type = marketingFloorEntity.marketingFloor?.layout

            if (type == 1) {
                binding?.libMarketIndexAdapterItemMarketingFloorAll?.visibility = VISIBLE

                (binding?.libMarketIndexAdapterItemMarketingFloorRecyclerView?.layoutParams as LayoutParams).topMargin =
                    9.roundPx()
            } else {
                binding?.libMarketIndexAdapterItemMarketingFloorAll?.visibility = INVISIBLE

                (binding?.libMarketIndexAdapterItemMarketingFloorRecyclerView?.layoutParams as LayoutParams).topMargin =
                    12.roundPx()
            }

            binding?.libMarketIndexAdapterItemMarketingFloorAll?.setRepeatClickListener {
                // 跳转商品组
                jumpNewAction(
                    linkType = marketingFloorEntity.marketingFloor?.linkType ?: "",
                    skipValue = marketingFloorEntity.marketingFloor?.skipValue,
                    skipName = marketingFloorEntity.marketingFloor?.skipName,
                    sourceName = "营销楼层"
                )
            }

            binding?.libMarketIndexAdapterItemMarketingFloorBg?.loadSrcImage(
                url = bgImageUrl ?: "",
                errorResource = R.drawable.lib_framework_shape_white,
                placeResource = R.drawable.lib_framework_shape_white,
            )
            if (bgImageUrl.isNullOrEmpty()) {
                binding?.libMarketIndexAdapterItemMarketingFloorAllTitle?.setTextColor(
                    Color.parseColor(
                        "#999999"
                    )
                )
                binding?.libMarketIndexAdapterItemMarketingFloorAllArrow?.setColorFilter(
                    Color.parseColor(
                        "#999999"
                    )
                )
            } else {
                binding?.libMarketIndexAdapterItemMarketingFloorAllTitle?.setTextColor(
                    Color.parseColor(
                        "#000000"
                    )
                )
                binding?.libMarketIndexAdapterItemMarketingFloorAllArrow?.setColorFilter(
                    Color.parseColor(
                        "#000000"
                    )
                )
            }
            binding?.libMarketIndexAdapterItemMarketingFloorTitle?.text = title
            binding?.libMarketIndexAdapterItemMarketingFloorSubTitle?.text = subTitle

            binding?.libMarketIndexAdapterItemMarketingFloorRecyclerView?.scrollToPosition(0)
            productEntitys.clear()
            productEntitys.addAll(marketingFloorEntity.qaRecommendBooks ?: mutableListOf())
            marketingFloorEntity.marketingFloor?.let { mAdapter.setData(it) }
        }
    }
}