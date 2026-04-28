package com.sisyphe.gaea.provider

import com.gaea.annotation.Cache
import com.gaea.annotation.CachePolicy
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.NewUserAwardResponse
import com.sisyphe.gaea.entity.OptimalPriceCalculatorRequest
import com.sisyphe.gaea.entity.OptimalPriceCalculatorResponse
import com.sisyphe.gaea.entity.ProductGroupRequest
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.pojo.market.request.AppLabelTagRequest
import com.sisyphe.gaea.pojo.market.request.PresaleInfoRequest
import com.sisyphe.gaea.pojo.market.request.PresaleInspectRequest
import com.sisyphe.gaea.pojo.market.request.PresaleRemindRequest
import com.sisyphe.gaea.pojo.market.response.AppLabelTagResponse
import com.sisyphe.gaea.pojo.market.response.PresaleInfoListResponse
import com.sisyphe.gaea.pojo.market.response.PresaleQuantityResponse
import com.sisyphe.gaea.pojo.market.response.PresaleRemindResponse
import com.sisyphe.gaea.pojo.request.AnnualBrandDetailBaseInfoRequest
import com.sisyphe.gaea.pojo.request.AnnualBrandDetailProductListRequest
import com.sisyphe.gaea.pojo.request.ArticleCollectionListRequest
import com.sisyphe.gaea.pojo.request.BookDetailBrandRequest
import com.sisyphe.gaea.pojo.request.BrandDetailBaseInfoRequest
import com.sisyphe.gaea.pojo.request.BrandDetailProductListRequest
import com.sisyphe.gaea.pojo.request.BrandHomeCommonCategoryListRequest
import com.sisyphe.gaea.pojo.request.BrandHomeHotConcernListRequest
import com.sisyphe.gaea.pojo.request.BrandHomeThemeListRequest
import com.sisyphe.gaea.pojo.request.CulturalMuseumBrandProdcutListRequest
import com.sisyphe.gaea.pojo.request.CulturalMuseumImportantProdcutListRequest
import com.sisyphe.gaea.pojo.request.CulturalMuseumImportantProdcutPvRequest
import com.sisyphe.gaea.pojo.request.HotBrandDetailBaseInfoRequest
import com.sisyphe.gaea.pojo.request.HotBrandDetailProductListRequest
import com.sisyphe.gaea.pojo.request.ProductDetailVideoRequest
import com.sisyphe.gaea.pojo.request.ReadPlanActivityRequest
import com.sisyphe.gaea.pojo.request.ThemeBrandDetailBaseInfoRequest
import com.sisyphe.gaea.pojo.request.ThemeBrandDetailProductListRequest
import com.sisyphe.gaea.pojo.response.AnnualBrandDetailBaseInfoResponse
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.gaea.pojo.response.BookDetailVideoResponse
import com.sisyphe.gaea.pojo.response.BrandDetailBaseInfoResponse
import com.sisyphe.gaea.pojo.response.BrandDetailProductListResponse
import com.sisyphe.gaea.pojo.response.BrandHomeBannerResponse
import com.sisyphe.gaea.pojo.response.BrandHomeCommonCategoryConfigResponse
import com.sisyphe.gaea.pojo.response.BrandHomeGoodsUnPagerListResponse
import com.sisyphe.gaea.pojo.response.BrandHomeHotConfigResponse
import com.sisyphe.gaea.pojo.response.BrandHomeThemeConfigResponse
import com.sisyphe.gaea.pojo.response.BrandHomeThemeShareResponse
import com.sisyphe.gaea.pojo.response.ChildrenReadPlanHeadAndGoodsResponse
import com.sisyphe.gaea.pojo.response.CityCultureActivityListResponse
import com.sisyphe.gaea.pojo.response.CommonResponseXX
import com.sisyphe.gaea.pojo.response.CulturalMuseumAdResponse
import com.sisyphe.gaea.pojo.response.CulturalMuseumBannerResponse
import com.sisyphe.gaea.pojo.response.CulturalMuseumBrandCoverInfoResponse
import com.sisyphe.gaea.pojo.response.CulturalMuseumBrandTopTextInfoResponse
import com.sisyphe.gaea.pojo.response.CulturalMuseumImportantResponse
import com.sisyphe.gaea.pojo.response.CulturalMuseumKingDistrictResponse
import com.sisyphe.gaea.pojo.response.CulturalMuseumMarketingResponse
import com.sisyphe.gaea.pojo.response.CulturalMuseumProductListResponse
import com.sisyphe.gaea.pojo.response.CulturalMuseumProductPvResponse
import com.sisyphe.gaea.pojo.response.GetApiInvokeDegradationTimeResponse
import com.sisyphe.gaea.pojo.response.HotBrandDetailBaseInfoResponse
import com.sisyphe.gaea.pojo.response.PersonalHomepageCollectionGoodsResponse
import com.sisyphe.gaea.pojo.response.PersonalHomepageVideoResponse
import com.sisyphe.gaea.pojo.response.ReadPlanActivityResponse
import com.sisyphe.gaea.pojo.response.RecommendActivityResponse
import com.sisyphe.gaea.pojo.response.ThemeBrandDetailBaseInfoResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

