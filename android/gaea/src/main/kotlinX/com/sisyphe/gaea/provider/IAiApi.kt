package com.sisyphe.gaea.provider

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.Tracker
import com.gaea.annotation.ViewModel
import com.sisyphe.gaea.pojo.mirror.request.AiLBSRequest
import com.sisyphe.gaea.pojo.mirror.request.AiLBSResponse
import com.sisyphe.gaea.pojo.mirror.request.AiMirrorListRequest
import com.sisyphe.gaea.pojo.mirror.request.AiMirrorListResponse
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryEntity
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryResponse
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductRequest
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse
import com.sisyphe.gaea.pojo.request.CouponListsRequest
import com.sisyphe.gaea.pojo.request.NearByShopRequest
import com.sisyphe.gaea.pojo.request.ShopAroundProblemQueryRequest
import com.sisyphe.gaea.pojo.response.AiDefaultQuestionResponse
import com.sisyphe.gaea.pojo.response.AiDynamicQuestionResponse
import com.sisyphe.gaea.pojo.response.CouponResponseX
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import com.sisyphe.gaea.pojo.response.UserDynamicQRCodeResponse
import com.sisyphe.gaea.pojo.user.response.STTTokenResponse
import com.sisyphe.gaea.pojo.user.response.UserBasicResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Provider
@ViewModel
interface IAiApi {

    /**
     * 获取用户基础信息
     */
    @GET("/app-application-common-api-v2/mine/statistics")
    @ComposeSupport
    @Tracker
    fun getUserBasicInfo(): Call<UserBasicResponse>

    /**
     * 获取 STT Token
     */
    @GET("/app-application-common-api-v2/anonymous/common/token/nls")
    fun getNuiToken(): Call<STTTokenResponse>

    /**
     * 获取用户动态码
     */
    @GET("/app-application-common-api-v2/user/app-dynamic-qrcode-info")
    @ComposeSupport
    @Tracker
    fun getDynamicQRCode(): Call<UserDynamicQRCodeResponse>

    /**
     * 商品详情获取附近门店
     */
    @ComposeSupport
    @POST("/app-application-mall-api-v2/anonymous/goods/v2/list-near-station")
    @Tracker
    fun queryNearByShop(@Body request: NearByShopRequest): Call<NearByShopResponse>

    /**
     * 根据用户的经纬度查询附近的门店
     */
    @POST("/app-application-common-api-v2/anonymous/ai/station/by-user-location/query")
    @ComposeSupport
    fun requestLBSInfo(@Body request: AiLBSRequest): Call<AiLBSResponse>

    /**
     * 获取推荐文案
     */
    @GET("/app-application-common-api-v2/anonymous/common/chat/userGuide")
    @ComposeSupport
    fun requestDefaultQuestion(): Call<AiDefaultQuestionResponse>


    /**
     * 新版获取推荐文案
     */
    @GET("/app-application-common-api-v2/anonymous/common/chat/dynamicProblem?source=AI")
    @ComposeSupport
    fun requestDynamicProblemQuestion(): Call<AiDynamicQuestionResponse>

    /**
     * 新版获取推荐文案
     */
    @GET("/app-application-common-api-v2/anonymous/common/chat/dynamicProblem?source=STORE_VISIT")
    @ComposeSupport
    fun requestDynamicProblemQuestionStoreVisit(): Call<AiDynamicQuestionResponse>

    /**
     * 新版获取推荐文案,支持spucode
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/product-ai-dynamic-problem/query")
    @ComposeSupport
    fun requestDynamicProblemQuery(@Body shopAroundProblemQueryRequest: ShopAroundProblemQueryRequest): Call<AiDynamicQuestionResponse>

    /**
     * 获取商品所在城市门店库存
     */
    @POST("/app-application-common-api-v2/anonymous/ai/station/stock/by-city/query")
    @ComposeSupport
    fun requestMirrorStoreList(@Body request: AiMirrorListRequest): Call<AiMirrorListResponse>

    /**
     * 搜索商品
     */
    @POST("/app-application-common-api-v2/anonymous/common/chat/fetch")
    @ComposeSupport
    @Tracker
    fun searchProductList(@Body request: AiSearchProductRequest): Call<AiSearchProductResponse>

    /**
     * 优惠券列表
     */
    @POST("/app-application-common-api-v2/mine/coupons/list")
    @ComposeSupport
    @Tracker
    fun couponList(@Body request: CouponListsRequest): Call<CouponResponseX>

    /**
     * 获取ai商品搜索结果
     */
    @POST("/app-application-common-api-v2/anonymous/common/chat/fetch")
    @ComposeSupport
    @Tracker
    fun searchByKeysForAi(@Body request: AiSearchProductRequest): Call<AiSearchProductResponse>

    /**
     * 请求ai历史记录
     */
    @POST("/app-application-common-api-v2/anonymous/history/page")
    @ComposeSupport
    fun searchHistoryDetail(@Body request: AiRequestHistoryEntity): Call<AiRequestHistoryResponse>

}