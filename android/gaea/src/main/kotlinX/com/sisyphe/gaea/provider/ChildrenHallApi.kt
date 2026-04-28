package com.sisyphe.gaea.provider

import com.gaea.annotation.Cache
import com.gaea.annotation.CachePolicy
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.response.PageEntity
import com.sisyphe.gaea.entity.GoodsAndAdvertEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.childrens.Theme2ChildrenCategoryResponse
import com.sisyphe.gaea.entity.childrens.ThemeAgeTag2ChildrenCategoryResponse
import com.sisyphe.gaea.entity.childrens.ThemeProduct2ChildrenCategoryResponse
import com.sisyphe.gaea.entity.childrens.ThemeTag2ChildrenCategoryResponse
import com.sisyphe.gaea.entity.childrens.request.ChildrenHallBrandProductListRequest
import com.sisyphe.gaea.entity.childrens.response.*
import com.sisyphe.gaea.pojo.CommonRequest
import com.sisyphe.gaea.pojo.market.request.ChildrenCategoryThemeProductRequest
import com.sisyphe.gaea.pojo.market.request.ChildrenCategoryThemeTagRequest
import com.sisyphe.gaea.pojo.request.*
import com.sisyphe.gaea.pojo.response.*
import retrofit2.Call
import retrofit2.http.*

@Provider
@ViewModel
interface ChildrenHallApi {

    /**
     * 少儿馆榜单列表
     */
    @GET("/app-application-mall-api-v2/anonymous/child/rank/list")
    fun getChildrenHallBrandList(): Call<ChildrenHallBrandListResponse>

    /**
     * 少儿馆榜单商品列表
     */
    @POST("/app-application-mall-api-v2/anonymous/child/rank/detail")
    fun getChildrenHallBrandProductList(@Body request: ChildrenHallBrandProductListRequest): Call<ChildrenHallBrandProductListResponse>

    /**
     * 全部分类-年龄分类
     */
    @GET("/app-application-mall-api-v2/anonymous/child/category/list-age-tag")
    @WithoutThreadSchedule
    fun getChildrenCategoryAgeTag(): Call<ThemeAgeTag2ChildrenCategoryResponse>

    /**
     * 少儿主题（获取一级分类）
     */
    @GET("/app-application-mall-api-v2/anonymous/child/category/list-child-topic-category")
    @WithoutThreadSchedule
    fun getChildrenCategoryTheme(): Call<Theme2ChildrenCategoryResponse>

    /**
     * 少儿主题标签查询（根据一级分类和年龄标签）
     */
    @POST("/app-application-mall-api-v2/anonymous/child/category/list-child-topic-tag")
    @WithoutThreadSchedule
    fun getChildrenCategoryThemeTag(@Body request: ChildrenCategoryThemeTagRequest): Call<ThemeTag2ChildrenCategoryResponse>

    /**
     * 分类商品查询（根据少儿主题标签和年龄标签），商品类可以通用
     */
    @POST("/app-application-mall-api-v2/anonymous/child/category/list-goods-by-child-tag")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    fun getChildrenCategoryThemeProduct(@Body request: ChildrenCategoryThemeProductRequest): Call<ThemeProduct2ChildrenCategoryResponse>

    /**
     * 查询对应宝贝年龄的顶部图片
     */
    @POST("/app-application-mall-api-v2/anonymous/child/topImage/findTopImage")
    fun getChildrenHallTopImage(@Body request: QueryChildMatchPictureRequest): Call<ChildrenHallTopImageResponse>

    /**
     * 少儿馆首页顶部文案
     */
    @GET("/app-application-mall-api-v2/anonymous/child/topCopywriting/get")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    fun getChildrenHallTopCopywriting(): Call<ChildrenHallTopCopywritingResponse>

    /**
     * 获取少儿馆首页的banner数据
     */
    @GET("/app-application-mall-api-v2/anonymous/child/banner/list")
    @WithoutThreadSchedule
    fun getChildrenHallBanner(): Call<ChildrenHallBannerResponse>

    /**
     * 少儿馆首页热门主题
     */
    @POST("/app-application-mall-api-v2/anonymous/child/hotTopic/list")
    @WithoutThreadSchedule
    fun getChildrenHallHotTopic(@Body request: QueryChildMatchPictureRequest): Call<ChildrenHallHotTopicResponse>

