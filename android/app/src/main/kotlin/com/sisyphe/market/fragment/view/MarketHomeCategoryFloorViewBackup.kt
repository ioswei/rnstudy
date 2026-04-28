package com.sisyphe.market.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.gaea.entity.GoodsCategoryEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketHomeCategoryFloorBackupBinding
import com.sisyphe.market.fragment.view.adapter.MarketHomeCategoryFloorAdapter
import com.sisyphe.toolkit.LeftSnapHelper
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商城首页-分类楼层控件
 */
@AndroidEntryPoint
class MarketHomeCategoryFloorViewBackup @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs),
    ViewModelAccessor by ViewModelInjector(context) {

    private var binding = LibMarketHomeCategoryFloorBackupBinding.inflate(LayoutInflater.from(context), this, true)
    private val mAdapter = MarketHomeCategoryFloorAdapter()
    private var categoryEntity: GoodsCategoryEntity? = null


    init {
        val snapHelper = LeftSnapHelper()
        snapHelper.setLeftPadding(0)
        snapHelper.attachToRecyclerView(binding.libMarketHomeCategoryFloorContent)
        binding.libMarketHomeCategoryFloorContent.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
            adapter = mAdapter
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    when(newState) {
                        RecyclerView.SCROLL_STATE_DRAGGING -> {
                            // 正在拖拽
                        }
                        RecyclerView.SCROLL_STATE_IDLE -> {
                            // 滑动停止
                            val firstVisiblePosition = (layoutManager as LinearLayoutManager).findFirstVisibleItemPosition()
                            for (i in 0 until  mAdapter.itemCount) {
                                if (i == firstVisiblePosition) {
                                    mAdapter.notifyItemChanged(i, "mask-hide")
                                } else {
                                    mAdapter.notifyItemChanged(i, "mask-show")
                                }
                            }
                        }
                        RecyclerView.SCROLL_STATE_SETTLING -> {
                            // 惯性滑动中
                        }
                    }
                }
            })
        }
        bindData()
    }

    fun bindData(categoryEntity: GoodsCategoryEntity? = null) {
        this.categoryEntity = categoryEntity
        this.categoryEntity = GoodsCategoryEntity(
            categoryName = "历史文化"
        )
        if (this.categoryEntity == null) {
            visibility = GONE
        } else {
            binding.libMarketHomeCategoryFloorTitle.apply {
                text = this@MarketHomeCategoryFloorViewBackup.categoryEntity?.categoryName ?: ""
            }
            getData()
        }
    }

    /**
     * 请求列表数据
     */
    private fun getData() {
        val homeFloorBeanList = mutableListOf<HomeFloorBean>()
        for (i in 0..4) {
            val goodsEntityList = mutableListOf<GoodsEntity>()
            for (j in 0..10) {
                goodsEntityList.add(
                    GoodsEntity(
                        imgUrl = "https://obs-sisyspzt.obs.cn-north-1.myhuaweicloud.com:443/2021/IMG_101/APP_IMG_101/BK000000000015A5A001.jpg",
                        salePrice = 19.21 + j
                    )
                )
            }
            val homeFloorBean = HomeFloorBean(
                categoryEntity = GoodsCategoryEntity(
                    categoryName = "历史文化-子分类${i}",
                    categoryDescription = "这是一个了解中国历史的好机会，这是一个了解中国历史的。${i}"
                ),
                data = goodsEntityList
            )
            homeFloorBeanList.add(homeFloorBean)
            if (i == 1) {
                homeFloorBeanList.add(
                    HomeFloorBean(
                        categoryEntity = GoodsCategoryEntity(
                            categoryName = "这是一个广告信息",
                        ),
                        data = HomeFloorBean.AdBean(
                            url= "https://imagespzt.sisyphe.top/2023/08/24/c36bb851-a420-47f9-a766-593345aa60d645.png"
                        )
                    )
                )
            }
        }
        mAdapter.setData(homeFloorBeanList)
    }

    /**
     * 分类实体
     */
    data class HomeFloorBean(
        val categoryEntity: GoodsCategoryEntity? = null,
        val data: Any = "",
    ) {
        /**
         * 广告实体
         */
        data class AdBean(
            val id: String = "",
            val title: String = "",
            val url: String = "",
        )

    }

}