@Provider
@ViewModel
interface MarketApi {

    /**
     * 主客态-商品收藏列表
     */
    @POST("/app-application-common-api-v2/anonymous/interaction/query-collection-goods-list")
    fun getCollectGoods(@Body params: ArticleCollectionListRequest): Call<PersonalHomepageCollectionGoodsResponse>

    /**
     * 预售提醒
     */
    @POST("/app-application-mall-api-v2/anonymous/presale/remind-by-spu-code")
    fun presaleRemind(@Body request: PresaleRemindRequest): Call<PresaleRemindResponse>

    /**
     * 主客态-获取收藏的视频(无权限查看返回200019状态码)
     */
    @POST("/app-application-common-api-v2/anonymous/interaction/query-collection-video-content-list")
    fun getCollectVideo(@Body request: ArticleCollectionListRequest): Call<PersonalHomepageVideoResponse>

    /**
     * 主客态-获取点赞的视频(无权限查看返回200019状态码)
     */
    @POST("/app-application-common-api-v2/anonymous/interaction/query-thumbs-video-content-list")
    fun getPraiseVideo(@Body request: ArticleCollectionListRequest): Call<PersonalHomepageVideoResponse>

    /**
     * 主客态-我的收藏-文化活动
     */
    @POST("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/collection/list")
    fun getCollectCulture(@Body request: ArticleCollectionListRequest): Call<CityCultureActivityListResponse>

    /**
     * 通过 spuCode 获取预售商品信息列表
     */
    @GET("/app-application-mall-api-v2/anonymous/presale/get-goods-presale-spu-info")
    @WithoutThreadSchedule
    fun getPresaleGoodsList(@Query("spuCode") spuCode: String): Call<PresaleInfoListResponse>

    /**
     * 获取预售商品限制数量
     */
    @POST("/app-application-mall-api-v2/anonymous/presale/get-presale-quantity")
    fun presaleQuantity(@Body request: PresaleInfoRequest): Call<PresaleQuantityResponse>

    /**
     * 预售立即购买验证
     */
    @POST("/app-application-mall-api-v2/anonymous/presale/purchase-inspect")
    fun presaleInspect(@Body request: PresaleInspectRequest): Call<SuperResponse>

    /**
     * 组合购买前检测
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/purchase-inspect")
    fun comboPurchaseCheck(@Body request: PresaleInspectRequest): Call<SuperResponse>

    /**
     * 商城推荐位商品分类(独家定制、精品推荐、新书上架、角落好书)
     */
    @POST("/app-application-mall-api-v2/anonymous/recommend/query-app-label-tag-list")
    @WithoutThreadSchedule
    fun getAppLabelTag(@Body request: AppLabelTagRequest): Call<AppLabelTagResponse>

