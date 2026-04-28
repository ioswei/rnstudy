package com.sisyphe.market.activity.view.cultural

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.sisyphe.gaea.pojo.market.request.MarketGroupProductRequest
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.response.CulturalMuseumMarketingResponse
import com.sisyphe.mobile.databinding.LibMarketActivityCulturalMuseumModelMarketingBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 文创馆营销楼层控件
 */
@AndroidEntryPoint
class CulturalMuseumMarketingView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context),
    CoroutineScope by MainScope() {

    private val binding = LibMarketActivityCulturalMuseumModelMarketingBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )

    fun refresh(block: ((isSuccess: Boolean) -> Unit)? = null) {
        requestMarketing(block)
    }

    /**
     * 请求营销楼层数据
     */
    private fun requestMarketing(block: ((isSuccess: Boolean) -> Unit)? = null) {
        marketViewmodel.doCulturalMuseumMarketing().observe(activity) { response ->
            response?.response?.let {
                launch(Dispatchers.IO) {
                    val deferredList =
                        mutableMapOf<String, Deferred<RemoteWrapResponse<MarketProductResponse>>>()
                    val marketingData = it.data
                    marketingData.forEach { entity ->
                        if (entity.floorType == "STANDARD" && entity.linkType == "APP_INNER_GOOD_GROUP") {
                            val childId = entity.skipValue
                            deferredList[childId] = asyncGroupProductRequest(childId)
                        }
                    }

                    val wrapResponseList = mutableMapOf<String, RemoteWrapResponse<MarketProductResponse>>()
                    deferredList.forEach { deferred ->
                        wrapResponseList[deferred.key] = deferred.value.await()
                    }

                    withContext(Dispatchers.Main) {
                        wrapResponseList.forEach { (key, value) ->
                            val dataList = value.response?.data?.records

                            marketingData.removeIf { entity ->
                                entity.floorType == "STANDARD" && entity.linkType == "APP_INNER_GOOD_GROUP" && entity.skipValue == key && dataList.isNullOrEmpty()
                            }

                            marketingData.filter { entity -> entity.floorType == "STANDARD" && entity.linkType == "APP_INNER_GOOD_GROUP" && entity.skipValue == key }.forEach { entity ->
                                if (!dataList.isNullOrEmpty()) {
                                    entity.goodsList = dataList
                                }
                            }
                        }
                        createItemView(marketingData)
                    }
                }
            }
            block?.invoke(response.response != null)
        }
    }

    /**
     * 请求并同步营销模块分组商品数据
     */
    private fun asyncGroupProductRequest(childId: String): Deferred<RemoteWrapResponse<MarketProductResponse>> {
        return async {
            marketHomeViewmodel.marketGroupProductsWithoutSchedule(
                MarketGroupProductRequest(
                    goodsGroupId = childId,
                    pageNum = 1,
                    pageSize = 20
                )
            )
        }
    }

    /**
     * 创建子营销楼层View
     */
    private fun createItemView(marketingBeans: MutableList<CulturalMuseumMarketingResponse.MarketingEntity>) {
        if (marketingBeans.size > 0) {
            this.visibility = VISIBLE
            binding.root.removeAllViews()
            marketingBeans.forEach {
                binding.root.addView(
                    CulturalMuseumMarketingItemView(
                        context = context,
                        marketingBean = it
                    )
                )
            }
        } else {
            this.visibility = GONE
        }
    }
}