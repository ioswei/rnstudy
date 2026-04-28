package com.sisyphe.gaea.provider

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Ignore
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import com.sisyphe.gaea.entity.StoredValueCardRecordEntity
import com.sisyphe.gaea.pojo.market.response.PresaleRemindResponse
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderRequest
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderResponse
import com.sisyphe.gaea.pojo.request.*
import com.sisyphe.gaea.pojo.response.*
import com.sisyphe.gaea.pojo.user.request.*
import com.sisyphe.gaea.pojo.user.response.*
import retrofit2.Call
import retrofit2.http.*

@Provider
@ViewModel
interface UserApi {

    /**
     * 获取优惠券数量
     */
    @GET("/app-application-common-api-v2/mine/coupons/count")
    fun userCouponNum(): Call<UserCouponNumResponse>

    /**
     * 查询积分兑换商品
     */
    @POST("/app-application-mall-api-v2/integral/search-integral-product")
    @WithoutThreadSchedule
    fun queryIntegralProduct(@Body params: UserIntegralProductRequest): Call<UserIntegralProductResponse>

    /**
     * 查询积分兑换商品详情
     */
    @Ignore
    @POST("/app-application-mall-api-v2/integral/get-integral-product-detail")
    fun queryIntegralProductDetail(@Body params: UserIntegralProductDetailRequest): Call<UserIntegralProductDetailResponse>

    /**
     * 加入购物袋
     */
    @Ignore
    @POST("/app-application-mall-api-v2/integral/action/add-integral-product")
    fun addIntegralProduct(@Body params: UserAddIntegralProductRequest): Call<SuperResponse>

    /**
     * 清空购物袋
     */
    @Ignore
    @POST("/app-application-mall-api-v2/integral/action/del-all-integral-product")
    fun delAllIntegralProduct(): Call<UserIntegralProductDetailResponse>

    /**
     * 兑换袋-删除指定商品
     */
    @Ignore
    @POST("/app-application-mall-api-v2/integral/action/del-integral-product")
    fun delIntegralIntegralProduct(@Body params: DelIntegralProductRequest): Call<UserIntegralProductDetailResponse>


    /**
     * 兑换袋-总数量
     */
    @Ignore
    @POST("/app-application-mall-api-v2/integral/action/find-all")
    fun findAllIntegralIntegralProduct(): Call<ShoppingBagCountResponse>

    /**
     * 兑换袋-兑换商品分页查询
     */
    @Ignore
    @POST("/app-application-mall-api-v2/integral/action/find-integral-product-page")
    fun findIntegralIntegralProductPage(@Body params: FindIntegralProductPageRequest): Call<UserIntegralShoppingBagListResponse>


    /**
     * 检查积分兑换袋商品是否可以兑换
     */
    @Ignore
    @POST("/app-application-mall-api-v2/integral/action/check-integral-bag-product")
    fun checkIntegralBagProduct(@Body params: CheckIntegralProductPageRequest): Call<UserIntegralShoppingBagWarnListResponse>


    /**
     * 兑换袋，设置商品数量
     */
    @Ignore
    @POST("/app-application-mall-api-v2/integral/action/integral-bag/set-product-num")
    fun exchangeIntegralProductPage(@Body params: SetIntegralProductPageRequest): Call<SuperResponse>

    /**
     * 兑换袋，批量修改购物袋数量
     */
    @Ignore
    @POST("/app-application-mall-api-v2/integral/action/integral-bag/batch-set-product-num")
    fun exchangeBatchIntegralProductPage(@Body params: SetBatchIntegralProductPageRequest): Call<SuperResponse>


    /**
     * 创建积分订单
     */
    @Ignore
    @POST("/app-application-mall-api-v2/integral/action/integral-create-order")//app-application-mall-api-v2 替换为：app-application-cart-api
    fun createConversionProduct2Integral(@Body params: CreateIntegralOrderRequest): Call<CreateIntegralOrderResponse>

    /**
     * 新版兑换袋积分兑换记录
     */
    @POST("/app-application-mall-api-v2/integral/action/integral-exchange-records-page")
    fun requestIntegralRecordConversion(@Body params: UserIntegralRecordConversionRequest): Call<UserIntegralRecordConversionResponse>

    /**
     * 申请注销账号
     */
    @Ignore
    @POST("/user-center-web/account/write-off/apply")
    fun requestLogoutReason(@Body request: LogoutAccount2ReasonRequest): Call<SuperResponse>

    /**
     * 账号注销撤销申请
     */
    @Ignore
    @POST("/user-center-web/account/write-off/cacncel-apply")
    fun requestLogoutRevoke(@Body request: LogoutAccount2RevokeRequest): Call<SuperResponse>

