package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.gaea.pojo.market.entity.RankingEntity
import com.sisyphe.gaea.pojo.request.BrandHomeHotConcernListRequest
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.market.view.adapter.BrandHomeHotConcernAdapter
import com.sisyphe.mobile.databinding.LibMarketViewBrandHomeHotConcernBinding

/**
 * 榜单（列表）首页-热门关注榜
 *
 * 1、包含分类：实时趋势、一周趋势
 *
 * 2、展示内容：商品封面图、商品名称、作者(含国籍；仅限图书)
 */
class BrandHomeHotConcernView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val rankingBookEntityList = arrayListOf<RankingEntity>()

    private var mAdapter: BrandHomeHotConcernAdapter = BrandHomeHotConcernAdapter(context)

    private val binding = LibMarketViewBrandHomeHotConcernBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        initView()
    }

    private fun initView() {
        with(binding.libMarketActivityBrandHomeHotConcernRecyclerView) {
            val layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
            this.layoutManager = layoutManager
            this.adapter = mAdapter
        }
    }

    /**
     * 请求热门关注榜配置（分类）
     */
    fun requestConfig() {
        rankingBookEntityList.clear()
        marketViewmodel.getBrandHomeHotConfig().observe(activity) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val configBeans = response.response?.data ?: arrayListOf()
                    if (configBeans.isNotEmpty()) {
                        configBeans.forEach { configBean ->
                            rankingBookEntityList.add(
                                RankingEntity(
                                    title = configBean.label,
                                    color = if (configBean.code == BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL) {
                                        "黑"
                                    } else {
                                        "红"
                                    },
                                    rankType = configBean.code
                                )
                            )
                            requestHotList(type = configBean.code)
                        }
                        this.visibility = View.VISIBLE
                    } else {
                        this.visibility = View.GONE
                    }
                }
            }
        }
    }

    /**
     * 请求热门关注榜列表
     */
    private fun requestHotList(type: BookDetailBrandResponse.BookDetailBrandEntity.RankType) {
        marketViewmodel.doBrandHomeHotConcernList(BrandHomeHotConcernListRequest(type)).observe(activity) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    rankingBookEntityList.forEach { bean ->
                        if (bean.rankType == type) {
                            bean.productBeans = response.response?.data ?: arrayListOf()
                        }
                    }

                    mAdapter.setDatas(rankingBookEntityList)
                }
            }
        }
    }
}