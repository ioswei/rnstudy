package com.sisyphe.gaea.api

import com.gaea.annotation.Cache
import com.gaea.annotation.CachePolicy
import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.Tracker
import com.gaea.annotation.ViewModel
import com.sisyphe.gaea.pojo.response.BannerEntityResponse
import com.sisyphe.gaea.pojo.response.CalendarNoticeResponse
import com.sisyphe.gaea.pojo.response.CategoryBookEntityResponse
import com.sisyphe.gaea.pojo.response.CategoryEntityResponse
import com.sisyphe.gaea.pojo.response.IndexLayoutStructResponse
import com.sisyphe.gaea.pojo.response.IndexModuleEntityRequest
import com.sisyphe.gaea.pojo.response.IndexModulePagerEntityByIdRequest
import com.sisyphe.gaea.pojo.response.IndexModulePagerEntityRequest
import com.sisyphe.gaea.pojo.response.IndexPagerEntityResponse
import com.sisyphe.gaea.pojo.response.InsertBannerEntityResponse
import com.sisyphe.gaea.pojo.response.KingKongEntityResponse
import com.sisyphe.gaea.pojo.response.NewArrivalEntityResponse
import com.sisyphe.gaea.pojo.response.PagerEntityRequest
import com.sisyphe.gaea.pojo.response.RecommendBookEntityResponse
import com.sisyphe.gaea.pojo.response.SpecialLargeEntityResponse
import com.sisyphe.gaea.pojo.response.SpecialShortEntityResponse
import com.sisyphe.gaea.pojo.response.TileEntityResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Provider
@ViewModel
interface IndexGroupApi {

    /**
     * 首页布局结构数据
     *
     * @From 2.3.0
     */
    @POST("/app-application-mall-api-v2/anonymous/index/cache/home/v2")
    @ComposeSupport
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST, maxAge = 60 * 60 * 24)
    fun doGetIndexLayoutStruct(): Call<IndexLayoutStructResponse>

    /**
     * 首页贴片广告
     *
     * @From 2.3.0
     */
    @POST("/app-application-mall-api-v2/anonymous/home/heavy-selling-patch")
    @ComposeSupport
    fun doGetTile(): Call<TileEntityResponse>

    /**
     * banner
     *
     * @From 2.3.0
     */
    @POST("/app-application-mall-api-v2/anonymous/home/card/10001")
    @ComposeSupport
    fun doGetBanner(): Call<BannerEntityResponse>

    /**
     * 金刚区
     *
     * @From 2.3.0
     */
    @POST("/app-application-mall-api-v2/anonymous/home/card/10002")
    @ComposeSupport
    fun doGetKingKong(): Call<KingKongEntityResponse>

    /**
     * 大图商品
     *
     * @From 2.3.0
     */
    @POST("/app-application-mall-api-v2/anonymous/home/card/10004")
    @ComposeSupport
    fun doGetSpecialLarge(@Body request: IndexModulePagerEntityRequest): Call<SpecialLargeEntityResponse>

    /**
     * 小图商品
     *
     * @From 2.3.0
     */
    @POST("/app-application-mall-api-v2/anonymous/home/card/10005")
    @ComposeSupport
    fun doGetSpecialShort(@Body request: IndexModulePagerEntityRequest): Call<SpecialShortEntityResponse>

    /**
     * 新书
     *
     * @From 2.3.0
     */
    @POST("/app-application-mall-api-v2/anonymous/home/card/10007")
    @ComposeSupport
    fun doGetNewArrival(@Body request: IndexModulePagerEntityByIdRequest): Call<NewArrivalEntityResponse>

    /**
     * 新书-二级页面
     *
     * @From 2.3.0
     */
    @POST("/app-application-mall-api-v2/anonymous/home/card/10007/2")
    @ComposeSupport
    fun doGetNewArrivalSecond(@Body request: IndexModulePagerEntityByIdRequest): Call<NewArrivalEntityResponse>

    /**
     * 分类商品列表
     *
     * @From 2.3.0
     */
    @POST("/app-application-mall-api-v2/anonymous/home/card/10008/1")
    @ComposeSupport
    fun doGetCategoryBookList(@Body request: IndexModulePagerEntityByIdRequest): Call<CategoryBookEntityResponse>

    /**
     * 分类列表
     *
     * @From 2.3.0
     */
    @POST("/app-application-mall-api-v2/anonymous/home/card/10008/2")
    @ComposeSupport
    fun doGetCategoryList(@Body request: IndexModuleEntityRequest): Call<CategoryEntityResponse>

    /**
     * 推荐商品列表
     *
     * @From 2.3.0
     */
    @POST("/app-application-mall-api-v2/anonymous/home/card/10009")
    @ComposeSupport
    fun doGetRecommendBook(@Body request: IndexModulePagerEntityByIdRequest): Call<RecommendBookEntityResponse>

    /**
     * 阅历红点提醒
     *
     * @From 2.3.0
     */
    @GET("/app-application-content-api-v2/anonymous/content/calendar/get-switch/remind")
    @ComposeSupport
    fun doGetCalendarNotice(): Call<CalendarNoticeResponse>

    /**
     * 超高人气列表
     *
     * @From 2.9.0
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/high-popularity/small-card-page")
    @ComposeSupport
    fun doGetHighPopularList(@Body request: PagerEntityRequest): Call<IndexPagerEntityResponse>

}