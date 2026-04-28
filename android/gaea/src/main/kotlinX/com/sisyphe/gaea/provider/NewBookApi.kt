package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.sisyphe.gaea.pojo.market.request.*
import com.sisyphe.gaea.pojo.market.response.*
import com.sisyphe.gaea.pojo.response.NewBookCategoryGoodsResponse
import com.sisyphe.gaea.pojo.response.NewBookHotGoodsResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Provider
@ViewModel
interface NewBookApi {

    /**
     * APP商城前台类目
     */
    @GET("/app-application-mall-api-v2/anonymous/book-dash/queryTag")
    fun getFrontCategory(): Call<MarketFrontCategoryResponse>

    /**
     * 人气新品（推荐）
     */
    @GET("/app-application-mall-api-v2/anonymous/book-dash/query-top")
    fun getQueryHotProduct(): Call<NewBookHotGoodsResponse>

    /**
     * 分类商品
     */
    @POST("/app-application-mall-api-v2/anonymous/book-dash/query-page")
    fun doQueryCategoryProduct(@Body request: NewBookProductRequest): Call<NewBookCategoryGoodsResponse>

    /**
     * 新品速递前台类目
     */
    @POST("/app-application-mall-api-v2/anonymous/new-goods/list-front-category")
    fun doNewBookFrontCategory(@Body request: NewBookCategoryRequest): Call<MarketFrontCategoryResponse>

    /**
     * 新品速递人气新品
     */
    @POST("/app-application-mall-api-v2/anonymous/new-goods/list-popularity-new")
    fun doNewBookHotProduct(@Body request: NewBookHotProductRequest): Call<NewBookHotGoodsResponse>

    /**
     * 新品速递分类商品
     */
    @POST("/app-application-mall-api-v2/anonymous/new-goods/page-new")
    fun doNewCategoryProduct(@Body request: NewBookProductRequest): Call<NewBookCategoryGoodsResponse>

    /**
     * 新品速递分类商品
     */
    @POST("/app-application-mall-api-v2/anonymous/new-goods/page-popularity-new")
    fun doNewCategoryPopularityProduct(@Body request: NewBookProductRequest): Call<NewBookCategoryGoodsResponse>
}