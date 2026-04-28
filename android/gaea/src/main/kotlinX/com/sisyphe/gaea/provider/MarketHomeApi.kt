package com.sisyphe.gaea.provider

import com.gaea.annotation.Cache
import com.gaea.annotation.CachePolicy
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import com.sisyphe.gaea.entity.ChildEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.market.request.AddOrUpdateBabyRequest
import com.sisyphe.gaea.pojo.market.request.DelBabyRequest
import com.sisyphe.gaea.pojo.market.request.ListTopicBySpuRequest
import com.sisyphe.gaea.pojo.market.request.MarketGroupProductRequest
import com.sisyphe.gaea.pojo.market.request.MarketHomeCategoryDetailCategoryRequest
import com.sisyphe.gaea.pojo.market.request.MarketHomeCategoryDetailProductListRequest
import com.sisyphe.gaea.pojo.market.request.MarketHomeCategoryFloorInfoRequest
import com.sisyphe.gaea.pojo.market.request.MarketHomeCategoryFloorTabPageRequest
import com.sisyphe.gaea.pojo.market.request.MarketHomeCategoryFloorTabShowRequest
import com.sisyphe.gaea.pojo.market.request.MarketProductRequest
import com.sisyphe.gaea.pojo.market.request.PageMultiVersionBySpuRequest
import com.sisyphe.gaea.pojo.market.request.SearchHomeFutureReadingRequest
import com.sisyphe.gaea.pojo.market.response.ListTopicBySpuResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeActConfigFloorResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeBannerResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeCategoryDetailCategoryResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeCategoryDetailProductListResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeCategoryFloorInfoResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeCategoryFloorResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeCategoryFloorTabPageResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeCategoryFloorTabShowResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeCommonResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeHotPlanResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeHotWordResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeKingResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeMarketingFloorResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeNewPeopleResponse
import com.sisyphe.gaea.pojo.market.response.MarketHomeSellResponse
import com.sisyphe.gaea.pojo.market.response.MarketNewBookProductResponse
import com.sisyphe.gaea.pojo.market.response.MarketProductFilterCodesResponse
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.market.response.QueryFutureReadingListTagResponse
import com.sisyphe.gaea.pojo.request.BaseRequest
import com.sisyphe.gaea.pojo.request.ExclusiveGoodsRequest
import com.sisyphe.gaea.pojo.request.MarketCategoryProductsRequest
import com.sisyphe.gaea.pojo.response.BannerResponseX
import com.sisyphe.gaea.pojo.response.CommonResponseX
import com.sisyphe.gaea.pojo.response.CommonResponseXX
import com.sisyphe.gaea.pojo.response.CommonResponseXXX
import com.sisyphe.gaea.pojo.response.ExclusiveFilterResponse
import com.sisyphe.gaea.pojo.response.ExclusiveGoodsResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * 储值卡接口
 */
@Provider
@ViewModel
interface MarketHomeApi {

    /**
     * 顶部文案
     * 字段：
     * data 文案内容
     */
    @GET("/app-application-mall-api-v2/anonymous/recommend/get-top-copywriting")
    @WithoutThreadSchedule
    fun marketTopDesc(): Call<CommonResponseXX>

//    /**
//     * 焦点图查询
//     * 实体
//     */
//    @GET("/app-application-mall-api-v2/anonymous/recommend/focus/get-focus-list")
//    @WithoutThreadSchedule
//    @Deprecated("新商城使用marketHomeBanner")
//    fun marketBanners(): Call<MarketHomeCommonResponse>

    /**
     * 营销楼层
     */
    @POST("/app-application-common-api-v2/anonymous/marketFloor/getMarketFloorForApp")
    @WithoutThreadSchedule
    @Cache(maxAge = 60 * 30, cachePolicy = CachePolicy.CACHE_ONLY)
    fun marketingFloor(): Call<MarketHomeMarketingFloorResponse>