    /**
     * 账号注销项状态
     */
    @Ignore
    @POST("/user-center-web/account/write-off/precondition")
    fun requestLogoutItemStatus(): Call<LogoutItemStatusResponse>

    /**
     * 账号注销状态
     */
    @POST("/user-center-web/account/write-off/current-apply")
    fun requestLogoutStatus(): Call<LogoutAccountStatusResponse>

    /**
     * 用户挽留页查询
     */
    @Ignore
    @GET("/app-application-common-api-v2/user/logout/get-user-marketing-info")
    fun requestQueryRetain2LogoutAccount(): Call<QueryRetainResponse>

    /**
     * 搜索关注用户
     */
    @POST("/app-application-common-api-v2/user/get-share-focus-list")
    fun searchShareUsers(@Body params: SearchShareUsersRequest): Call<GetShareFocusListResponse>

    /**
     * 用户举报
     */
    @POST("/app-application-common-api-v2/user/impeach")
    fun reportUser(@Body params: ReportUserRequest): Call<SuperResponse>

    /**
     * 获取用户积分统计
     */
    @GET("/app-application-common-api-v2/mine/integral/get-user-integral-statistics")
    @WithoutThreadSchedule
    fun getUserIntegralStatistics(): Call<IntegralStatisticsResponse>

    /**
     * 获取用户积分动态
     */
    @Ignore
    @POST("/app-application-common-api-v2/mine/integral/get-user-integral-dynamic")
    fun getUserIntegralList(@Body params: IntegralListRequest): Call<IntegralListResponse>

    /**
     * 获取用户动态码
     */
    @GET("/app-application-common-api-v2/user/app-dynamic-qrcode-info")
    fun getDynamicQRCode(): Call<UserDynamicQRCodeResponse>

    /**
     * 获取主态用户信息
     */
    @GET("/app-application-common-api-v2/anonymous/user/user-info")
    fun userInfo(@Query("userCode") userCode: String): Call<UserExtInfoResponse>


    /**
     * 实名认证
     */
    @POST("/user-center-web/account/real-name-auth")
    fun realNameAuthorization(@Body request: RealNameAuthorizationRequest): Call<SuperResponse>

    /**
     * 删除实名认证信息
     */
    @POST("/user-center-web/account/delete-real-name-auth")
    fun deleteRealNameAuthorization(@Body request: RealNameAuthorizationSuperRequest): Call<SuperResponse>

    /**
     * 更新实名认证信息
     */
    @POST("/user-center-web/account/modify-real-name-auth")
    fun updateRealNameAuthorization(@Body request: RealNameAuthorizationRequest): Call<SuperResponse>

    /**
     * 查询实名认证信息
     */
    @GET("/user-center-web/account/query-real-name-auth")
    @ComposeSupport
    fun checkRealNameAuthorization(): Call<RealNameAuthorizationResponse>

    /**
     * App查看完整储值卡卡号发送短信
     *
     * @param params
     * phone:手机号码
     * phoneAreaCode:手机号码区号
     */
    @POST("/app-application-common-api-v2/mine/valuecard/get-full-card-number-send-SMS")
    fun getFullCardNumberSendSMS(@Body request: CardNumberSendSMSRequest): Call<SuperResponse>

    /**
     * App查看完整储值卡，验证短信
     *
     * @param params
     * phone:手机号码
     * phoneAreaCode:手机号码区号
     * verificationCode:验证码
     */
    @POST("/app-application-common-api-v2/mine/valuecard/app-value-card-verification-code")
    fun appValueCardVerificationCode(@Body request: VerificationCodeRequest): Call<CommonResponseXX>

    /**
     * 解除锁定
     *
     * @param params
     * certificateCode:凭证编码(卡号)
     */
    @GET("/app-application-common-api-v2/mine/valuecard/cancel-lock-certificate")
    fun cancelLockCertificate(@QueryMap params: Map<String, String>): Call<CommonResponseXX>

    /**
     * 取消挂失
     *
     * @param params
     * certificateCode:凭证编码(卡号)
     */
    @GET("/app-application-common-api-v2/mine/valuecard/cancel-loss-certificate")
    fun cancelLossCertificate(@QueryMap params: Map<String, String>): Call<CommonResponseXX>

    /**
     * 挂失
     *
     * @param params
     * certificateCode:凭证编码(卡号)
     * @return
     *      failReason = 失败:错误原因,成功:提示文案
     *      isFail = false为失败,true为成功
     */
    @GET("/app-application-common-api-v2/mine/valuecard/loss-certificate")
    fun lossCertificate(@QueryMap params: Map<String, String>): Call<CommonResponseXX>

