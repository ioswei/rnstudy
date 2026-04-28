package com.sisyphe.gaea.provider

import com.gaea.annotation.Cache
import com.gaea.annotation.CachePolicy
import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.GoodsActivityResponseX
import com.sisyphe.gaea.entity.InvoiceResponse
import com.sisyphe.gaea.entity.ListCompanyResponse
import com.sisyphe.gaea.pojo.order.request.AddInvoiceBuyerInfoRequest
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderRequest
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderResponse
import com.sisyphe.gaea.pojo.order.request.IntegralOrderCalculateResponse
import com.sisyphe.gaea.pojo.order.request.InvoiceCancelRequest
import com.sisyphe.gaea.pojo.order.request.OrderLimitRequest
import com.sisyphe.gaea.pojo.order.request.OrderNewCancelRequest
import com.sisyphe.gaea.pojo.order.request.OrderNewListRequest
import com.sisyphe.gaea.pojo.order.request.OrderNewRequest
import com.sisyphe.gaea.pojo.order.response.InvoiceListResponse
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OfflineOrderListResponse
import com.sisyphe.gaea.pojo.order.response.OrderDetailCancelApplyResponse
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.order.response.OrderLimitResponse
import com.sisyphe.gaea.pojo.order.response.OrderNewListResponseX
import com.sisyphe.gaea.pojo.request.CommitOrderExchangeRequest
import com.sisyphe.gaea.pojo.request.CommitOrderRequest
import com.sisyphe.gaea.pojo.request.ConfirmOrderMoneyRequest
import com.sisyphe.gaea.pojo.request.InvoiceReplaceRequest
import com.sisyphe.gaea.pojo.request.OrderPayNewRequest
import com.sisyphe.gaea.pojo.request.OrderRetainInfoRequest
import com.sisyphe.gaea.pojo.request.PreCheckUpdateOrderAddressRequest
import com.sisyphe.gaea.pojo.request.user.QueryApplyCouponRequest
import com.sisyphe.gaea.pojo.request.user.ReceiveCouponRequest
import com.sisyphe.gaea.pojo.response.CommitOrderResponseX
import com.sisyphe.gaea.pojo.response.ConfirmOrderActivityDetailListResponse
import com.sisyphe.gaea.pojo.response.ConfirmOrderMoneyResponseX
import com.sisyphe.gaea.pojo.response.OrderPayNewResponseX
import com.sisyphe.gaea.pojo.response.OrderRetainInfoResponse
import com.sisyphe.gaea.pojo.response.PreCheckUpdateOrderAddressResponse
import com.sisyphe.gaea.pojo.response.ReceiptListResponseX
import com.sisyphe.gaea.pojo.response.UpdateOrderAddressResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

@Provider
@ViewModel
interface OrderApi {

    /**
     * 计算订单金额
     */
    @POST("/app-application-cart-api/calculator/buy-now-price")
    fun doConfirmOrderMoneyV2(@Body request: ConfirmOrderMoneyRequest): Call<ConfirmOrderMoneyResponseX>

    /**
     * 计算订单金额
     */
    @POST("/app-application-cart-api/calculator/cart-price")
    fun doConfirmOrderMoneyCart(@Body request: ConfirmOrderMoneyRequest): Call<ConfirmOrderMoneyResponseX>

    /**
     * 阅读计划-计价(少儿管)
     */
    @POST("/app-application-mall-api-v2/child/reading/calculator/price")
    fun doConfirmOrderMoneyChild(@Body request: ConfirmOrderMoneyRequest): Call<ConfirmOrderMoneyResponseX>

    /**
     * 计价(商品兑换)
     */
    @POST("/app-application-cart-api/calculator/v2/exchange")
    fun doConfirmOrderMoneyExchange(@Body request: CommitOrderExchangeRequest): Call<ConfirmOrderMoneyResponseX>

    /**
     * 计价(新人专区)
     */
    @POST("/app-application-cart-api/calculator/new-user-zone-buy-now-price")
    fun newUserZoneBuyNowPrice(@Body request: ConfirmOrderMoneyRequest): Call<ConfirmOrderMoneyResponseX>

    /**
     * 商品主信息skuList
     */
    @POST("/app-application-mall-api-v2/anonymous/goods/spu-main-info-sku-list")
    fun doConfirmOrderSKUDetail(@Body request: List<String>): Call<ConfirmOrderActivityDetailListResponse>

    /**
     * 提交订单
     */
    @POST("/app-application-cart-api/order/buy-now-create-order")
    fun doCommitOrderV2(@Body request: CommitOrderRequest): Call<CommitOrderResponseX>

    /**
     * 提交订单(购物车)
     */
    @POST("/app-application-cart-api/order/cart-create-order")
    fun doCartCommitOrderV2(@Body request: CommitOrderRequest): Call<CommitOrderResponseX>