    /**
     * 查询组合商品列表
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/combo-by-spu")
    fun getProductGroupList(@Body request: ProductGroupRequest): Call<ProductGroupResponse>

    /**
     * 判断用户是否有可领取礼包
     */
    @POST("/app-application-mall-api-v2/anonymous/coupon/get-first-login-activity-info")
    fun requestNewUserAward(): Call<NewUserAwardResponse>

    /**
     * 发券接口
     */
    @POST("/app-application-mall-api-v2/coupon/receive-first-login-activity")
    fun doDistributeAward(): Call<SuperResponse>

    /**
     * 阅读计划-最优解
     */
    @POST("/app-application-mall-api-v2/child/reading/calculator/optimalPriceCalculator")
    fun optimalPriceCalculator(@Body request: OptimalPriceCalculatorRequest): Call<OptimalPriceCalculatorResponse>


    /**
     * 阅读计划-限时活动
     */
    @POST("/app-application-mall-api-v2/anonymous/child/reading/findGoodsActivityList")
    fun getReadPlanGoodsActivity(@Body request: ReadPlanActivityRequest): Call<ReadPlanActivityResponse>


    /**
     * 阅读计划-购买弹窗商品列表
     */
    @POST("/app-application-mall-api-v2/anonymous/child/reading/findHeadAndGoods")
    fun findHeadAndGoods(@Body request: ReadPlanActivityRequest): Call<ChildrenReadPlanHeadAndGoodsResponse>

    /**
     * 获取商品详情页视频
     */
    @POST("/app-application-content-api-v2/anonymous/video/get-video-content-detail-by-condition")
    fun getProductDetailVideo(@Body request: ProductDetailVideoRequest): Call<BookDetailVideoResponse>

    /**
     * 获取商品详情页榜单
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/v2/list-record-rank")
    fun getProductDetailBrand(@Body request: BookDetailBrandRequest): Call<BookDetailBrandResponse>

    /**
     * 查询分类榜单基础信息
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-category-simple")
    fun getCategoryBrandBaseInfo(@Body request: BrandDetailBaseInfoRequest): Call<BrandDetailBaseInfoResponse>

    /**
     * 查询分类榜单列表
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-category-detail-goods")
    fun getCategoryBrandProductList(@Body request: BrandDetailProductListRequest): Call<BrandDetailProductListResponse>

    /**
     * 查询新书榜单基础信息
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-newbook-simple")
    fun getNewBookBrandBaseInfo(@Body request: BrandDetailBaseInfoRequest): Call<BrandDetailBaseInfoResponse>

    /**
     * 查询新书榜单列表
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-newbook-detail-goods")
    fun getNewBookBrandProductList(@Body request: BrandDetailProductListRequest): Call<BrandDetailProductListResponse>

    /**
     * 查询主题榜单基础信息
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-subject-simple")
    fun getThemeBrandBaseInfo(@Body request: ThemeBrandDetailBaseInfoRequest): Call<ThemeBrandDetailBaseInfoResponse>

    /**
     * 查询主题榜单列表
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-subject-detail-goods")
    fun getThemeBookBrandProductList(@Body request: ThemeBrandDetailProductListRequest): Call<BrandDetailProductListResponse>

    /**
     * 查询年度榜单基础信息
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-year-simple")
    fun getAnnualBrandBaseInfo(@Body request: AnnualBrandDetailBaseInfoRequest): Call<AnnualBrandDetailBaseInfoResponse>

    /**
     * 查询年度榜单列表
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-year-detail-goods")
    fun getAnnualBookBrandProductList(@Body request: AnnualBrandDetailProductListRequest): Call<BrandDetailProductListResponse>

    /**
     * 查询热门关注榜单基础信息
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-hot-focus-simple")
    fun getHotBrandBaseInfo(@Body request: HotBrandDetailBaseInfoRequest): Call<HotBrandDetailBaseInfoResponse>

    /**
     * 查询热门关注榜单列表(包含实时和一周)
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-hot-focus-detail-goods")
    fun getHotBrandProductList(@Body request: HotBrandDetailProductListRequest): Call<BrandDetailProductListResponse>

    /**
     * 榜单首页-banner
     */
    @GET("/app-application-mall-api-v2/anonymous/rank/v2/query-rank-banner")
    fun getBrandHomeBanner(): Call<BrandHomeBannerResponse>