    /**
     * 储值卡修改密码、忘记密码
     *
     * @param params
     * certificateCode:凭证编码(卡号)
     * newPassword:新密码
     * oldPassword:旧密码
     * passwordModifyType:密码修改类型 (OLD_PASSWORD_MODIFY=旧密码修改、SMS_MODIFY=短信修改),可用值:OLD_PASSWORD_MODIFY,SMS_MODIFY
     *
     * @return
     * badPassword:是否是弱密码，true为弱密码
     * badPasswordReason:密码:错误原因
     * isModifyPassword:是否修改密码成功，false为失败、true为成功
     */
    @POST("/app-application-common-api-v2/mine/valuecard/modify-password")
    fun modifyPassword(@Body request: CertificateModifyRequest): Call<CommonResponse>

    /**
     * 解除绑定
     *
     * @param params
     * certificateCode:凭证编码(卡号)
     * @return
     *      failReason = 失败:错误原因,成功:提示文案
     *      isFail = false为失败,true为成功
     */
    @GET("/app-application-common-api-v2/mine/valuecard/value-card-unbind-certificate")
    fun valueCardUnbindCertificate(@QueryMap params: Map<String, String>): Call<CommonResponseXX>


    /**
     * 储值卡发送短信
     *
     * @param params
     * businessType:验证码业务类型 修改密码= MODIFY_PASSWORD、解锁=CANCEL_LOCK、挂失=LOSS、解挂=CANCEL_LOSS、解绑卡=UNBIND_CERTIFICATE、换卡=EXCHANGE_CERTIFICATE,
     * 可用值:MODIFY_PASSWORD,CANCEL_LOCK,LOSS,CANCEL_LOSS,UNBIND_CERTIFICATE,EXCHANGE_CERTIFICATE
     * phone:手机号码
     * phoneAreaCode:手机号码区号
     */
    @POST("/app-application-common-api-v2/mine/valuecard/value-card-send-SMS")
    fun valueCardSendSMS(@Body request: CardSendSMSRequest): Call<SuperResponse>

    /**
     * 储值卡验证短信
     *
     * @param params
     * businessType:验证码业务类型修改密码= MODIFY_PASSWORD、解锁=CANCEL_LOCK、挂失=LOSS、解挂=CANCEL_LOSS、解绑卡=UNBIND_CERTIFICATE、换卡=EXCHANGE_CERTIFICATE,
     * 可用值:MODIFY_PASSWORD,CANCEL_LOCK,LOSS,CANCEL_LOSS,UNBIND_CERTIFICATE,EXCHANGE_CERTIFICATE
     * phone:手机号码
     * phoneAreaCode:手机号码区号
     * verificationCode:验证码
     */
    @POST("/app-application-common-api-v2/mine/valuecard/value-card-verify-verification-code")
    fun valueCardVerifyVerificationCode(@Body request: CardVerifyVerificationCodeRequest): Call<CommonResponseXX>

//    /**
//     * 获取储值卡详情
//     *
//     * @param params
//     * certificateCode:凭证编码(卡号)
//     */
//    @Deprecated("MoneyCardApi-queryCardDetail")
//    @GET("/app-application-common-api-v2/mine/valuecard/get-value-card-detail-by-certificate-code")
//    fun getValueCardDetailByCertificateCode(@QueryMap params: Map<String, String>): Call<CommonResponseX<StoredValueCardEntity>>

    /**
     * 查询交易记录
     *
     * @param params certificateCode 凭证编码； pageNum 分页当前页码； pageSize 每页记录数
     */
    @POST("/app-application-common-api-v2/mine/valuecard/v2/query-trade-record-pageable")
    fun queryTradeRecordPageable(@Body request: QueryTradeRecordRequest): Call<CommonResponseX<PageEntity<StoredValueCardRecordEntity>>>

    /**
     * 获取用户储值卡协议同意记录
     */
    @GET("/app-application-common-api-v2/mine/valuecard/get-value-card-agreement-agree-record")
    fun getValueCardRecordInfo(): Call<PresaleRemindResponse>

    /**
     * 查询电子卡开关(true 关闭, false 开启)
     */
    @GET("/app-application-common-api-v2/mine/electronicsCard/query-electronics-card-off")
    fun getValueCardSwitch(): Call<CanSendMessageResponse>

    /**
     * 储值卡协议同意上报
     */
    @GET("/app-application-common-api-v2/mine/valuecard/value-card-agreement-agree-report")
    fun getValueCardReport(): Call<SuperResponse>