    /**
     * 精选推荐
     */
    @GET("/app-application-mall-api-v2/anonymous/recommend/select-recommend-list")
    @WithoutThreadSchedule
    fun marketChoiceRecommend(): Call<MarketHomeCommonResponse>

    /**
     * 新书速递（APP获取推荐好物、最新上架、限时特惠、角落好书、独家定制）
     */
    @POST("/app-application-mall-api-v2/anonymous/recommend/query-app-label-goods-list")
    @WithoutThreadSchedule
    @Cache(maxAge = 60 * 30, cachePolicy = CachePolicy.CACHE_ONLY)
    fun marketProducts(@Body params: MarketProductRequest): Call<MarketProductResponse>

    /**
     * 新品速递（商城首页）
     */
    @POST("/app-application-mall-api-v2/anonymous/new-goods/home-list")
    @WithoutThreadSchedule
    fun marketNewBookProducts(): Call<MarketNewBookProductResponse>

    /**
     * 西西弗榜单（榜单位管理-获取榜单分类，根据分类使用以前的查询接口再查询商品）
     */
    @GET("/app-application-mall-api-v2/anonymous/rank/v2/query-rank-config")
    @Cache(maxAge = 60 * 60 * 12, cachePolicy = CachePolicy.CACHE_FIRST)
    fun marketRankingConfig(): Call<MarketHomeCommonResponse>

    /**
     * 搜索热词
     */
    @GET("/app-application-mall-api-v2/anonymous/recommend/query-hot-words")
    @WithoutThreadSchedule
    @Cache(maxAge = 60 * 30, cachePolicy = CachePolicy.CACHE_ONLY)
    fun marketSearchHot(): Call<MarketHomeCommonResponse>

    /**
     * 特色专区
     */
    @POST("/app-application-mall-api-v2/anonymous/recommend/query-features-area")
    @WithoutThreadSchedule
    @Cache(maxAge = 60 * 30, cachePolicy = CachePolicy.CACHE_ONLY)
    fun marketFeatureArea(): Call<MarketHomeCommonResponse>

    /**
     * 分类找书-楼层管理
     * 字段：
     * categoryCode 分类编码
     * categoryName 分类名称
     * floorTitle 楼层标题
     * sort 排序序号
     */
    @GET("/app-application-mall-api-v2/anonymous/mall-config/get-category-goods-floor-config-list")
    @WithoutThreadSchedule
    @Cache(maxAge = 60 * 30, cachePolicy = CachePolicy.CACHE_ONLY)
    fun marketCategorySearchFloor(): Call<MarketHomeCommonResponse>

    /**
     * 名家作品
     */
    @GET("/app-application-mall-api-v2/anonymous/recommend/famous-author-query")
    @WithoutThreadSchedule
    @Cache(maxAge = 60 * 30, cachePolicy = CachePolicy.CACHE_ONLY)
    fun marketWriter(): Call<MarketHomeCommonResponse>

    /**
     * 大奖书系
     */
    @GET("/app-application-mall-api-v2/anonymous/recommend/grand-prize-book-query")
    @WithoutThreadSchedule
    @Cache(maxAge = 60 * 30, cachePolicy = CachePolicy.CACHE_ONLY)
    fun marketPrizeBook(): Call<MarketHomeCommonResponse>

    /**
     * 出版社推荐
     */
    @GET("/app-application-mall-api-v2/anonymous/recommend/press-recommend-query")
    @WithoutThreadSchedule
    @Cache(maxAge = 60 * 30, cachePolicy = CachePolicy.CACHE_ONLY)
    fun marketPressRecommend(): Call<MarketHomeCommonResponse>

    /**
     * 品管推荐
     */
    @POST("/app-application-mall-api-v2/anonymous/recommend/query-gm-goods")
    @WithoutThreadSchedule
    @Cache(maxAge = 60 * 30, cachePolicy = CachePolicy.CACHE_ONLY)
    fun marketQARecommend(@Body request: MarketGroupProductRequest): Call<MarketProductResponse>

