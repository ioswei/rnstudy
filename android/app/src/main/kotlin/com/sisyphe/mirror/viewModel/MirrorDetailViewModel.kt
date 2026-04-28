package com.sisyphe.mirror.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.sisyphe.gaea.exec.IExecutor
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.mirror.request.MirrorAllProductRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorHastuneAdRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorStoreNewRequest
import com.sisyphe.gaea.pojo.mirror.response.BestSellingResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorHatsuneAdResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorProductsResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorQuestionListResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorQuestionResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorStoreInfoResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorStoreNewResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorStoreShowLayoutResponse
import com.sisyphe.gaea.pojo.request.ProductDetailRequest
import com.sisyphe.gaea.pojo.response.GetNumberResponseX
import com.sisyphe.gaea.pojo.response.ProductDetailResponseX
import com.sisyphe.gaea.provider.FocusCardViewProvider
import com.sisyphe.gaea.provider.MirrorDetailProvider
import com.sisyphe.gaea.provider.ProductProvider
import dagger.hilt.android.scopes.ActivityScoped
import kotlinx.coroutines.launch
import javax.inject.Inject

@ActivityScoped
class MirrorDetailViewModel @Inject constructor() : ViewModel() {

    @Inject
    lateinit var provider: MirrorDetailProvider

    @Inject
    lateinit var providerProduct: ProductProvider

    @Inject
    lateinit var providerComment: FocusCardViewProvider

    @Inject
    lateinit var executor: IExecutor

    /**
     * 获取门店信息（GET）
     */
    fun getStoreInfo(stationCode: String): MutableLiveData<RemoteWrapResponse<MirrorStoreInfoResponse>> {
        return MutableLiveData<RemoteWrapResponse<MirrorStoreInfoResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    MirrorStoreInfoResponse.serializer(),
                    provider.getStoreInfo(stationCode)
                )
                it.value = response
            }
        }
    }

    /**
     * 获取门店商品布局（GET）
     */
    fun getStoreShowLayout(stationCode: String): MutableLiveData<RemoteWrapResponse<MirrorStoreShowLayoutResponse>> {
        return MutableLiveData<RemoteWrapResponse<MirrorStoreShowLayoutResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    MirrorStoreShowLayoutResponse.serializer(),
                    provider.getStoreShowLayout(stationCode)
                )
                it.value = response
            }
        }
    }

    /**
     * 通过Code获取天地千问
     */
    fun getQuestionByCode(stationCode: String): MutableLiveData<RemoteWrapResponse<MirrorQuestionResponse>> {
        return MutableLiveData<RemoteWrapResponse<MirrorQuestionResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    MirrorQuestionResponse.serializer(),
                    provider.getQuestionByCode(stationCode)
                )
                it.value = response
            }
        }
    }

    /**
     * 获取天地千问List
     */
    fun getQuestionList(): MutableLiveData<RemoteWrapResponse<MirrorQuestionListResponse>> {
        return MutableLiveData<RemoteWrapResponse<MirrorQuestionListResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    MirrorQuestionListResponse.serializer(),
                    provider.getQuestionList()
                )
                it.value = response
            }
        }
    }

    fun getAppMainCommentCount(
        refType: Int,
        refId: String
    ): MutableLiveData<RemoteWrapResponse<GetNumberResponseX>> {
        return MutableLiveData<RemoteWrapResponse<GetNumberResponseX>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    GetNumberResponseX.serializer(),
                    providerComment.getAppMainCommentCount(refType, refId)
                )
                it.value = response
            }
        }
    }

    /**
     * 获取门店商品（POST）
     */
    fun doStoreProducts(request: MirrorProductRequest): MutableLiveData<RemoteWrapResponse<MirrorProductsResponse>> {
        return MutableLiveData<RemoteWrapResponse<MirrorProductsResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    MirrorProductsResponse.serializer(),
                    provider.doStoreProducts(request)
                )
                it.value = response
            }
        }
    }

    /**
     * 镜像店全部商品
     */
    fun getMirrorAllGoods(request: MirrorAllProductRequest): MutableLiveData<RemoteWrapResponse<MirrorProductsResponse>> {
        return MutableLiveData<RemoteWrapResponse<MirrorProductsResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    MirrorProductsResponse.serializer(),
                    provider.getMirrorAllGoods(request)
                )
                it.value = response
            }
        }
    }

    /**
     * 本店畅销
     */
    fun getBestSellingList(stationCode: String): MutableLiveData<RemoteWrapResponse<BestSellingResponse>> {
        return MutableLiveData<RemoteWrapResponse<BestSellingResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    BestSellingResponse.serializer(),
                    provider.getBestSellingList(stationCode)
                )
                it.value = response
            }
        }
    }

    /**
     * 新书上架
     */
    fun getNewArriveList(stationCode: String): MutableLiveData<RemoteWrapResponse<BestSellingResponse>> {
        return MutableLiveData<RemoteWrapResponse<BestSellingResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    BestSellingResponse.serializer(),
                    provider.getNewArriveList(stationCode)
                )
                it.value = response
            }
        }
    }

    /**
     * 查询店铺动态
     */
    fun getStoreNews(request: MirrorStoreNewRequest): MutableLiveData<RemoteWrapResponse<MirrorStoreNewResponse>> {
        return MutableLiveData<RemoteWrapResponse<MirrorStoreNewResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    MirrorStoreNewResponse.serializer(),
                    provider.getStoreNews(request)
                )
                it.value = response
            }
        }
    }

    /**
     * 查询店铺动态详情
     */
    fun getStoreNewsDetail(request: MirrorStoreNewRequest): MutableLiveData<RemoteWrapResponse<MarketProductResponse>> {
        return MutableLiveData<RemoteWrapResponse<MarketProductResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    MarketProductResponse.serializer(),
                    provider.getStoreNewsDetail(request)
                )
                it.value = response
            }
        }
    }

    /**
     * 查询特色专区
     */
    fun getCharacteristicZone(request: MirrorProductRequest): MutableLiveData<RemoteWrapResponse<MirrorProductsResponse>> {
        return MutableLiveData<RemoteWrapResponse<MirrorProductsResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    MirrorProductsResponse.serializer(),
                    provider.getCharacteristicZone(request)
                )
                it.value = response
            }
        }
    }

    /**
     * 获取商品详情
     */
    fun getProductDetail(request: ProductDetailRequest): MutableLiveData<RemoteWrapResponse<ProductDetailResponseX>> {
        return MutableLiveData<RemoteWrapResponse<ProductDetailResponseX>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    ProductDetailResponseX.serializer(),
                    providerProduct.getDetail(request)
                )
                it.value = response
            }
        }
    }

    fun getHatsuneBannerList(request: MirrorHastuneAdRequest): MutableLiveData<RemoteWrapResponse<MirrorHatsuneAdResponse>> {
        return MutableLiveData<RemoteWrapResponse<MirrorHatsuneAdResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    MirrorHatsuneAdResponse.serializer(),
                    providerProduct.getStoreHatsuneBannerList(request)
                )
                it.value = response
            }
        }
    }

}