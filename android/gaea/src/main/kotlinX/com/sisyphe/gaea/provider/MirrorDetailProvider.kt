package com.sisyphe.gaea.provider

import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.mirror.request.MirrorAllProductRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorStoreNewRequest
import com.sisyphe.gaea.pojo.mirror.response.BestSellingResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorProductsResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorQuestionListResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorQuestionResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorStoreInfoResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorStoreNewResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorStoreShowLayoutResponse
import com.sisyphe.gaea.retrofit.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 镜像店-店铺详情
 */
@Singleton
class MirrorDetailProvider @Inject constructor() {

    @Inject
    lateinit var retrofitClient: RetrofitClient

    /**
     * 获取门店店铺信息
     */
    suspend fun getStoreInfo(stationCode: String): Call<MirrorStoreInfoResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.mirrorDetailApi.getStoreInfo(stationCode)
        }
    }

    /**
     * 获取门店店铺详情布局信息
     */
    suspend fun getStoreShowLayout(stationCode: String): Call<MirrorStoreShowLayoutResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.mirrorDetailApi.getStoreShowLayout(stationCode)
        }
    }

    /**
     * 通过Code获取天地千问
     */
    suspend fun getQuestionByCode(code: String): Call<MirrorQuestionResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.mirrorDetailApi.getQuestionByCode(code)
        }
    }

    /**
     * 获取天地千问List
     */
    suspend fun getQuestionList(): Call<MirrorQuestionListResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.mirrorDetailApi.getQuestionList()
        }
    }

    /**
     * 商品信息列表
     */
    suspend fun doStoreProducts(request: MirrorProductRequest): Call<MirrorProductsResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.mirrorDetailApi.postStoreProducts(request)
        }
    }

    /**
     * 镜像店全部商品
     */
    suspend fun getMirrorAllGoods(request: MirrorAllProductRequest): Call<MirrorProductsResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.mirrorDetailApi.getMirrorAllGoods(request)
        }
    }

    /**
     * 本店畅销
     */
    suspend fun getBestSellingList(stationCode: String): Call<BestSellingResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.mirrorDetailApi.getBestSellingList(stationCode)
        }
    }

    /**
     * 新书上架
     */
    suspend fun getNewArriveList(stationCode: String): Call<BestSellingResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.mirrorDetailApi.getNewArriveList(stationCode)
        }
    }

    /**
     * 店铺动态
     */
    suspend fun getStoreNews(request: MirrorStoreNewRequest): Call<MirrorStoreNewResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.mirrorDetailApi.getStoreNews(request)
        }
    }

    /**
     * 店铺动态详情
     */
    suspend fun getStoreNewsDetail(request: MirrorStoreNewRequest): Call<MarketProductResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.mirrorDetailApi.getStoreNewsDetailV2(request)
        }
    }

    /**
     * 特色专区
     */
    suspend fun getCharacteristicZone(request: MirrorProductRequest): Call<MirrorProductsResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.mirrorDetailApi.getCharacteristicZone(request)
        }
    }

}