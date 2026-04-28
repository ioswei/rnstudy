package com.sisyphe.gaea.provider

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.response.PresaleInfoListResponse
import com.sisyphe.gaea.pojo.order.ShoppingCartEntityRequest
import com.sisyphe.gaea.pojo.order.ShoppingCartEntityResponse
import com.sisyphe.gaea.pojo.order.response.RecommendProductResponse
import com.sisyphe.gaea.pojo.order.response.ShoppingCartNumberResponse
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.RecommendProductPagingRequest
import com.sisyphe.gaea.pojo.request.ShoppingCartControlStatusRequest
import com.sisyphe.gaea.pojo.response.ProductsToShoppingCartResponse
import com.sisyphe.gaea.pojo.response.RobotCatListResponse
import com.sisyphe.gaea.pojo.response.UserAddressResponse
import com.sisyphe.gaea.pojo.user.response.ToastReplenishStockResponseX
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

@Provider
@ViewModel
interface ShoppingCartApi {

    /**
     * 补货提醒
     */
    @GET("/app-application-mall-api-v2/ope/goods/remind/toggle")
    fun toastReplenishStock(@Query("skuCode") skuCode: String, @Query("spuCode") spuCode: String): Call<ToastReplenishStockResponseX>

    /**
     * 获取购物车数量
     */
    @GET("/app-application-cart-api/cart/get-product-amount")
    @ComposeSupport
    fun getShoppingCartNumber(): Call<ShoppingCartNumberResponse>

    /**
     * 客服机器人购物车查询
     */
    @GET("/app-application-cart-api/cart/robot-get-cart-list")
    fun getRobotCatList(): Call<RobotCatListResponse>

    /**
     * 商品管控查询
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/check-center-control-status-goods")
    fun queryControlStatus2ShoppingCart(@Body request: ShoppingCartControlStatusRequest): Call<SuperResponse>

    /**
     * 执行购物车命令
     */
    @POST("/app-application-cart-api/cart/cart-command")
    fun cartExecuteCommand(@Body request: CartExecuteCommandRequest): Call<ProductsToShoppingCartResponse>

    /**
     * 通过 spuCode 获取预售商品信息列表
     */
    @GET("/app-application-mall-api-v2/anonymous/presale/get-goods-presale-spu-info")
    fun getPresaleGoodsList(@Query("spuCode") spuCode: String): Call<PresaleInfoListResponse>

    /**
     * 获取用户默认收货地址
     */
    @GET("/app-application-mall-api-v2/order/query/user-address-default")
    @ComposeSupport
    fun getUserDefaultAddress(): Call<UserAddressResponse>

    /**
     * 获取购物车列表
     */
    @POST("/app-application-cart-api/cart/cart-command")
    @ComposeSupport
    fun getShoppingCartList(@Body request: ShoppingCartEntityRequest): Call<ShoppingCartEntityResponse>

    /**
     * 固定推荐商品列表（购物车/订单列表）
     * @param id (1 购物车； 2 订单)
     */
    @GET("/app-application-common-api-v2/anonymous/recommendation/seats")
    @ComposeSupport
    fun getFixedRecommendProductList(@Query("id") id: String): Call<RecommendProductResponse>

    /**
     * 分页推荐商品列表（每页12条-购物车/订单列表）
     */
    @POST("/app-application-common-api-v2/recommendation/user-goods")
    @ComposeSupport
    fun getRecommendProductList(@Body params: RecommendProductPagingRequest): Call<RecommendProductResponse>
}