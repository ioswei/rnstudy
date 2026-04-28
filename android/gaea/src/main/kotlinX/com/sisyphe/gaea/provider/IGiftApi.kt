package com.sisyphe.gaea.provider

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.MarketActivityGiftRequest
import com.sisyphe.gaea.pojo.response.MarketActivityGiftsResponse
import com.sisyphe.gaea.pojo.response.ProductsToShoppingCartResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

@Provider
@ViewModel
interface IGiftApi {

    /**
     * 查询活动赠品
     */
    @POST("/app-application-mall-api-v2/anonymous/activity/query-buy-now-gift")
    @ComposeSupport
    fun queryActivityGiftList(@Body request: MarketActivityGiftRequest): Call<MarketActivityGiftsResponse>

    /**
     * 执行购物车命令
     */
    @POST("/app-application-cart-api/cart/cart-command")
    @ComposeSupport
    fun executeCartCommand(@Body request: CartExecuteCommandRequest): Call<ProductsToShoppingCartResponse>
}