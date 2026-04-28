package com.sisyphe.gaea.provider


import com.gaea.annotation.Cache
import com.gaea.annotation.CachePolicy
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.sisyphe.gaea.pojo.response.MarketCategoryListResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.POST

@Provider
@ViewModel
interface CategoryApi {

    /**
     * 新版商城分类
     */
    @GET("/app/uploadOriginal/custom/app-mall-front-category.json")
    @Cache(maxAge = 60 * 60 * 24, cachePolicy = CachePolicy.CACHE_ONLY)
    fun marketCategoryList(): Call<MarketCategoryListResponse>

    /**
     * 查询前台类目树(新版商城榜单列表分类)
     */
    @POST("/app-application-mall-api-v2/anonymous/category/front-classified-category-list")
    @Cache(maxAge = 60 * 60 * 24, cachePolicy = CachePolicy.CACHE_ONLY)
    fun listCategoryList(): Call<MarketCategoryListResponse>

}