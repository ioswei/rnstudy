package com.sisyphe.gaea.provider

import com.gaea.annotation.Cache
import com.gaea.annotation.CachePolicy
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.read.ArticleRecommendCardInfo
import com.sisyphe.gaea.pojo.read.request.HotByCategoryRequest
import com.sisyphe.gaea.pojo.read.request.ProductInfoListRequest
import com.sisyphe.gaea.pojo.read.response.ArticleColumnCategoryResponse
import com.sisyphe.gaea.pojo.read.response.CategoryByArticleResponse
import com.sisyphe.gaea.pojo.read.response.ProductInfoListResponseX
import com.sisyphe.gaea.pojo.request.article.ArticleDetailHotResponse
import com.sisyphe.gaea.pojo.request.article.ArticleDetailInfoResponse
import com.sisyphe.gaea.pojo.request.article.MonthBrandListRequest
import com.sisyphe.gaea.pojo.response.CommonResponseXXX
import com.sisyphe.gaea.pojo.response.MonthBrandListResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

@Provider
@ViewModel
interface FocusApi {

    /**
     * 文章-专栏分类
     */
    @GET("/app-application-content-api-v2/anonymous/content/article-category/query/get-column-category")
    fun getArticleColumnCategory(): Call<ArticleColumnCategoryResponse>

    /**
     * 用于lib_market_dialog_goods_preferential_detail_goods查询所有商品信息
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/get-goods-by-spus")
    fun getProductInfoWithSpu(@Body request: ProductInfoListRequest): Call<ProductInfoListResponseX>

    /**
     * pv
     */
    @GET("/app-application-content-api-v2/anonymous/content/bookList/page-views-add")
    fun pvUvStatistics(@Query("id") id: String?, @Query("type") type: Int): Call<SuperResponse>

    /**
     * 提供文章详情（原书单详情）收藏、评论、点赞等
     */
    @GET("/app-application-content-api-v2/anonymous/content/article/query/query-article-app-detail-hot")
    fun getArticleDetailHot(@Query("articleId") articleId: String): Call<ArticleDetailHotResponse>

    /**
     * 提供文章详情（原书单详情）
     */
    @GET("/app-application-content-api-v2/anonymous/content/article/query/query-article-app-detail")
    fun getArticleDetailInfo(@Query("articleId") articleId: String): Call<ArticleDetailInfoResponse>

    /**
     * 请求月度榜单列表
     */
    @POST("/app-application-content-api-v2/anonymous/content/article/query/query-home-article-rank")
    @WithoutThreadSchedule
    fun requestMonthBrandList(@Body request: MonthBrandListRequest): Call<MonthBrandListResponse>

    /**
     * 查询书单目录分类树
     */
    @GET("/app-application-content-api-v2/anonymous/content/article-book-catalogue/query/query-original-book-categories")
    @Cache(maxAge = 60 * 60 * 24, cachePolicy = CachePolicy.CACHE_ONLY)
    fun queryOriginalBookCategories(): Call<CategoryByArticleResponse>

    /**
     * 查询书单目录分类树-过滤掉末级没有文章的目录
     */
    @GET("/app-application-content-api-v2/anonymous/content/article-book-catalogue/query/query-original-filter-book-categories")
    @Cache(maxAge = 60 * 60 * 24, cachePolicy = CachePolicy.CACHE_ONLY)
    fun queryOriginalFilterBookCategories(): Call<CategoryByArticleResponse>

    /**
     * 查询推荐书单页-分类热门数据
     */
    @POST("/app-application-content-api-v2/anonymous/content/article-book/query/hot-by-category")
    fun hotByCategory(@Body request: HotByCategoryRequest): Call<CommonResponseXXX<ArticleRecommendCardInfo>>

    /**
     * 查询推荐书单页-分类二级数据
     */
    @POST("/app-application-content-api-v2/anonymous/content/article-book/query/level-by-category")
    fun levelByCategory(@Body request: HotByCategoryRequest): Call<CommonResponseXXX<ArticleRecommendCardInfo>>
}