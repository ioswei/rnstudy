package com.sisyphe.gaea.provider

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.order.request.AfterSaleOrderListRequest
import com.sisyphe.gaea.pojo.order.request.ApplyAfterSaleOrderRefundRequest
import com.sisyphe.gaea.pojo.order.request.ApplyAfterSalePackageRequest
import com.sisyphe.gaea.pojo.order.request.ApplyAfterSaleReversedRequest
import com.sisyphe.gaea.pojo.order.request.CancelApplyAfterSaleRequest
import com.sisyphe.gaea.pojo.order.request.SubmitPostBackInfoRequest
import com.sisyphe.gaea.pojo.order.response.AfterSaleOrderDetailResponseX
import com.sisyphe.gaea.pojo.order.response.AfterSaleOrderListResponseX
import com.sisyphe.gaea.pojo.order.response.ApplyAfterSaleProductResponse
import com.sisyphe.gaea.pojo.order.response.ApplyAfterSaleReversedCalculateProductResponse
import com.sisyphe.gaea.pojo.order.response.OfflineAfterSaleOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OfflineAfterSaleOrderRecordListResponse
import com.sisyphe.gaea.pojo.order.response.UnDeliverApplyRefundResponseX
import com.sisyphe.gaea.pojo.request.AfterSaleReceiptRequest
import com.sisyphe.gaea.pojo.request.IntegralAfterSaleRequest
import com.sisyphe.gaea.pojo.request.IntegralAfterSaleResponse
import com.sisyphe.gaea.pojo.response.AfterSaleShipmentResponse
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

@Provider
@ViewModel
interface AfterSaleApi {

    /**
     * 取消发货
     */
    @POST("/app-application-mall-api-v2/after-sales/v2/undeliver-apply-refund")
    fun doCancelAfterSalePackage(@Body request: ApplyAfterSalePackageRequest): Call<UnDeliverApplyRefundResponseX>

    /**
     * 售后订单列表
     */
    @POST("/app-application-mall-api-v2/after-sales/query/v2/after-sales-page")
    fun doGetAfterSaleOrderList(@Body request: AfterSaleOrderListRequest): Call<AfterSaleOrderListResponseX>

    /**
     * 售后订单详情
     */
    @GET("/app-application-mall-api-v2/after-sales/query/v2/after-sale-detail")
    fun doGetAfterSaleOrderDetail(@Query("afterSaleOrderCode") orderNo: String): Call<AfterSaleOrderDetailResponseX>

    /**
     * 获取售后申请原因列表(8:仅退款（包裹丢失），9：查询取消原因)
     */
    @GET("/app-application-mall-api-v2/after-sales/query/refund-type")
    fun getRefundReasonList(@Query("type") type: String): Call<RefundReasonListResponseX>

    /**
     * 取消申请售后
     */
    @POST("/app-application-mall-api-v2/after-sales/cancel-after-sales")
    fun doCancelApplyAfterSale(@Body request: CancelApplyAfterSaleRequest): Call<SuperResponse>

    /**
     * 提交寄回信息
     */
    @POST("/app-application-mall-api-v2/after-sales/send-back-goods")
    fun submitPostBackInfo(@Body request: SubmitPostBackInfoRequest): Call<SuperResponse>

    /**
     * 售后商品列表(查询前台售后订单商品(包含已发货售后、未售后所有商品))
     */
    @GET("/app-application-mall-api-v2/after-sales/query/v2/after-sales-goods")
    fun getAfterSaleProducts(@Query("orderCode") orderNo: String): Call<ApplyAfterSaleProductResponse>

    /**
     * 反计价（查询优惠信息）
     */
    @POST("/app-application-mall-api-v2/calculator/v2/after-sales-price")
    fun doApplyAfterSaleReversedCalculate(@Body request: ApplyAfterSaleReversedRequest): Call<ApplyAfterSaleReversedCalculateProductResponse>

    /**
     * 申请退货退款
     */
    @POST("/app-application-mall-api-v2/after-sales/v2/apply-return-goods")
    fun doApplyAfterSaleRefundProduct(@Body request: ApplyAfterSaleOrderRefundRequest): Call<SuperResponse>

    /**
     * 申请仅退款
     */
    @POST("/app-application-mall-api-v2/after-sales/v2/apply-refund")
    fun doApplyAfterSaleRefundMoney(@Body request: ApplyAfterSaleOrderRefundRequest): Call<SuperResponse>

    /**
     * 查询订单主信息
     */
    @GET("/app-application-mall-api-v2/order/query/order-main-info")
    fun getQueryOrderMainInfo(@Query("orderCode") orderCode: String): Call<AfterSaleOrderDetailResponseX>

    /**
     * 申请换货
     */
    @POST("/app-application-mall-api-v2/after-sales/apply-exchange")
    fun doApplyAfterSaleExchange(@Body request: ApplyAfterSaleOrderRefundRequest): Call<SuperResponse>


    /**
     * 售后 换货物流信息
     */
    @GET("/app-application-mall-api-v2/after-sales/query/v2/shipment")
    fun getAfterSaleShipment(@Query("afterSaleOrderCode") afterSaleOrderCode: String): Call<AfterSaleShipmentResponse>


    /**
     * 售后 ，换货确认收货
     */
    @POST("/app-application-mall-api-v2/after-sales/v2/confirm-receipt")
    fun confirmReceipt(@Body request: AfterSaleReceiptRequest): Call<SuperResponse>

    /**
     * 获取线下订单售后记录列表
     */
    @GET("/app-application-mall-api-v2/offline/order/after-sale/page-list")
    fun getOfflineAfterSaleOrderRecordList(@Query("pageNum") pageNum: Int, @Query("pageSize") pageSize: Int, @Query("orderCode") orderCode: String): Call<OfflineAfterSaleOrderRecordListResponse>

    /**
     * 获取线下售后订单列表
     */
    @GET("/app-application-mall-api-v2/offline/order/after-sale/page-list")
    fun getOfflineAfterSaleOrderList(@Query("pageNum") pageNum: Int, @Query("pageSize") pageSize: Int): Call<OfflineAfterSaleOrderRecordListResponse>

    /**
     * 获取线下售后订单详情
     */
    @GET("/app-application-mall-api-v2/offline/order/after-sale/detail")
    fun getOfflineAfterSaleOrderDetail(@Query("afterSaleOrderCode") afterSaleOrderCode: String): Call<OfflineAfterSaleOrderDetailResponse>

    /**
     * 积分订单售后列表
     */
    @POST("/app-application-mall-api-v2/after-sales/query/v2/integral-after-sales-page")
    @ComposeSupport
    fun getIntegralAfterSaleList(@Body request: IntegralAfterSaleRequest): Call<IntegralAfterSaleResponse>

}