    /**
     * 提交订单(少儿馆)
     */
    @POST("/app-application-mall-api-v2/child/reading/order/createOrder")
    fun doChildCommitOrderV2(@Body request: CommitOrderRequest): Call<CommitOrderResponseX>

    /**
     * 提交订单(商品兑换)
     */
    @POST("/app-application-cart-api/order/exchange-create-order")
    fun exchangeCreateOrder(@Body request: CommitOrderExchangeRequest): Call<CommitOrderResponseX>

    /**
     * 提交订单(新人专区)
     */
    @POST("/app-application-cart-api/order/new-user-zone-buy-now-create-order")
    fun newUserZoneBuyNowCreateOrder(@Body request: CommitOrderRequest): Call<CommitOrderResponseX>

    /**
     * 订单列表
     */
    @POST("/app-application-mall-api-v2/order/query/order-page")
    @Cache(maxAge = 5, cachePolicy = CachePolicy.CACHE_ONLY)
    fun doGetOrderList(@Body request: OrderNewListRequest): Call<OrderNewListResponseX>

    /**
     * 订单详情
     */
    @GET("/app-application-mall-api-v2/order/query/v2/order-detail")
    fun doGetOrderDetailListV2(@Query("orderCode") orderCode: String): Call<OrderDetailV2lResponseX>

    /**
     * 积分订单详情
     */
    @GET("/app-application-mall-api-v2/order/query/v2/integral-order-detail")
    fun doGetIntegralOrderDetail(@Query("orderCode") orderCode: String): Call<OrderDetailV2lResponseX>

    /**
     * 支付订单信息查询-(收银台)
     */
    @GET("/app-application-mall-api-v2/order/query/order-detail-for-pay")
    fun orderDetailForPay(@Query("orderCode") orderCode: String): Call<OrderDetailV2lResponseX>

    /**
     * 查询App订单取消申请记录
     */
    @GET("/app-application-mall-api-v2/order/query/order-cancel-apply")
    fun doGetOrderCancelStatus(@Query("orderCode") orderCode: String): Call<OrderDetailCancelApplyResponse>

    /**
     * 查询App订单发票列表V2
     */
    @POST("/app-application-mall-api-v2/order/invoice/invoice-order-list")
    fun getReceiptList(): Call<ReceiptListResponseX>

    /**
     * 取消订单
     */
    @POST("/app-application-cart-api/order/cancel-order")
    fun doCancelOrder(@Body request: OrderNewCancelRequest): Call<SuperResponse>

    /**
     * 确认收货
     */
    @POST("/app-application-mall-api-v2/order/confirm-receipt")
    fun doConfirmOrder(@Body request: OrderNewRequest): Call<SuperResponse>

    /**
     * 延长收货
     */
    @POST("/app-application-mall-api-v2/order/extend-receipt-time")
    fun doExtendReceiptTimeOrder(@Body request: OrderNewRequest): Call<SuperResponse>

    /**
     * 订单支付
     */
    @POST("/app-application-cart-api/order/pay")
    fun doOrderPay(@Body request: OrderPayNewRequest): Call<OrderPayNewResponseX>

    /**
     * 预先检查运费是否上浮
     */
    @POST("/app-application-mall-api-v2/order/pre-check-update-order-address")
    fun preCheckUpdateOrderAddress(@Body request: PreCheckUpdateOrderAddressRequest): Call<PreCheckUpdateOrderAddressResponse>

    /**
     * 修改地址
     */
    @POST("/app-application-mall-api-v2/order/update-order-address")
    fun updateOrderAddress(@Body request: PreCheckUpdateOrderAddressRequest): Call<UpdateOrderAddressResponse>

    /**
     * 订单挽留文案
     */
    @POST("/app-application-cart-api/order/query/order-retain-copywriting")
    fun doOrderRetainInfo(@Body request: OrderRetainInfoRequest): Call<OrderRetainInfoResponse>

    /**
     * 删除订单
     */
    @POST("/app-application-cart-api/order/client-delete")
    fun doDeleteOrder(@Body request: OrderNewRequest): Call<SuperResponse>

    /**
     * 下单区域限制 Tips
     */
    @POST("/app-application-mall-api-v2/order/query/area-limit-notice")
    fun getOrderLimit(@Body request: OrderLimitRequest): Call<OrderLimitResponse>

    /**
     * 新增购方信息 （发票中台）
     */
    @POST("/app-application-mall-api-v2/order/invoice/add-invoice-buyer")
    fun addInvoiceBuyerInfo(@Body request: AddInvoiceBuyerInfoRequest): Call<SuperResponse>

