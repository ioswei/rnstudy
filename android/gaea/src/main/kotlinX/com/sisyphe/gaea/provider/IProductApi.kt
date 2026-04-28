package com.sisyphe.gaea.provider

import com.gaea.annotation.Cache
import com.gaea.annotation.CachePolicy
import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.Tracker
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.GoodsActivityResponseX
import com.sisyphe.gaea.pojo.market.entity.CommodityMaterialLabelResponse
import com.sisyphe.gaea.pojo.market.entity.SingletonsRefreshResponse
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.market.response.PresaleRemindResponse
import com.sisyphe.gaea.pojo.mirror.request.MirrorHastuneAdRequest
import com.sisyphe.gaea.pojo.mirror.response.MirrorHatsuneAdResponse
import com.sisyphe.gaea.pojo.request.CalcPriceRequest
import com.sisyphe.gaea.pojo.request.GoodsActivityListRequest
import com.sisyphe.gaea.pojo.request.GoodsActivitySkuListRequest
import com.sisyphe.gaea.pojo.request.MarketActivityGiftRequest
import com.sisyphe.gaea.pojo.request.MarketCategoryProductsRequest
import com.sisyphe.gaea.pojo.request.NearByShopRequest
import com.sisyphe.gaea.pojo.request.NotifyShareSuccessRequest
import com.sisyphe.gaea.pojo.request.ProductAutherRequest
import com.sisyphe.gaea.pojo.request.ProductDetailRequest
import com.sisyphe.gaea.pojo.request.ProductDetailThemesRequest
import com.sisyphe.gaea.pojo.request.ProductRecommendRequest
import com.sisyphe.gaea.pojo.request.ProductsSimilarityRequest
import com.sisyphe.gaea.pojo.request.PurchaseInspectRequest
import com.sisyphe.gaea.pojo.request.QueryPurchaseLimitBySkuRequest
import com.sisyphe.gaea.pojo.request.SearchPreferentialGoodsRequest
import com.sisyphe.gaea.pojo.request.user.ReceiveCouponRequest
import com.sisyphe.gaea.pojo.response.AutherResponse
import com.sisyphe.gaea.pojo.response.CalcPriceResponse
import com.sisyphe.gaea.pojo.response.CommodityDetailBaseRequest
import com.sisyphe.gaea.pojo.response.CommodityDetailRequest
import com.sisyphe.gaea.pojo.response.CommodityDetailResponse
import com.sisyphe.gaea.pojo.response.GoodsActivityListResponse
import com.sisyphe.gaea.pojo.response.GoodsActivityResponse
import com.sisyphe.gaea.pojo.response.GoodsActivitySubtotalResponse
import com.sisyphe.gaea.pojo.response.GoodsSkuActivityListResponse
import com.sisyphe.gaea.pojo.response.MarketActivityGiftsResponse
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import com.sisyphe.gaea.pojo.response.ProductDetailGuaranteeDescResponse
import com.sisyphe.gaea.pojo.response.ProductDetailProductListResponseX
import com.sisyphe.gaea.pojo.response.ProductDetailResponseX
import com.sisyphe.gaea.pojo.response.ProductSimilarityResponse
import com.sisyphe.gaea.pojo.response.PurchaseInspectResponse
import com.sisyphe.gaea.pojo.response.QueryPurchaseLimitBySkuResponse
import com.sisyphe.gaea.pojo.response.RecommendThemesResponse
import com.sisyphe.gaea.pojo.response.SpuInActivitySessionResponse
import com.sisyphe.gaea.pojo.user.request.FavoriteGoodsListRequest
import com.sisyphe.gaea.pojo.user.response.ToastReplenishStockResponseX
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.QueryMap

@Provider
@ViewModel
interface IProductApi {

    /**
     * 商品详情(规格选择器)
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/spu-main-info")
    @WithoutThreadSchedule
    fun getProductDetail2Spec(@Body productDetailRequest: ProductDetailRequest): Call<ProductDetailResponseX>

    /**
     * 商品详情(用于商品详情页)
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/spu-main-info")
    @Cache(cachePolicy = CachePolicy.CACHE_FIRST)
    fun getProductDetail(@Body productDetailRequest: ProductDetailRequest): Call<ProductDetailResponseX>

    /**
     * 获取商品简要信息（带落位）
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/spu-concise-info")
    @WithoutThreadSchedule
    fun requestProductBriefInfo(@Body request: ProductDetailRequest): Call<ProductDetailResponseX>

    /**
     * 赠品详情
     */
    @GET("/app-application-mall-api-v2/activity/query-gift-detail")
    fun getGiftsDetail(@Query("skuCode") skuCode: String): Call<ProductDetailResponseX>

