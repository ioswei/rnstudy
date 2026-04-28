package com.sisyphe.gaea.provider

import com.gaea.annotation.Cache
import com.gaea.annotation.CachePolicy
import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.response.ISBNResponse
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.request.AddISBNRequest
import com.sisyphe.gaea.pojo.request.AutomatedWordXRequest
import com.sisyphe.gaea.pojo.request.SearchBookAccurateRequest
import com.sisyphe.gaea.pojo.request.SearchBookRequest
import com.sisyphe.gaea.pojo.request.SearchCorrectRequest
import com.sisyphe.gaea.pojo.request.SearchFilterRequest
import com.sisyphe.gaea.pojo.request.SearchISBNRequest
import com.sisyphe.gaea.pojo.request.SearchPageRequest
import com.sisyphe.gaea.pojo.request.SearchPressProductRequest
import com.sisyphe.gaea.pojo.request.SearchResultRequest
import com.sisyphe.gaea.pojo.request.SearchScanGoodRequest
import com.sisyphe.gaea.pojo.request.SearchShadingRequest
import com.sisyphe.gaea.pojo.request.SearchUploadRequest
import com.sisyphe.gaea.pojo.request.StationDistanceRequest
import com.sisyphe.gaea.pojo.response.AssociationalResponse
import com.sisyphe.gaea.pojo.response.CommonResponseXX
import com.sisyphe.gaea.pojo.response.NewSearchResultResponse
import com.sisyphe.gaea.pojo.response.ScanSearchGoodResponse
import com.sisyphe.gaea.pojo.response.SearchBaseInfoResponse
import com.sisyphe.gaea.pojo.response.SearchBestMatchResponse
import com.sisyphe.gaea.pojo.response.SearchCorrectResponse
import com.sisyphe.gaea.pojo.response.SearchDiscoveryResponse
import com.sisyphe.gaea.pojo.response.SearchFilterResponse
import com.sisyphe.gaea.pojo.response.SearchResultResponse
import com.sisyphe.gaea.pojo.response.ShadingKeyResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

@Provider
@ViewModel
interface SearchApi {

    /**
     * 全局搜索商品
     */
    @POST("/app-application-common-api-v2/anonymous/search/goods")
    @WithoutThreadSchedule
    fun searchGood(@Body request: SearchBookRequest): Call<MarketProductResponse>

    /**
     * 商品精准搜索
     */
    @POST("/app-application-common-api-v2/anonymous/search/goods/accurate")
    @WithoutThreadSchedule
    fun searchAccurateGood(@Body request: SearchBookAccurateRequest): Call<MarketProductResponse>

    /**
     * 祝福语敏感词过滤
     */
    @POST("/app-application-mall-api-v2/anonymous/blessing/sensitive-filter")
    fun wishesSensitiveFilter(@Body params: SearchFilterRequest): Call<SearchFilterResponse>

    /**
     * 搜索-搜索纠错
     */
    @POST("/app-application-common-api-v2/anonymous/search/correct")
    fun searchCorrect(@Body params: SearchCorrectRequest): Call<SearchCorrectResponse>

    /**
     * 获取搜索结果
     */
    @POST("/app-application-common-api-v2/anonymous/searchOptimization/searchByKey")
    fun getSearchByKey(@Body params: SearchResultRequest): Call<SearchResultResponse>

    /**
     * 获取联想词
     */
    @POST("/app-application-common-api-v2/anonymous/searchOptimization/selectAssociationalWord")
    fun getSelectAssociationalWord(@Body params: AutomatedWordXRequest): Call<AssociationalResponse>

    /**
     * 获取搜索页展示基础信息
     */
    @POST("/app-application-common-api-v2/anonymous/searchOptimization/selectSearchPageDetail")
    fun getSearchPage(@Body params: SearchPageRequest): Call<SearchDiscoveryResponse>


    /**
     * 新版获取搜索展示基础信息
     */
    @POST("/app-application-common-api-v2/anonymous/search/v2/searchByKey")
    fun getSearchGoodsByKey(@Body params: SearchResultRequest): Call<NewSearchResultResponse>


    /**
     * 获取搜索页展示基础信息
     */
    @POST("/app-application-common-api-v2/anonymous/searchOptimization/selectSearchPageInfo")
    fun getSearchPageBaseInfo(@Body params: SearchPageRequest): Call<SearchBaseInfoResponse>

    /**
     * 通过渠道标识获取底纹词,未获取到底纹词时将返回 '搜索'
     */
    @POST("/app-application-common-api-v2/anonymous/searchOptimization/selectShadingByChannel")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    @ComposeSupport
    fun getShadingByChannel(@Body params: SearchShadingRequest): Call<ShadingKeyResponse>

    /**
     * 用户登录后上传本地搜索记录
     */
    @POST("/app-application-common-api-v2/anonymous/searchOptimization/uploadUserLocalSearchHistory")
    fun uploadSearch(@Body params: SearchUploadRequest): Call<SuperResponse>

    /**
     * 用户删除搜索记录
     */
    @POST("/app-application-common-api-v2/anonymous/searchOptimization/removeUserLocalSearchHistory")
    fun deleteSearch(@Body params: SearchPageRequest): Call<SuperResponse>

    /**
     * 综合搜索-最佳匹配
     */
    @POST("/app-application-common-api-v2/anonymous/search/v2/bestMatch")
    @ComposeSupport
    fun getBestMatch(@Body params: SearchResultRequest): Call<SearchBestMatchResponse>

    /**
     * 出版社商品搜索
     */
    @POST("/app-application-mall-api-v2/anonymous/recommend/get-goods-by-press-info")
    fun searchPressProduct(@Body request: SearchPressProductRequest): Call<MarketProductResponse>

    /**
     * ISBN搜索
     */
    @POST("/app-application-common-api-v2/anonymous/isbnSearch/findByIsbn")
    fun searchISBN(@Body request: SearchISBNRequest): Call<ISBNResponse>

    /**
     * ISBN补录
     */
    @POST("/app-application-common-api-v2/anonymous/isbnSearch/addIsbn")
    fun addISBN(@Body request: AddISBNRequest): Call<SuperResponse>

    /**
     * 获取指定站点与指定定位的距离
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/distance")
    fun stationDistance(@Body request: StationDistanceRequest): Call<CommonResponseXX>

    /**
     * 查询镜像店店内单个商品详情
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/findGoodsDetail")
    fun findGoodsDetail(@Body request: SearchScanGoodRequest): Call<ScanSearchGoodResponse>

}