    /**
     * 储值卡协议同意上报
     */
    @POST("/app-application-common-api-v2/mine/valuecard/query-value-card-operation-log")
    fun getValueCardOperationLog(@Body request: CardAgreeUploadRequest): Call<CommonResponseX<PageEntity<CardLogBean>>>

    /**
     * 储值卡协议同意上报-亲情卡操作记录
     */
    @GET("/app-application-common-api-v2/familyCard/query-limit-operation-log")
    fun getFamilyCardOperationLog(@Query("certificateCode") certificateCode: String): Call<FamilyCardOperationLogResponse>

    /**
     * 编辑个性签名
     */
    @POST("/app-application-common-api-v2/user/modify-display-message")
    fun userAutograph(@Body request: UserAutographRequest): Call<SuperResponse>

    /**
     * 获取个性签名
     */
    @GET("/app-application-common-api-v2/user/get-privacies")
    fun userPrivacy(@Query("userCode") params: String): Call<UserPrivacyResponse>

    /**
     * 编辑个性签名
     */
    @POST("/app-application-common-api-v2/user/set-privacies")
    fun userPrivacy(@Body request: UserPrivacyRequest): Call<UserPrivacyResponse>

    /**
     * 放弃再抽一次
     */
    @POST("/app-application-lottery-api/lotteries/draw/cancel-again")
    @FormUrlEncoded
    @WithoutThreadSchedule
    fun luckyDrawPrizeCancel(@Field("againToken") againToken: String): Call<SuperResponse>

    /**
     *抽奖
     */
    @POST("/app-application-lottery-api/lotteries/drawAction")
    fun luckyDrawPrize(@Body request: UserLuckyDrawPrizeRequest): Call<LuckyDrawResponse>

    /**
     * 抽奖详情
     */
    @GET("/app-application-lottery-api/lotteries/activity-detail")
    @WithoutThreadSchedule
    fun luckyDrawDetail(@Query("activityId") params: String): Call<LuckyDrawDetailResponse>

    /**
     *抽奖记录轮播列表
     */
    @GET("/app-application-lottery-api/lotteries/hit-records")
    @WithoutThreadSchedule
    fun luckyDrawRecord2Carousel(@Query("activityId") params: String): Call<LuckyDrawRecordResponse>

    /**
     * 确认收货信息
     */
    @POST("/app-application-lottery-api/lotteries/submit-contact-info-v2")
    @WithoutThreadSchedule
    fun luckyDrawConfirmAddress(@Body request: UserLuckyDrawConfirmAddressRequest): Call<CommonResponse>

    /**
     * 抽奖记录
     */
    @GET("/app-application-lottery-api/lotteries/my-hit-records")
    @WithoutThreadSchedule
    fun luckyDrawRecord(@Query("activityId") params: String): Call<LuckyDrawRecordResponse>

    /**
     * 抽奖记录
     */
    @POST("/app-application-lottery-api/lotteries/findRecordsPage")
    @WithoutThreadSchedule
    fun luckyDrawRecordPage(@Body request: BaseRequest): Call<CommonResponseX<PageEntity<LuckyDrawRecordResponse.DataBean>>>

    /**
     * 抽奖记录
     */
    @POST("/app-application-lottery-api/lotteries/findRecord")
    @WithoutThreadSchedule
    fun luckyDrawOneRecord(@Body request: LuckyDrawOneRecordRequest): Call<LuckyDrawOneRecordResponse>

    /**
     * 积分活动
     */
    @GET("/app-application-lottery-api/lotteries/published-activities")
    @WithoutThreadSchedule
    fun luckyDrawActivity(): Call<LuckyDrawActivityResponse>

    /**
     * 获取用户积分类目
     */
    @POST("/app-application-mall-api-v2/integral/find-integral-product-category-list")
    @WithoutThreadSchedule
    fun userIntegralCategory(): Call<IntegralCategoryResponse>

    /**
     * 我的勋章列表
     */
    @POST("/app-application-content-api-v2/anonymous/badge/data/publicReviewBadgePageList")
    fun getMedalList(): Call<UserMedalResponse>

    /**
     * 查询转赠记录
     */
    @POST("/app-application-common-api-v2/mine/coupons/get-gift-record")
    fun giftRecord(@Body request: GiftRecordRequest): Call<GiftRecordResponse>

    /**
     * 取消转赠
     */
    @POST("/app-application-common-api-v2/mine/coupons/cancel-gift")
    fun cancelGift(@Body request: GiftCancelRequest): Call<SuperResponse>
}