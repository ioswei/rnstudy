package com.sisyphe.market.fragment.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.graphics.drawable.toDrawable
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.pocket.doraemon.screenWidth
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.image.loadSrcSupportGif
import com.sisyphe.framework.widget.GridPagerSnapHelper
import com.sisyphe.gaea.pojo.market.entity.MarketHomeActConfigFloorEntity
import com.sisyphe.mobile.databinding.LibMarketHomeActFirstRecyclerBinding
import com.sisyphe.market.fragment.view.adapter.MarketHomeActFirstRecyclerAdapter
import com.sisyphe.toolkit.px
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商城首页-活动楼层（模板一：横向RecyclerView）控件
 */
@AndroidEntryPoint
class MarketHomeActFirstRecyclerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    @Inject
    lateinit var mAdapter: MarketHomeActFirstRecyclerAdapter

    private var binding =
        LibMarketHomeActFirstRecyclerBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        initView()
    }

    private fun initView() {
        binding.libMarketHomeActFirstRecyclerView.apply {

            layoutManager = GridLayoutManager(context, 1, LinearLayoutManager.HORIZONTAL, false)
            GridPagerSnapHelper(1, 3).attachToRecyclerView(this)
            adapter = mAdapter
        }
        binding.libMarketHomeActFirstRecyclerIndicator.bindRecyclerView(binding.libMarketHomeActFirstRecyclerView)
    }

    fun setData(actConfig: MarketHomeActConfigFloorEntity) {
        bindingConfig(actConfig)
        bindingContent(actConfig)
    }

    private fun bindingConfig(configFloor: MarketHomeActConfigFloorEntity) {
        val ext = configFloor.templateOneStyleExt
        binding.libMarketHomeActFirstRecyclerTitle.apply {
            text = ext?.floorTitle
            setTextColor(Color.parseColor(ext?.floorTitleFrontColor))
        }
        if (ext?.floorBackgroundStyle == 1) {
            binding.libMarketHomeActFirstRecyclerBackground.loadSrcSupportGif(
                url = ext.floorBackgroundUrl
            )
        } else if (ext?.floorBackgroundStyle == 2) {
            //背景颜色
            binding.libMarketHomeActFirstRecyclerBackground.setImageDrawable(Color.parseColor(ext.floorBackgroundColor).toDrawable())
        }
        binding.libMarketHomeActFirstRecyclerBackground.setRadius(4.px())

    }

    private fun bindingContent(configFloor: MarketHomeActConfigFloorEntity) {
        val configContentList = configFloor.styleList.filter { it.bannerType == 1 }
        mAdapter.setData(configContentList.toMutableList(), configFloor.templateOneStyleExt?.floorTitle ?: "")

        binding.libMarketHomeActFirstRecyclerIndicator.visibility = if (configContentList.size > 3) {
            VISIBLE
        } else {
            INVISIBLE
        }
    }

}