    /**
     * 商城-首页-分类商品列表
     */
    @POST("/app-application-mall-api-v2/anonymous/recommend/list-by-category")
    @WithoutThreadSchedule
    @Cache(maxAge = 60 * 60 * 24, cachePolicy = CachePolicy.CACHE_ONLY)
    fun marketFloorCategoryProducts(@Body request: MarketCategoryProductsRequest): Call<MarketProductResponse>

    /**
     * 商城-商品分组列表
     */
    @POST("/app-application-mall-api-v2/anonymous/recommend/goods-group/query-detail-by-goods-groupId")
    @WithoutThreadSchedule
    fun marketGroupProducts(@Body request: MarketGroupProductRequest): Call<MarketProductResponse>

    /**
     * 少儿馆-商品分组列表（同商城-商品分组列表一个接口）
     */
    @POST("/app-application-mall-api-v2/anonymous/recommend/goods-group/query-detail-by-goods-groupId")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    fun childGroupProducts(@Body request: MarketGroupProductRequest): Call<MarketProductResponse>

    /**
     *查询商品筛选码表
     */
    @GET("/app-application-mall-api-v2/anonymous/recommend/get_goods_filter_enum")
    fun queryProductFilterCodes(): Call<MarketProductFilterCodesResponse>

    /**
     * 宝贝列表
     */
    @POST("/app-application-mall-api-v2/child/baby/findBabyList")
    fun findBabyList(@Body request: BaseRequest): Call<CommonResponseXXX<ChildEntity>>

    /**
     * 创建或编辑宝贝
     */
    @POST("/app-application-mall-api-v2/child/baby/addOrUpdateBaby")
    fun addOrUpdateBaby(@Body request: AddOrUpdateBabyRequest): Call<SuperResponse>

    /**
     * 删除宝贝
     */
    @POST("/app-application-mall-api-v2/child/baby/delBaby")
    fun delBaby(@Body request: DelBabyRequest): Call<SuperResponse>

    /**
     * 向前阅读分页列表tag获取
     */
    @GET("/app-application-mall-api-v2/child/future/query-future-reading-list-tag")
    fun queryFutureReadingListTag(@Query("age") age: Int): Call<QueryFutureReadingListTagResponse>

    /**
     * 向前阅读搜索
     */
    @POST("/app-application-mall-api-v2/child/future/search-home-future-reading")
    fun searchHomeFutureReading(@Body request: SearchHomeFutureReadingRequest): Call<CommonResponseX<PageEntity<GoodsEntity>>>

    /**
     * 获取默认年龄文案
     */
    @GET("/app-application-mall-api-v2/child/ageCopywriting/default")
    fun ageCopyWritingDefault(): Call<CommonResponseXX>

    /**
     * 本书主题
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/v2/list-topic-by-spu")
    fun listTopicBySpu(@Body params: ListTopicBySpuRequest): Call<ListTopicBySpuResponse>

    /**
     * 商品多版本分页查询
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/v2/page-multi-version-by-spu")
    fun pageMultiVersionBySpu(@Body params: PageMultiVersionBySpuRequest): Call<CommonResponseX<PageEntity<GoodsEntity>>>


    /**
     * 获取独家定制筛选项
     * 1.15.0替换原接口：app-application-mall-api-v2/anonymous/exclusive/customized/findFilterItems
     */
    @GET("/app-application-mall-api-v2/anonymous/exclusive/customized/v2/findFilterItems")
    @WithoutThreadSchedule
    fun getExclusiveFilterItems(): Call<ExclusiveFilterResponse>

    /**
     * 获取独家定制banner
     */
    @WithoutThreadSchedule
    @POST("/app-application-mall-api-v2/anonymous/exclusive/customized/findBanners")
    fun getExclusiveBanners(): Call<BannerResponseX>

    /**
     * 分页查询独家定制商品
     * 1.15.0替换原接口：app-application-mall-api-v2/anonymous/exclusive/customized/findGoodsPage
     */
    @POST("/app-application-mall-api-v2/anonymous/exclusive/customized/v2/findGoodsPage")
    @WithoutThreadSchedule
    fun getExclusiveGoods(@Body request: ExclusiveGoodsRequest): Call<ExclusiveGoodsResponse>

