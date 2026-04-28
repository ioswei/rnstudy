package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.MirrorCategoryListRequest
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.mirror.request.CampaignMirrorStoreDetailRequest
import com.sisyphe.gaea.pojo.mirror.request.CampaignMirrorStoreListRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorListRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorSearchRequest
import com.sisyphe.gaea.pojo.mirror.request.RecordBuyRequest
import com.sisyphe.gaea.pojo.mirror.response.*
import com.sisyphe.gaea.pojo.request.MirrorHistoryRequest
import com.sisyphe.gaea.pojo.request.MirrorRecommendListRequest
import com.sisyphe.gaea.pojo.request.StoreListRequest
import com.sisyphe.gaea.pojo.response.CommonResponseX
import com.sisyphe.gaea.pojo.response.ProductCoordinateResponse
import com.sisyphe.gaea.pojo.response.StoreListResponse
import retrofit2.Call
import retrofit2.http.*

/**
 * 镜像店
 */
@Provider
@ViewModel
interface MirrorApi {

    @POST("/app-application-content-api-v2/anonymous/mirror/station/list")
    fun getMirrorListInCity(@Body request: MirrorListRequest): Call<MirrorListResponse>

    /**
     * 查询镜像店分类列表
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/categories")
    fun queryMirrorCategoryList(@Body request: MirrorCategoryListRequest): Call<MirrorAllCategoryResponse>

    @POST("/app-application-content-api-v2/anonymous/mirror/station/list-search")
    fun searchMirrorList(@Body request: MirrorSearchRequest): Call<MirrorSearchResponse>

    /**
     * 记录商品加购数量
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/record-add-car-num")
    fun addGoodsTypeRecord(@Body request: RecordBuyRequest): Call<SuperResponse>

    /**
     * 获取镜像店首页门店列表
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/get-home-mirror-info")
    fun requestMirrorStoreList(@Body request: MirrorListRequest): Call<MirrorStoreListResponse>

    /**
     * 查询全国34个省是否有门店
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/get-home-map-storeCount-info")
    fun requestMirrorStoreCountOnProvince(): Call<ProvinceMirrorStoreListResponse>

    /**
     * 记录镜像店访问
     */
    @FormUrlEncoded
    @POST("/app-application-content-api-v2/anonymous/mirror/station/save-mirror-last-record")
    fun recordMirrorStoreVisit(@Field("stationCode") stationCode: String): Call<SuperResponse>

    /**
     * 获取镜像店访问历史
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/visit-top")
    fun getMirrorStoreVisitHistoryList(@Body request: MirrorHistoryRequest): Call<MirrorStoreVisitHistoryListResponse>

    /**
     * 获取推荐门店列表
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/get-home-mirror-recommend-list")
    fun getRecommendMirrorStoreList(@Body request: MirrorRecommendListRequest): Call<RecommendMirrorStoreListResponse>

    /**
     * 获取活动门店列表
     */
    @POST("/app-application-content-api-v2/anonymous/store/activity/findStoreActivity")
    fun getCampaignMirrorStoreList(@Body request: CampaignMirrorStoreListRequest): Call<CampaignMirrorStoreListResponse>

    /**
     * 获取活动门店详情
     */
    @POST("/app-application-content-api-v2/anonymous/store/activity/findStoreActivityDetail")
    fun getCampaignMirrorStoreDetailList(@Body request: CampaignMirrorStoreDetailRequest): Call<CampaignMirrorStoreDetailResponse>

    /**
     * 获取指定站点详情
     */
    @GET("/app-application-content-api-v2/anonymous/mirror/station/query/queryStationByCode")
    fun queryStationByCode(@Query("stationCode") stationCode: String): Call<CommonResponseX<StoreInfoEntity>>

    /**
     * 获取指定站点详情（不过滤镜像店状态）
     */
    @GET("/app-application-content-api-v2/anonymous/mirror/station/query/queryAllStationByCode")
    fun queryAllStationByCode(@Query("stationCode") stationCode: String): Call<CommonResponseX<StoreInfoEntity>>

    /**
     * 门店列表(初音)
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/saleable-store")
    fun getStoreListAddress(@Body request: StoreListRequest): Call<StoreListResponse>

    /**
     * 获取商品落位信息
     */
    @GET("/app-application-mall-api-v2/anonymous/goods/getGoodsStationZone")
    fun requestProductCoordinate(@Query("spuCode") spuCode: String, @Query("stationCode") stationCode: String): Call<ProductCoordinateResponse>

}