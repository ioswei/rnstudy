package com.sisyphe.market.activity.view.cultural

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.gaea.pojo.response.CulturalMuseumKingDistrictResponse
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.view.adapter.CulturalMuseumKingDistrictAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityCulturalMuseumModelKingDistrictBinding
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.slice
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import com.stx.xhb.androidx.transformers.Transformer
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope

/**
 * 文创馆-金刚区控件
 */
@AndroidEntryPoint
class CulturalMuseumKingDistrictView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context),
    CoroutineScope by MainScope() {

    private val binding = LibMarketActivityCulturalMuseumModelKingDistrictBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )

    fun refresh(block: ((isSuccess: Boolean) -> Unit)? = null) {
        requestData(block)
    }

    /**
     * 请求金刚区数据
     */
    private fun requestData(block: ((isSuccess: Boolean) -> Unit)? = null) {
        //金刚区数据请求
        marketViewmodel.getCulturalMuseumKingDistrict().observe(activity) {
            if ((it.response != null) && (it.response?.data?.size ?: 0) > 0) {
                visibility = VISIBLE
                val kingDistrictBeans = it.response?.data ?: mutableListOf()
                bindData(dealCovertData(kingDistrictBeans))
            } else {
                visibility = GONE
            }
            block?.invoke(it.response != null)
        }
    }

    /**
     * 页面数据绑定
     */
    private fun bindData(dataList: MutableList<BannerItem>) {
        binding.libMarketActivityCulturalMuseumKingDistrictRectangle.apply {
            if (dataList.size <= 1) {
                setWeight(widthWeightValue = 375f,heightWeightValue = 230f)
            }else{
                setWeight(widthWeightValue = 375f,heightWeightValue = 240f)
            }
        }
        with(binding.libMarketActivityCulturalMuseumKingDistrictBanner) {
            setBannerData(
                R.layout.lib_market_activity_cultural_museum_model_king_district_container,
                dataList
            )
            loadImage { _, model, view, _ ->
                val bannerItem = model as BannerItem

                val recyclerView =
                    view.findViewById<RecyclerView>(R.id.lib_market_activity_cultural_museum_model_king_district_container_recycler_view)

                val mAdapter = CulturalMuseumKingDistrictAdapter()
                recyclerView.apply {
                    adapter = mAdapter
                    layoutManager =
                        GridLayoutManager(context, 5)

                }

                mAdapter.setData(bannerItem.kingBeans)
            }
            setPageTransformer(Transformer.Default)
        }
    }

    /**
     * 数据转换和处理
     */
    private fun dealCovertData(kingBeans: MutableList<CulturalMuseumKingDistrictResponse.KingDistrictEntity>): MutableList<BannerItem> {
        val items = mutableListOf<BannerItem>()
        val arrayList = kingBeans.slice(size = 10)
        arrayList.forEach { bean ->
            items.add(BannerItem(bean))
        }
        return items
    }

    /**
     * xbanner相关数据模型
     */
    data class BannerItem(
        val kingBeans: MutableList<CulturalMuseumKingDistrictResponse.KingDistrictEntity>,
    ) : SimpleBannerInfo() {
        override fun getXBannerUrl(): Any {
            return ""
        }
    }
}