    /**
     * 榜单首页-热门关注配置
     */
    @GET("/app-application-mall-api-v2/anonymous/rank/v2/query-hot-focus-goods-enums")
    fun getBrandHomeHotConfig(): Call<BrandHomeHotConfigResponse>

    /**
     * 榜单首页-热门关注榜列表
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-hot-focus-goods")
    fun doBrandHomeHotConcernList(@Body request: BrandHomeHotConcernListRequest): Call<BrandHomeGoodsUnPagerListResponse>

    /**
     * 榜单首页-热门关注榜列表（商城首页）
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-hot-focus-goods")
    @Cache(maxAge = 60 * 60 * 12, cachePolicy = CachePolicy.CACHE_ONLY)
    fun doBrandHomeHotConcernListForMarketIndex(@Body request: BrandHomeHotConcernListRequest): Call<BrandHomeGoodsUnPagerListResponse>

    /**
     * 榜单首页-新书畅销榜(分类)配置
     */
    @GET("/app-application-mall-api-v2/anonymous/rank/v2/query-category-by-newbook")
    fun getBrandHomeNewBookCategoryConfig(): Call<BrandHomeCommonCategoryConfigResponse>

    /**
     * 榜单首页-新书畅销榜单列表
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-newbook-goods")
    fun doBrandHomeNewBookCategoryList(@Body request: BrandHomeCommonCategoryListRequest): Call<BrandHomeGoodsUnPagerListResponse>

    /**
     * 榜单首页-新书畅销榜单列表（商城首页）
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-newbook-goods")
    @Cache(maxAge = 60 * 60 * 12, cachePolicy = CachePolicy.CACHE_ONLY)
    fun doBrandHomeNewBookCategoryListForMarketIndex(@Body request: BrandHomeCommonCategoryListRequest): Call<BrandHomeGoodsUnPagerListResponse>

    /**
     * 榜单首页-分类畅销榜(分类)配置
     */
    @GET("/app-application-mall-api-v2/anonymous/rank/v2/query-category-by-category")
    fun getBrandHomeCategoryConfig(): Call<BrandHomeCommonCategoryConfigResponse>

    /**
     * 榜单首页-分类畅销榜单列表
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-category-goods")
    fun doBrandHomeCategoryList(@Body request: BrandHomeCommonCategoryListRequest): Call<BrandHomeGoodsUnPagerListResponse>

    /**
     * 榜单首页-分类畅销榜单列表（商城首页）
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-category-goods")
    @Cache(maxAge = 60 * 60 * 24, cachePolicy = CachePolicy.CACHE_ONLY)
    fun doBrandHomeCategoryListForMarketIndex(@Body request: BrandHomeCommonCategoryListRequest): Call<BrandHomeGoodsUnPagerListResponse>

    /**
     * 榜单首页-主题畅销榜(分类)配置
     */
    @GET("/app-application-mall-api-v2/anonymous/rank/v2/query-subject-by-subject")
    fun getBrandHomeThemeConfig(): Call<BrandHomeThemeConfigResponse>

    /**
     * 榜单首页-主题畅销榜单列表
     */
    @POST("/app-application-mall-api-v2/anonymous/rank/v2/query-subject-goods")
    fun doBrandHomeThemeList(@Body request: BrandHomeThemeListRequest): Call<BrandHomeGoodsUnPagerListResponse>