    /**
     * 商品详情页相关商品推荐
     */
    @GET("/app-application-mall-api-v2/anonymous/recommend/spurelated-recommend")
    fun getProductRecommend(@Query("spuCode") spuCode: String): Call<ProductDetailProductListResponseX>

    /**
     * 商详页推荐商品列表
     */
    @POST("/app-application-mall-api-v2/anonymous/recommend/spurelated-recommend-v2")
    fun getProductNewRecommend(@Body request: ProductRecommendRequest): Call<ProductDetailProductListResponseX>

    /**
     * 商详页分类商品列表
     */
    @ComposeSupport
    @POST("/app-application-mall-api-v2/anonymous/recommend/list-by-category")
    fun getClassifyGoodsList(@Body request: MarketCategoryProductsRequest): Call<MarketProductResponse>

    /**
     * 获取spu的作者信息（包含所有类型）
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/v2/list-author-info-by-spu")
    fun getProductAuthers(@Body request: ProductAutherRequest): Call<AutherResponse>

    /**
     * 商品收藏
     */
    @ComposeSupport
    @GET("/app-application-mall-api-v2/ope/goods/collect")
    fun doCollect(@Query("spuCode") spuCode: String): Call<SuperResponse>

    /**
     * 商品收藏（批量）
     */
    @POST("/app-application-mall-api-v2/ope/goods/batch-collect")
    fun doCollects(@Body request: ArrayList<String>): Call<SuperResponse>

    /**
     * 商品取消收藏
     */
    @ComposeSupport
    @GET("/app-application-mall-api-v2/ope/goods/cancel-collect")
    fun doCancelCollect(@Query("spuCode") spuCode: String): Call<SuperResponse>

    /**
     * 主客态-商品收藏列表
     */
    @POST("/app-application-common-api-v2/anonymous/interaction/query-collection-goods-list/v2")
    fun getFavoriteGoodsList(@Body request: FavoriteGoodsListRequest): Call<MarketProductResponse>

    /**
     * 商品详情页相关文章推荐
     */
    @POST("/app-application-content-api-v2/anonymous/content/article/query/query-article-list-by-spu-code")
    fun getArticleRecommend(@Body request: ProductDetailThemesRequest): Call<RecommendThemesResponse>

    /**
     * 商品活动信息
     */
    @POST("/app-application-mall-api-v2/anonymous/activity/query-goods-activity")
    fun goodsActivityListInfo(@Body request: GoodsActivityListRequest): Call<GoodsActivityListResponse>

    /**
     * 商品活动信息2.9.0
     */
    @POST("/app-application-mall-api-v2/anonymous/activity/query-sku-activity")
    fun querySkuActivityListInfo(@Body request: GoodsActivitySkuListRequest): Call<GoodsSkuActivityListResponse>

    /**
     * 规格选择器计价接口对接
     */
    @POST("/app-application-cart-api/calculator/sale-prop-selector/calc-price")
    fun calcPrice(@Body request: CalcPriceRequest): Call<CalcPriceResponse>

    /**
     * 获取活动详情
     * @param params （由于第二个参数可为空，本地设置为空时，请求无法发出去，所以使用map传参，具体原因未知）
     * activityCode 活动code 必传
     * couponCode 券code 非必传
     */
    @GET("/app-application-mall-api-v2/anonymous/activity/query-activity-info")
    fun getActivityDetailsInfo(@QueryMap params: Map<String, String>): Call<GoodsActivityResponse>

    /**
     * 活动详情搜索
     */
    @POST("/app-application-mall-api-v2/anonymous/activity/search")
    fun searchPreferentialGoodsList(@Body request: SearchPreferentialGoodsRequest): Call<MarketProductResponse>

    /**
     * 获取活动详情小计
     */
    @GET("/app-application-cart-api/calculator/insufficient-price")
    fun getActivitySubtotal(@Query("activityCode") activityCode: String? = ""): Call<GoodsActivitySubtotalResponse>

    /**
     * 查询活动对应换购-满赠商品(购物车)
     */
    @POST("/app-application-mall-api-v2/anonymous/activity/query-cart-gift")
    fun queryActivityGiftsCart(@Body request: MarketActivityGiftRequest): Call<MarketActivityGiftsResponse>

    /**
     * 查询活动对应换购-满赠商品(立即购买)
     */
    @POST("/app-application-mall-api-v2/anonymous/activity/query-buy-now-gift")
    @ComposeSupport
    fun queryActivityGiftsBuyImmediately(@Body request: MarketActivityGiftRequest): Call<MarketActivityGiftsResponse>

