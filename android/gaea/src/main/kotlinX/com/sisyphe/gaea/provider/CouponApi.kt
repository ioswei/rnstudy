package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.request.CouponListsRequest
import com.sisyphe.gaea.pojo.request.GenerateShareLinkRequest
import com.sisyphe.gaea.pojo.request.RedeemCodeCollectCouponRequest
import com.sisyphe.gaea.pojo.response.CouponResponseX
import com.sisyphe.gaea.pojo.response.GenerateShareLinkResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * 优惠券接口
 */
@Provider
@ViewModel
interface CouponApi {

    /**
     * 优惠券列表
     */
    @POST("/app-application-common-api-v2/mine/coupons/list")
    fun couponList(@Body request: CouponListsRequest): Call<CouponResponseX>

    /**
     * 优惠券列表
     */
    @POST("/app-application-common-api-v2/mine/coupons/redeem-code-collect-coupon")
    fun redeemCodeCollectCoupon(@Body request: RedeemCodeCollectCouponRequest): Call<SuperResponse>

    /**
     * 优惠券分享链接
     */
    @POST("/app-application-common-api-v2/mine/coupons/generate-share-link")
    fun generateShareLink(@Body request: GenerateShareLinkRequest): Call<GenerateShareLinkResponse>
}