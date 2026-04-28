package com.sisyphe.gaea.api

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.CommonRequest
import com.sisyphe.gaea.pojo.request.ExquisiteSmallCardPageRequest
import com.sisyphe.gaea.pojo.request.HeavyCalendarRequest
import com.sisyphe.gaea.pojo.request.HeavyCalendarResponse
import com.sisyphe.gaea.pojo.request.HeavyDetailPageRequest
import com.sisyphe.gaea.pojo.request.HeavyHighValueRequest
import com.sisyphe.gaea.pojo.request.HeavyProductToggleWantedRequest
import com.sisyphe.gaea.pojo.response.ExclusiveBannerEntityResponse
import com.sisyphe.gaea.pojo.response.ExquisiteBigCardPageResponse
import com.sisyphe.gaea.pojo.response.ExquisiteSmallCardCategoryListResponse
import com.sisyphe.gaea.pojo.response.ExquisiteSmallCardPageResponse
import com.sisyphe.gaea.pojo.response.HeavyDetailPageResponse
import com.sisyphe.gaea.pojo.response.HeavyDetailResponse
import com.sisyphe.gaea.pojo.response.HeavyHighValueResponse
import com.sisyphe.gaea.pojo.response.IndexPagerEntityResponse
import com.sisyphe.gaea.pojo.response.PagerEntityExclusiveRequest
import com.sisyphe.gaea.pojo.response.PagerEntityRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * 重磅详情页面
 */
@Provider
@ViewModel
interface HeavyDetailApi {

    /**
     * 重磅分类列表
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/release-calendar/category-list")
    @ComposeSupport
    fun doGetHeavyDetailCategoryList(): Call<HeavyDetailResponse>

    /**
     * 重磅分类列表
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/release-calendar/page")
    @ComposeSupport
    fun doGetHeavyDetailPage(@Body request: HeavyDetailPageRequest): Call<HeavyDetailPageResponse>


    /**
     * 高值分类列表
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/valuable-collectible/page")
    @ComposeSupport
    fun doGetHighValueDetailPage(@Body request: HeavyHighValueRequest): Call<HeavyHighValueResponse>


    /**
     * 小卡片顶部一级分类列表(聚合页-精选新书)
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/exquisite/small-card-category-list")
    @ComposeSupport
    fun exquisiteSmallCardCategoryList(): Call<ExquisiteSmallCardCategoryListResponse>

    /**
     * 大卡片分页列表(聚合页-精选新书)
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/exquisite/big-card-page")
    @ComposeSupport
    fun exquisiteBigCardPage(@Body params: CommonRequest): Call<ExquisiteBigCardPageResponse>

    /**
     * 小卡片分页列表(聚合页-精选新书)
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/exquisite/small-card-page")
    @ComposeSupport
    fun exquisiteSmallCardPage(@Body params: ExquisiteSmallCardPageRequest): Call<ExquisiteSmallCardPageResponse>


    /**
     * 小卡片顶部一级分类列表(聚合页-即将上架)
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/soon-up/small-card-category-list")
    @ComposeSupport
    fun soonUpSmallCardCategoryList(): Call<ExquisiteSmallCardCategoryListResponse>

    /**
     * 大卡片分页列表(聚合页-即将上架)
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/soon-up/big-card-page")
    @ComposeSupport
    fun soonUpBigCardPage(@Body params: CommonRequest): Call<ExquisiteBigCardPageResponse>

    /**
     * 小卡片分页列表(聚合页-即将上架)
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/soon-up/small-card-page")
    @ComposeSupport
    fun soonUpSmallCardPage(@Body params: ExquisiteSmallCardPageRequest): Call<ExquisiteSmallCardPageResponse>

    /**
     * 重磅聚合页重磅单品日历数据
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/release-calendar/calendar")
    @ComposeSupport
    fun getHeavyListForCalendar(@Body request: HeavyCalendarRequest): Call<HeavyCalendarResponse>

    /**
     * 首页重磅商品想要、取消想要
     *
     * @From 2.0.0
     */
    @ComposeSupport
    @POST("/app-application-mall-api-v2/anonymous/release-calendar/agg/wanted")
    fun doToggleHeavyProductWanted(@Body request: HeavyProductToggleWantedRequest): Call<SuperResponse>

    /**
     * 独家专享小卡片
     * @From 2.9.0
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/exclusive/small-card-page")
    @ComposeSupport
    fun doGetExclusiveSpecialSList(@Body request: PagerEntityExclusiveRequest): Call<IndexPagerEntityResponse>


    /**
     * 独家专享大卡片
     * @From 2.9.0
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/exclusive/big-card-page")
    @ComposeSupport
    fun doGetExclusiveSpecialBList(@Body request: PagerEntityRequest): Call<ExclusiveBannerEntityResponse>


    /**
     * 独家专享顶部tabBar
     *
     * @From 2.9.0
     */
    @POST("/app-application-mall-api-v2/anonymous/agg/exclusive/small-card-category-list")
    @ComposeSupport
    fun doGetExclusiveSpecialTabList(): Call<ExquisiteSmallCardCategoryListResponse>
}