    /**
     * 商城-Banner焦点图
     */
    @GET("/app-application-mall-api-v2/anonymous/recommend/focus/get-focus-list")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    fun marketHomeBanner(): Call<MarketHomeBannerResponse>

    /**
     * 金刚区
     */
    @GET("/app-application-mall-api-v2/anonymous/kingkong/v2/get-kingkong-area-category-list")
    @WithoutThreadSchedule
    @Cache(maxAge = 60 * 60 * 12, cachePolicy = CachePolicy.CACHE_ONLY)
    fun marketKingArea(): Call<MarketHomeCommonResponse>

    /**
     * 商城-金刚区
     */
    @GET("/app-application-mall-api-v2/anonymous/kingkong/v2/2.1/get-kingkong-area-category-list")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    fun marketHomeKing(): Call<MarketHomeKingResponse>

    /**
     * 营销（促销）楼层
     */
    @POST("/app-application-mall-api-v2/anonymous/promotion/floor/findPromotionFloorAll")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    fun marketHomeSell(): Call<MarketHomeSellResponse>

    /**
     * 商城-大家都在看（热词搜索）
     */
    @GET("/app-application-mall-api-v2/anonymous/hot-search-words/select")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    fun marketHomeHotWord(): Call<MarketHomeHotWordResponse>

    /**
     * 商城-大家都在看（热词搜索）
     */
    @GET("/app-application-mall-api-v2/anonymous/hot-plan-config/select")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    fun marketHomeHotPlan(): Call<MarketHomeHotPlanResponse>

    /**
     * 商城-大家都在看（热词搜索）
     */
    @GET("/app-application-mall-api-v2/anonymous/new-user-zone/query-img-config")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    fun marketHomeNewPeople(): Call<MarketHomeNewPeopleResponse>

    /**
     * 商城-分类楼层(不包含商品数据)
     */
    @GET("/app-application-mall-api-v2/anonymous/category/floor/list")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    fun marketHomeCategoryFloorList(): Call<MarketHomeCategoryFloorResponse>

    /**
     * 商城-分类楼层详情
     */
    @POST("/app-application-mall-api-v2/anonymous/category/floor/info")
    @WithoutThreadSchedule
    fun marketHomeCategoryFloorInfo(@Body params: MarketHomeCategoryFloorInfoRequest): Call<MarketHomeCategoryFloorInfoResponse>

    /**
     * 商城-楼层的tab显示
     */
    @POST("/app-application-mall-api-v2/anonymous/category/floor/tabShow")
    @WithoutThreadSchedule
    fun marketHomeCategoryFloorTabShow(@Body params: MarketHomeCategoryFloorTabShowRequest): Call<MarketHomeCategoryFloorTabShowResponse>

    /**
     * 商城-楼层tab分页查询
     */
    @POST("/app-application-mall-api-v2/anonymous/category/floor/tabPage")
    @WithoutThreadSchedule
    fun marketHomeCategoryFloorTabPage(@Body params: MarketHomeCategoryFloorTabPageRequest): Call<MarketHomeCategoryFloorTabPageResponse>

    /**
     * 商城-营销活动楼层
     */
    @GET("/app-application-mall-api-v2/anonymous/activity-floor-config/select")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    fun marketHomeActConfigFloor(): Call<MarketHomeActConfigFloorResponse>

    /**
     * 商城-分类详情-分类
     */
    @POST("/app-application-mall-api-v2/anonymous/category/floor/categoryContentNames")
    @WithoutThreadSchedule
    fun marketHomeCategoryFloorCategory(@Body params: MarketHomeCategoryDetailCategoryRequest): Call<MarketHomeCategoryDetailCategoryResponse>

    /**
     * 商城-分类详情-分类
     */
    @POST("/app-application-mall-api-v2/anonymous/category/floor/page")
    @WithoutThreadSchedule
    fun marketHomeCategoryFloorProductList(@Body params: MarketHomeCategoryDetailProductListRequest): Call<MarketHomeCategoryDetailProductListResponse>

}