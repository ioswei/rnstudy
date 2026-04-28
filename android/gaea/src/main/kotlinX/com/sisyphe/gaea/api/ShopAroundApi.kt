package com.sisyphe.gaea.api

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.Tracker
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.request.NearByShopRequest
import com.sisyphe.gaea.pojo.request.ShopAroundActivitySearchRequest
import com.sisyphe.gaea.pojo.request.ShopAroundDetailAiRecommendReviewRequest
import com.sisyphe.gaea.pojo.request.ShopAroundDetailCollectRequest
import com.sisyphe.gaea.pojo.request.ShopAroundDetailQuery
import com.sisyphe.gaea.pojo.request.ShopAroundDetailTagCodeRequest
import com.sisyphe.gaea.pojo.request.ShopAroundDiscountRequest
import com.sisyphe.gaea.pojo.request.ShopAroundExclusiveList
import com.sisyphe.gaea.pojo.request.ShopAroundHomeRequest
import com.sisyphe.gaea.pojo.request.ShopAroundLocationRequest
import com.sisyphe.gaea.pojo.request.ShopAroundRecommendRequest
import com.sisyphe.gaea.pojo.request.ShopAroundRequest
import com.sisyphe.gaea.pojo.request.ShopAroundSaveTabRequest
import com.sisyphe.gaea.pojo.request.ShopAroundUninterestedRequest
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import com.sisyphe.gaea.pojo.response.ShopAroundBookTagResponse
import com.sisyphe.gaea.pojo.response.ShopAroundChildrenRecommendListResponse
import com.sisyphe.gaea.pojo.response.ShopAroundCouponResponse
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse
import com.sisyphe.gaea.pojo.response.ShopAroundDiscountImageResponse
import com.sisyphe.gaea.pojo.response.ShopAroundDiscountsListResponse
import com.sisyphe.gaea.pojo.response.ShopAroundDiscountsResponse
import com.sisyphe.gaea.pojo.response.ShopAroundExclusiveResponse
import com.sisyphe.gaea.pojo.response.ShopAroundHomeResponse
import com.sisyphe.gaea.pojo.response.ShopAroundLocationResponse
import com.sisyphe.gaea.pojo.response.ShopAroundResponse
import com.sisyphe.gaea.pojo.response.ShopAroundTagIsSelectResponse
import com.sisyphe.gaea.pojo.user.response.UserBasicResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * 逛店
 */
@Provider
@ViewModel
interface ShopAroundApi {

    /**
     * 逛店首页
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/home")
    @ComposeSupport
//    @Cache(cachePolicy = CachePolicy.CACHE_FIRST, maxAge = 60 * 60 * 24)
    fun doShopAroundHomePageList(@Body shopAroundHomeRequest: ShopAroundHomeRequest): Call<ShopAroundHomeResponse>

    /**
     * 商品详情
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/product-detail/query")
    @ComposeSupport
    fun doProductDetailQuery(@Body shopAroundDetailQuery: ShopAroundDetailQuery): Call<ShopAroundDetailQueryResponse>


    /**
     * 独家推荐tab列表
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/exclusive-recommend-category/list")
    @ComposeSupport
    @Tracker
    fun doExclusiveRecommendCategoryTab(@Body shopAroundExclusiveList: ShopAroundExclusiveList): Call<ShopAroundExclusiveResponse>


    /**
     * 主推商品tab分类列表
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/main-promoted-category/list")
    @ComposeSupport
    @Tracker
    fun doMainPromotedCategoryTab(@Body shopAroundExclusiveList: ShopAroundExclusiveList): Call<ShopAroundExclusiveResponse>


    /**
     * 重磅推荐List
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/heavy-recommend/page")
    @ComposeSupport
    @Tracker
    fun doGetHeavyRecommendPageList(@Body shopAroundRequest: ShopAroundRequest): Call<ShopAroundResponse>


    /**
     * 独家专享List
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/exclusive-recommend/page")
    @ComposeSupport
    @Tracker
    fun doGetExclusiveRecommendPageList(@Body shopAroundRequest: ShopAroundRequest): Call<ShopAroundResponse>


    /**
     * 主推商品list
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/main-promoted/page")
    @ComposeSupport
    @Tracker
    fun doGetMainPromotedPageList(@Body shopAroundRequest: ShopAroundRequest): Call<ShopAroundResponse>

    /**
     * 根据定位获取逛店模式
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/location/mode")
    fun doGetLocationMode(@Body shopAroundLocationRequest: ShopAroundLocationRequest): Call<ShopAroundLocationResponse>


    @POST("/app-application-content-api-v2/anonymous/store-visit/location/nearby-station/list")
    @ComposeSupport
    fun doGetNearbyStationList(@Body nearByShopRequest: NearByShopRequest): Call<NearByShopResponse>


    /**
     * 保存数据
     */
    @POST("/app-application-content-api-v2/store-visit/category-sort/save")
    @ComposeSupport
    fun doGetCategorySortSave(@Body nearByShopRequest: ShopAroundSaveTabRequest): Call<SuperResponse>

