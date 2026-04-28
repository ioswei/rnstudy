package com.sisyphe.gaea.provider

import com.sisyphe.gaea.pojo.mirror.request.MirrorHastuneAdRequest
import com.sisyphe.gaea.pojo.mirror.response.MirrorHatsuneAdResponse
import com.sisyphe.gaea.pojo.request.ProductDetailRequest
import com.sisyphe.gaea.pojo.response.ProductDetailResponseX
import com.sisyphe.gaea.retrofit.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductProvider @Inject constructor() {

    @Inject
    lateinit var retrofitClient: RetrofitClient

    suspend fun getDetail(request: ProductDetailRequest): Call<ProductDetailResponseX> {
        return withContext(Dispatchers.IO) {
            retrofitClient.productApi.getProductDetail(request)
        }
    }

    /**
     * 请求初音未来ad
     */
    suspend fun getStoreHatsuneBannerList(request: MirrorHastuneAdRequest): Call<MirrorHatsuneAdResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.productApi.findStoreBannerList(request)
        }
    }

}