    /**
     * 少儿馆首页精选系列 对应宝贝年龄的楼层
     */
    @WithoutThreadSchedule
    @POST("/app-application-mall-api-v2/anonymous/child/floor/findFloor")
    fun getChildrenFloor(@Body request: QueryChildReadingRequest): Call<ChildrenHallFloorResponse>

    /**
     *少儿馆 首页向前阅读
     */
    @WithoutThreadSchedule
    @POST("/app-application-mall-api-v2/child/future/qury-home-future-reading")
    fun getChildrenFutureReading(@Body request: QueryChildReadingRequest): Call<ChildrenFutureReadResponse>

    /**
     * 少儿馆-首页-重点推荐
     */
    @WithoutThreadSchedule
    @POST("/app-application-mall-api-v2/anonymous/child/selectRecommend/getRecommendations")
    fun getChildrenRecommend(@Body request: QueryChildMatchPictureRequest): Call<ChildrenRecommendResponse>

    /**
     *少儿馆 阅读计划列表
     */
    @WithoutThreadSchedule
    @POST("/app-application-mall-api-v2/anonymous/child/reading/findReadingList")
    fun getChildrenReadingPlanList(@Body request: ChildrenReadPlanRequest): Call<ChildrenReadPlanResponse>

    /**
     *少儿馆 阅读计划列表-分龄文案
     */
    @POST("/app-application-mall-api-v2/anonymous/child/reading/findCopyWriting")
    fun getChildrenAgeCopyWriting(@Body request: ChildrenReadPlanRequest): Call<ChildrenAgeCopyWritingResponse>

    /**
     * 少儿馆-阅读计划详情（头部）
     */
    @POST("/app-application-mall-api-v2/anonymous/child/reading/findReadingPlanBaseInfo")
    @WithoutThreadSchedule
    fun getChildrenReadingPlanDetailHeader(@Body request: ChildrenReadingPlanDetailRequest): Call<ChildrenReadingPlanDetailHeaderResponse>

    /**
     * 少儿馆-阅读计划详情
     */
    @POST("/app-application-mall-api-v2/anonymous/child/reading/findReadingPlanContent")
    @WithoutThreadSchedule
    fun getChildrenReadingPlanDetail(@Body request: ChildrenReadingPlanDetailRequest): Call<ChildrenReadingPlanDetailResponse>

    /**
     * 阅读计划阶段详情页-商品分页查询
     */
    @POST("/app-application-mall-api-v2/anonymous/child/reading/findReadingPlanContentProductInfoPage")
    fun getReadPlanContentProduct(@Body request: ChildrenReadPlanProductRequest): Call<ChildrenReadPlanProductResponse>

//    /**
//     * 获取运营位配置
//     */
//    @GET("/app-application-mall-api-v2/anonymous/child/operation-position/get")
//    @WithoutThreadSchedule
//    fun getOperationPosition(): Call<GetOperationPositionResponse>

    /**
     * 文创馆-获取更多推荐配置tab
     */
    @GET("/app-application-mall-api-v2/anonymous/culturalcreative/morerecommend/query-tab")
    fun moreRecommendQueryTab(): Call<MoreRecommendQueryTabResponse>

    /**
     * 文创馆-分页查询精选好物
     */
    @POST("/app-application-mall-api-v2/anonymous/culturalcreative/morerecommend/page-choiceness")
    fun moreRecommendPageChoiceness(@Body request: CommonRequest): Call<CommonResponseX<PageEntity<GoodsAndAdvertEntity>>>

    /**
     * 文创馆-查询商品组
     */
    @POST("/app-application-mall-api-v2/anonymous/recommend/goods-group/query-detail-by-goods-groupId")
    fun queryDetailByGoodsGroupId(@Body request: QueryDetailByGoodsGroupIdRequest): Call<CommonResponseX<PageEntity<GoodsEntity>>>

    /**
     * 文创馆-根据分类查询商品
     */
    @POST("/app-application-mall-api-v2/anonymous/recommend/list-by-category")
    fun listByCategory(@Body request: ListByCategoryRequest): Call<CommonResponseX<PageEntity<GoodsEntity>>>

    /**
     * 文创馆-根据分类查询商品
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/v2/get-delivery-info")
    fun getDeliveryInfo(@Body request: GetDeliveryInfoRequest): Call<GetDeliveryInfoResponseX>
}