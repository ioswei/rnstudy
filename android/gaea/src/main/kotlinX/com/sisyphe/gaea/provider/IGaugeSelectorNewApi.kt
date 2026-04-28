package com.sisyphe.gaea.provider

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.sisyphe.gaea.pojo.market.response.PresaleInfoListResponse
import com.sisyphe.gaea.pojo.request.CalcPriceRequest
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.GaugeSelectorDynRequest
import com.sisyphe.gaea.pojo.request.GaugeSelectorRequest
import com.sisyphe.gaea.pojo.request.PurchaseInspectRequest
import com.sisyphe.gaea.pojo.response.CalcPriceResponse
import com.sisyphe.gaea.pojo.response.GaugeSelectorDynNewResponse
import com.sisyphe.gaea.pojo.response.GaugeSelectorNewResponse
import com.sisyphe.gaea.pojo.response.ProductsToShoppingCartResponse
import com.sisyphe.gaea.pojo.response.PurchaseInspectResponse
import com.sisyphe.gaea.pojo.user.response.ToastReplenishStockResponseX
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

@Provider
@ViewModel
interface IGaugeSelectorNewApi {

    /**
     * 获取规格选择器基础信息
     */
    @POST("/app-application-cart-api/sale-prop/selector-info/get")
    @ComposeSupport
    fun getGaugeSelectData(@Body request: GaugeSelectorRequest): Call<GaugeSelectorNewResponse>


    /**
     * 获取规格动态信息
     */
    @POST("/app-application-cart-api/sale-prop/selector-dyn-info/get")
    @ComposeSupport
    fun getGaugeSelectDynData(@Body request: GaugeSelectorDynRequest): Call<GaugeSelectorDynNewResponse>


    /**
     * 执行购物车命令
     */
    @POST("/app-application-cart-api/cart/cart-command")
    @ComposeSupport
    fun cartExecuteCommand(@Body request: CartExecuteCommandRequest): Call<ProductsToShoppingCartResponse>

    /**
     * 通过 spuCode 获取预售商品信息列表
     */
    @GET("/app-application-mall-api-v2/anonymous/presale/get-goods-presale-spu-info")
    @ComposeSupport
    fun getPresaleGoodsList(@Query("spuCode") spuCode: String): Call<PresaleInfoListResponse>

    /**
     * 规格选择器计价接口对接
     */
    @POST("/app-application-cart-api/calculator/sale-prop-selector/calc-price")
    @ComposeSupport
    fun calcPrice(@Body request: CalcPriceRequest): Call<CalcPriceResponse>


    /**
     * 补货提醒
     */
    @GET("/app-application-mall-api-v2/ope/goods/remind/toggle")
    @ComposeSupport
    fun toastReplenishStock(@Query("skuCode") skuCode: String, @Query("spuCode") spuCode: String): Call<ToastReplenishStockResponseX>


    /**
     * 购物车限购/库存购买检测
     */
    @POST("/app-application-cart-api/calculator/purchase-inspect")
    fun purchaseInspect(@Body request: PurchaseInspectRequest): Call<PurchaseInspectResponse>
}