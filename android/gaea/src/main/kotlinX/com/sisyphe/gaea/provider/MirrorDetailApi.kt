package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.mirror.request.MirrorAllProductRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorHastuneAdRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorStoreNewRequest
import com.sisyphe.gaea.pojo.mirror.response.*
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * 镜像店-店铺详情
 */
@Provider
@ViewModel
interface MirrorDetailApi {

    /**
     * 门店信息
     */
    @GET("/app-application-content-api-v2/anonymous/mirror/station/detail")
    fun getStoreInfo(@Query("stationCode") stationCode: String): Call<MirrorStoreInfoResponse>

    /**
     * 门店详情布局
     */
    @GET("/app-application-content-api-v2/anonymous/mirror/station/layout/home")
    fun getStoreShowLayout(@Query("stationCode") pageType: String): Call<MirrorStoreShowLayoutResponse>

    /**
     * 通过Code获取天地千问
     */
    @GET("/app-application-content-api-v2/anonymous/mirror/station/win-will/world-question")
    fun getQuestionByCode(@Query("code") code: String): Call<MirrorQuestionResponse>

    /**
     * 获取天地千问List
     */
    @GET("/app-application-content-api-v2/anonymous/mirror/station/win-will/world-question-list")
    fun getQuestionList(): Call<MirrorQuestionListResponse>

    /**
     * 商品信息列表（无缓存-大部分不需要缓存）
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/goods")
    fun postStoreProducts(@Body request: MirrorProductRequest): Call<MirrorProductsResponse>

    /**
     * 请求商品信息列表
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/travel-page")
    fun postTravelProducts(@Body request: MirrorProductRequest): Call<MirrorProductsResponse>

    /**
     * 镜像店全部商品
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/all-goods")
    fun getMirrorAllGoods(@Body request: MirrorAllProductRequest): Call<MirrorProductsResponse>

    /**
     * 查询镜像店畅销商品列表
     */
    @GET("/app-application-content-api-v2/anonymous/mirror/station/sell-well-goods")
    fun getBestSellingList(@Query("stationCode") stationCode: String): Call<BestSellingResponse>

    /**
     * 查询旅行店旅行专题
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/travel")
    fun getTravelList(@Body request: MirrorProductRequest): Call<TravelResponse>

    /**
     * 查询镜像店新书上架列表
     */
    @GET("/app-application-content-api-v2/anonymous/mirror/station/new-goods")
    fun getNewArriveList(@Query("stationCode") stationCode: String): Call<BestSellingResponse>

    /**
     * 查询镜像店店铺动态
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/dynamic")
    fun getStoreNews(@Body request: MirrorStoreNewRequest): Call<MirrorStoreNewResponse>

    /**
     * 查询镜像店店铺动态详情
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/dynamic/detail")
    fun getStoreNewsDetailV2(@Body request: MirrorStoreNewRequest): Call<MarketProductResponse>

    /**
     * 查询特色专区
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/win-will/featured-zone-goods")
    fun getCharacteristicZone(@Body request: MirrorProductRequest): Call<MirrorProductsResponse>

    /**
     * 问闻书店-热门主题列表
     */
    @GET("/app-application-content-api-v2/anonymous/mirror/station/win-will/hot-tag")
    fun getMirrorWinWillHotTheme(): Call<MirrorWinWillHotThemeResponse>

    /**
     * 执行初音未来广告
     */
    @POST("/app-application-content-api-v2/anonymous/store/activity/findStoreBannerList")
    fun findStoreBannerList(@Body request: MirrorHastuneAdRequest): Call<MirrorHatsuneAdResponse>
}