    /**
     * 保存或者更新用户发票信息
     */
    @POST("/app-application-mall-api-v2/order/invoice/save-user-invoice-info")
    fun saveOrUpdateUserInvoiceInfo(@Body request: AddInvoiceBuyerInfoRequest): Call<SuperResponse>

    /**
     * 获取当前用户发票信息
     */
    @GET("/app-application-mall-api-v2/order/invoice/query-user-invoice-info")
    fun getCurrentUserInvoiceInfo(@Query("orderCode") orderCode: String): Call<InvoiceResponse>

    /**
     * 获取购方信息 (不存在返回data=Null)
     */
    @GET("/app-application-mall-api-v2/order/invoice/query-invoice-buyer-info")
    fun getCurrentOrderInvoiceInfo(@Query("orderCode") orderCode: String): Call<InvoiceResponse>

    /**
     * 根据企业名称前缀模糊匹配查询开票企业列表 (发票抬头联想词)
     */
    @GET("/app-application-mall-api-v2/invoice/list-company")
    fun invoiceListCompany(@Query("name") name: String): Call<ListCompanyResponse>

    /**
     * 根据企业名称前缀模糊匹配查询开票企业列表 (发票抬头联想词)
     */
    @POST("/app-application-mall-api-v2/invoice/replace")
    fun invoiceReplace(@Body request: InvoiceReplaceRequest): Call<SuperResponse>

    /**
     * 发票列表
     */
    @GET("/app-application-mall-api-v2/order/invoice/order-invoice-detail")
    fun getInvoiceList(@Query("orderCode") orderCode: String): Call<InvoiceListResponse>

    /**
     * 发送至邮箱
     */
    @GET("/app-application-mall-api-v2/order/invoice/resend-email")
    fun sendToEmail(@Query("orderCode") orderCode: String): Call<SuperResponse>

    /**
     * 获取指定商品(集合)适用的全部优惠券(当前登录用户)
     */
    @POST("/app-application-mall-api-v2/coupon/query-apply-coupon")
    fun queryApplyCoupon(@Body request: QueryApplyCouponRequest): Call<GoodsActivityResponseX>

    /**
     * 获取指定商品(集合)适用的全部优惠券(当前登录用户)
     */
    @POST("/app-application-mall-api-v2/coupon/query-apply-coupon-extend")
    fun queryApplyCouponExtend(@Body request: QueryApplyCouponRequest): Call<GoodsActivityResponseX>

    /**
     * 领取指定(集合)优惠券
     */
    @POST("/app-application-mall-api-v2/coupon/receive-coupon")
    fun receiveCoupon(@Body request: ReceiveCouponRequest): Call<GoodsActivityResponseX>

    /**
     * 领取指定(集合)优惠券(领券购买专用，返回的错误信息不同)
     */
    @POST("/app-application-mall-api-v2/coupon/bast-receive-coupon")
    fun bastReceiveCoupon(@Body request: ReceiveCouponRequest): Call<GoodsActivityResponseX>

    /**
     * 获取线下订单列表
     */
    @GET("/app-application-mall-api-v2/offline/order/page-list")
    fun getOfflineOrderList(@Query("pageNum") pageNum: Int, @Query("pageSize") pageSize: Int): Call<OfflineOrderListResponse>

    /**
     * 搜索线下订单列表
     */
    @GET("/app-application-mall-api-v2/offline/order/page-list")
    fun searchOfflineOrderList(@Query("pageNum") pageNum: Int, @Query("pageSize") pageSize: Int, @Query("keyword") keyword: String): Call<OfflineOrderListResponse>

    /**
     * 获取线下订单详情
     */
    @GET("/app-application-mall-api-v2/offline/order/detail")
    fun getOfflineOrderDetail(@Query("orderCode") orderCode: String): Call<OfflineOrderDetailResponse>

    /**
     * 门店预售预定成功页
     */
    @GET("/app-application-cart-api/order/query/storePresale/result")
    fun getStorePresalePayResult(@Query("orderCode") orderCode: String): Call<OfflineOrderDetailResponse>

    /**
     * 取消开票
     */
    @POST("/app-application-mall-api-v2/invoice/cancel")
    fun cancelInvoice(@Body request: InvoiceCancelRequest): Call<SuperResponse>

    /**
     * 创建积分订单
     */
    @POST("/app-application-mall-api-v2/integral/action/integral-create-order")
    fun createIntegralOrder(@Body request: CreateIntegralOrderRequest): Call<CreateIntegralOrderResponse>

    /**
     * 创建积分订单-计价
     */
    @POST("/app-application-mall-api-v2/integral/action/integral-product-calculator")
    fun integralOrderPriceCalculation(@Body request: CreateIntegralOrderRequest): Call<IntegralOrderCalculateResponse>
}