    /**
     * 查询活动对应换购-满赠商品(商品详情活动列表)
     */
    @POST("/app-application-mall-api-v2/anonymous/activity/query-activity-gift")
    fun queryGiftsRegular(@Body request: MarketActivityGiftRequest): Call<MarketActivityGiftsResponse>

    /**
     * 判断商品是否在秒杀活动场次中
     */
    @GET("/app-application-mall-api-v2/anonymous/goods/spu-in-seckill-activity")
    fun spuInActivitySession(@Query("spuCode") spuCode: String): Call<SpuInActivitySessionResponse>

    /**
     * 查询商品sku限购信息
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/query-purchase-limit-by-sku")
    @WithoutThreadSchedule
    fun queryPurchaseLimitBySku(@Body params: QueryPurchaseLimitBySkuRequest): Call<QueryPurchaseLimitBySkuResponse>

    /**
     * 购物车限购/库存购买检测
     */
    @POST("/app-application-cart-api/calculator/purchase-inspect")
    fun purchaseInspect(@Body request: PurchaseInspectRequest): Call<PurchaseInspectResponse>


    /**
     * 获取商品保障文案
     */
    @GET("/app-application-mall-api-v2/anonymous/goods/get-goods-promise-info")
    fun getGuaranteeDesc(@Query("spuCode") spuCode: String? = ""): Call<ProductDetailGuaranteeDescResponse>

    /**
     * 商品详情获取附近门店
     */
    @ComposeSupport
    @POST("/app-application-mall-api-v2/anonymous/goods/v2/list-near-station")
    fun queryNearByShop(@Body request: NearByShopRequest): Call<NearByShopResponse>

    /**
     * 执行积分任务对应行为
     */
    @POST("/app-application-content-api-v2/anniversary/integral/executeIntegralsTask")
    fun notifyShareSuccess(@Body request: NotifyShareSuccessRequest): Call<SuperResponse>

    /**
     * 执行初音未来广告
     */
    @POST("/app-application-content-api-v2/anonymous/store/activity/findStoreBannerList")
    fun findStoreBannerList(@Body request: MirrorHastuneAdRequest): Call<MirrorHatsuneAdResponse>

    /**
     * 商品详情
     */
    @POST("/app-application-mall-api-v2/new-user-zone/select-sku")
    @WithoutThreadSchedule
    fun selectSku(@Body productDetailRequest: ProductDetailRequest): Call<ProductDetailResponseX>

    /**
     * 查询相似图书
     */
    @ComposeSupport
    @POST("/app-application-common-api-v2/anonymous/similarity/find")
    @WithoutThreadSchedule
    fun findSimilarity(@Body productRequest: ProductsSimilarityRequest): Call<ProductSimilarityResponse>

    /**
     * 获取商品详情页信息
     */
    @ComposeSupport
    @POST("/app-application-mall-api-v2/anonymous/product/detail-card/get")
    fun getCommodityDetail(@Body request: CommodityDetailRequest): Call<CommodityDetailResponse>

    /**
     * 切换预售提醒状态
     */
    @ComposeSupport
    @POST("/app-application-mall-api-v2/anonymous/presale/remind-by-spu-code")
    fun togglePreSaleRemind(@Body request: CommodityDetailBaseRequest): Call<PresaleRemindResponse>

    /**
     * 领取优惠券
     */
    @ComposeSupport
    @Tracker
    @POST("/app-application-mall-api-v2/coupon/receive-coupon")
    fun receiveCoupon(@Body request: ReceiveCouponRequest): Call<GoodsActivityResponseX>

    /**
     * 补货提醒
     */
    @ComposeSupport
    @GET("/app-application-mall-api-v2/ope/goods/remind/toggle")
    fun remindReplenishStock(@Query("skuCode") skuCode: String, @Query("spuCode") spuCode: String): Call<ToastReplenishStockResponseX>

    /**
     * 商详页单点刷新
     */
    @ComposeSupport
    @POST("/app-application-mall-api-v2/product/detail-card/user-refresh")
    fun singletonsRefresh(@Body request: CommodityDetailBaseRequest): Call<SingletonsRefreshResponse>

    /**
     * 商详页请求营销活动
     */
    @POST("/app-application-mall-api-v2/anonymous/product/detail-card/activity-info/get")
    fun queryLabelList(@Body request: CommodityDetailBaseRequest): Call<CommodityMaterialLabelResponse>
}