    /**
     * 获取用户基础信息
     */
    @GET("/app-application-common-api-v2/mine/statistics")
    @ComposeSupport
    fun getUserBasicInfo(): Call<UserBasicResponse>


    /**
     * 门店优惠分类tabBar
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/marketing/store-marketing-category/list")
    @ComposeSupport
    fun getToreMarketingCategoryList(@Body shopAroundHomeRequest: ShopAroundHomeRequest): Call<ShopAroundDiscountsResponse>

    /**
     * 门店优惠分类列表
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/marketing/store-activity/page")
    @ComposeSupport
    fun getStoreActivityPage(@Body shopAroundHomeRequest: ShopAroundDiscountRequest): Call<ShopAroundDiscountsListResponse>


    /**
     * 活动商品范围分页(逛店搜索)
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/marketing/activity-product/page")
    @ComposeSupport
    fun getActivityProductPage(@Body shopAroundHomeRequest: ShopAroundActivitySearchRequest): Call<ShopAroundResponse>

    /**
     * 重置优惠
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/marketing/recharge_discount/query")
    @ComposeSupport
    fun getRechargeDiscount(@Body shopAroundHomeRequest: ShopAroundHomeRequest): Call<ShopAroundDiscountImageResponse>


    /**
     * 可用优惠券分页
     */
    @POST("/app-application-content-api-v2/store-visit/store-available-coupon/page")
    @ComposeSupport
    fun getStoreAvailableCouponPag(@Body shopAroundDiscountRequest: ShopAroundDiscountRequest): Call<ShopAroundCouponResponse>


    /**
     * 收藏接口
     */
    @POST("/app-application-mall-api-v2/ope/goods/collect-from-store")
    @ComposeSupport
    fun getCollectFromStore(@Body shopAroundDetailCollectRequest: ShopAroundDetailCollectRequest): Call<SuperResponse>

    /**
     * 取消收藏接口
     */
    @POST("/app-application-mall-api-v2/ope/goods/cancel-collect-from-store")
    @ComposeSupport
    fun getCancelCollectFromStore(@Body shopAroundDetailCollectRequest: ShopAroundDetailCollectRequest): Call<SuperResponse>

    /**
     * 商品详情页AI推荐评价
     */
    @POST("/app-application-content-api-v2/store-visit/ai-recommend-text/review")
    @ComposeSupport
    fun getAiRecommendTextReview(@Body shopAroundDetailAiRecommendReviewRequest: ShopAroundDetailAiRecommendReviewRequest): Call<SuperResponse>

    /**
     * 查询AI荐书标签及用户数据
     */
    @POST("/app-application-content-api-v2/anonymous/store-visit/ai-recommend-book-tag/query")
    @ComposeSupport
    fun getBookTagQuery(@Body shopAroundDetailAiRecommendReviewRequest: ShopAroundDetailAiRecommendReviewRequest): Call<ShopAroundBookTagResponse>

    /**
     * 保存用户选择的AI简书标签
     */
    @POST("/app-application-content-api-v2/store-visit/ai-recommend-book-tag/save")
    @ComposeSupport
    fun saveBookTagQuery(@Body shopAroundDetailTagCodeRequest: ShopAroundDetailTagCodeRequest): Call<SuperResponse>

    /**
     * ai荐书卡片列表
     */
    @POST("/app-application-content-api-v2/store-visit/ai-recommend-book/recommend")
    @ComposeSupport
    fun getBookRecommend(@Body shopAroundRecommendRequest: ShopAroundRecommendRequest): Call<ShopAroundChildrenRecommendListResponse>


    /**
     * 不感兴趣
     */
    @POST("/app-application-content-api-v2/store-visit/ai-recommend-book/uninterested")
    @ComposeSupport
    fun setUninterested(@Body shopAroundUninterestedRequest: ShopAroundUninterestedRequest): Call<SuperResponse>

    /**
     * 获取是否保存过标签
     */
    @POST("/app-application-content-api-v2/store-visit/ai-recommend-book-tag/is-selected")
    @ComposeSupport
    fun getTagIsSelected(@Body shopAroundUninterestedRequest: ShopAroundUninterestedRequest): Call<ShopAroundTagIsSelectResponse>


}