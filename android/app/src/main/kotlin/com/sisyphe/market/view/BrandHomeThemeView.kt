package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.gaea.pojo.request.BrandHomeThemeListRequest
import com.sisyphe.gaea.pojo.response.BrandHomeGoodsUnPagerListResponse
import com.sisyphe.market.view.adapter.BrandHomeThemeAdapter
import com.sisyphe.mobile.databinding.LibMarketViewBrandHomeThemeBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 榜单（列表）首页-主题畅销榜
 *
 * 主题畅销榜顺序由后台配置
 */
@AndroidEntryPoint
class BrandHomeThemeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    @Inject
    lateinit var mAdapter: BrandHomeThemeAdapter
    private val mNullGoodsBeans = mutableListOf<BrandHomeGoodsUnPagerListResponse.BrandCommonEntity>()
    private val binding = LibMarketViewBrandHomeThemeBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        initView()
    }


    private fun initView() {
        with(binding.libMarketViewBrandHomeThemeRecyclerView) {
            val layoutManager = GridLayoutManager(context, 2, LinearLayoutManager.VERTICAL, false)
            this.layoutManager = layoutManager
            this.adapter = mAdapter
        }
    }

    /**
     * 请求主题畅销榜配置（分类）
     */
    fun requestConfig() {
        marketViewmodel.getBrandHomeThemeConfig().observe(activity) {
            val configBeans = it.response?.data ?: mutableListOf()
            if (configBeans.size > 0) {
                if (this.visibility == View.GONE) {
                    this.visibility = View.VISIBLE
                }
                mAdapter.clearData()
                val beans = mutableListOf<BrandHomeGoodsUnPagerListResponse.BrandCommonEntity>()
                configBeans.forEach { bean ->
                    beans.add(
                        BrandHomeGoodsUnPagerListResponse.BrandCommonEntity(
                            categoryCode = bean.subjectCode, categoryName = bean.subjectName
                        )
                    )
                }
                mNullGoodsBeans.clear()
                configBeans.forEach { bean ->
                    requestThemeList(code = bean.subjectCode, beans = beans)
                }
            } else {
                this.visibility = View.GONE
            }
        }
    }

    /**
     * 请求主题畅销榜列表数据
     */
    private fun requestThemeList(code: String, beans: MutableList<BrandHomeGoodsUnPagerListResponse.BrandCommonEntity>) {
        marketViewmodel.doBrandHomeThemeList(BrandHomeThemeListRequest(code))
            .observe(activity) {
                if ((it.response?.data?.size ?: 0) > 0) {
                    beans.forEach { bean ->
                        if (bean.categoryCode == code) {
                            bean.goodsBeans.addAll(it.response?.data ?: arrayListOf())
                        }
                    }
                } else {
                    beans.forEach { bean ->
                        if (code == bean.categoryCode) {
                            mNullGoodsBeans.add(bean)
                        }
                    }
                    beans.removeAll(mNullGoodsBeans)
                    mNullGoodsBeans.clear()
                }
                mAdapter.update(beans)
            }
    }

}