    /**
     * 榜单首页-分享配置
     */
    @GET("/app-application-mall-api-v2/anonymous/rank/v2/query-homerank-shareconfig")
    fun getBrandHomeShareConfig(): Call<BrandHomeThemeShareResponse>

    /**
     * 文创馆-首页金刚区
     */
    @GET("/app-application-mall-api-v2/anonymous/culturalcreative/kingkongarea/query")
    fun getCulturalMuseumKingDistrict(): Call<CulturalMuseumKingDistrictResponse>

    /**
     * 文创馆-首页Banner
     */
    @GET("/app-application-mall-api-v2/anonymous/culturalcreative/banner/query")
    fun getCulturalMuseumBanner(@Query("type") type: String): Call<CulturalMuseumBannerResponse>

    /**
     * 文创馆-首页广告
     */
    @GET("/app-application-mall-api-v2/anonymous/culturalcreative/adconfig/list")
    fun getCulturalMuseumAd(): Call<CulturalMuseumAdResponse>

    /**
     * 文创馆-首页营销楼层
     */
    @POST("/app-application-mall-api-v2/anonymous/culturalcreative/floor/list")
//    @WithoutThreadSchedule
    fun doCulturalMuseumMarketing(): Call<CulturalMuseumMarketingResponse>

    /**
     * 文创馆-首页重点推荐
     */
    @GET("/app-application-mall-api-v2/anonymous/culturalcreative/featrec/list")
    fun getCulturalMuseumImportant(): Call<CulturalMuseumImportantResponse>

    /**
     * 文创馆-榜单顶部文案信息
     */
    @GET("/app-application-mall-api-v2/anonymous/culturalcreative/rank/top-post")
    fun getCulturalMuseumBrandTopTextInfo(): Call<CulturalMuseumBrandTopTextInfoResponse>


    /**
     * 文创馆-榜单封面图信息
     */
    @GET("/app-application-mall-api-v2/anonymous/culturalcreative/rank/image")
    @WithoutThreadSchedule
    fun getCulturalMuseumBrandCoverInfo(): Call<CulturalMuseumBrandCoverInfoResponse>

    /**
     * 文创馆-榜单分享配置
     */
    @GET("/app-application-mall-api-v2/anonymous/culturalcreative/rank/shareconfig")
    fun getCulturalMuseumBrandShareConfig(): Call<CommonResponseXX>

    /**
     * 文创馆-榜单商品列表
     */
    @POST("/app-application-mall-api-v2/anonymous/culturalcreative/rank/page")
    @WithoutThreadSchedule
    fun doCulturalMuseumBrandProductList(@Body request: CulturalMuseumBrandProdcutListRequest): Call<CulturalMuseumProductListResponse>

    /**
     * 文创馆-重点推荐商品列表
     */
    @POST("/app-application-mall-api-v2/anonymous/culturalcreative/featrec/page")
    fun doCulturalMuseumImportantProductList(@Body request: CulturalMuseumImportantProdcutListRequest): Call<CulturalMuseumProductListResponse>

    /**
     * 文创馆-重点推荐获取商品 PV
     */
    @POST("/app-application-mall-api-v2/anonymous/culturalcreative/featrec/pv")
    fun doCulturalMuseumImportantProductPv(@Body request: CulturalMuseumImportantProdcutPvRequest): Call<CulturalMuseumProductPvResponse>

    /**
     * 查询精选推荐的文化活动
     */
    @GET("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/recommend-activity")
    fun getRecommendActivity(): Call<RecommendActivityResponse>

    /**
     * 查询精选推荐的文化活动
     */
    @GET("/app-application-common-api-v2/anonymous/common/sys/get-api-invoke-degradation-time")
    fun getApiInvokeDegradationTime(): Call<GetApiInvokeDegradationTimeResponse>
}