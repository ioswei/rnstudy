package com.sisyphe.market.activity.view.cultural

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.gaea.pojo.request.SearchShadingRequest
import com.sisyphe.mobile.databinding.LibMarketActivityCulturalMuseumModelSearchBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope

/**
 * 文创馆搜索控件
 */
@AndroidEntryPoint
class CulturalMuseumSearchView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context),
    CoroutineScope by MainScope() {

    private val binding = LibMarketActivityCulturalMuseumModelSearchBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )

    init {
        requestChannelRollMarquee()
    }

    /**
     * 获取搜索滚动数据
     * @param searchShadingChannel 搜索渠道,可用值:1-商城,2-首页,3-少儿馆,4-门店找书
     */
    private fun requestChannelRollMarquee() {
        // 这里需要添加后端接口文创馆搜索词类型，请参考searchShadingChannel字段取值（文创馆：5）
        searchViewModel.getShadingByChannel(SearchShadingRequest(searchShadingChannel = "5"))
            .observe(activity) { shadingBean ->
                val shadingList = mutableListOf<String>()
                shadingBean.cacheResponse?.data.let { rollMarqueeBeans ->
                    rollMarqueeBeans?.forEach { shading ->
                        shadingList.add(shading.shadingKey)
                    }
                }
                binding.libMarketActivityCulturalMuseumSearchBarIcon.setColorFilter(
                    Color.parseColor(
                        "#7A7A7A"
                    )
                )
                binding.libMarketActivityCulturalMuseumSearchBarRollMarquee.setTextColor(
                    Color.parseColor(
                        "#999999"
                    )
                )
                binding.libMarketActivityCulturalMuseumSearchBarFont.alpha = .85f

                if (shadingList.isEmpty()) shadingList.add("搜索")
                binding.libMarketActivityCulturalMuseumSearchBarRollMarquee.startWithList(
                    shadingList
                )
                binding.libMarketActivityCulturalMuseumSearchBarRollMarquee.setOnItemClickListener { position, _ ->
                    ARouter.getInstance()
                        .build(Router.ActivityScope.searchChildrenActivity)
                        .withString(CommonConstant.BundleKey.SEARCH_SHADING, shadingList[position])
                        .withString(CommonConstant.BundleKey.SOURCE_FROM, "文创馆")
                        .withString(CommonConstant.BundleKey.SOURCE_FROM_ROUTER, Router.FragmentScope.marketCulturalFragment)
                        .navigation()
                }
            }
    }

}