package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.response.PageEntity
import com.sisyphe.gaea.entity.ECardListEntity
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.gaea.pojo.CommonRequest
import com.sisyphe.gaea.pojo.request.ElectronicCardBindRequest
import com.sisyphe.gaea.pojo.request.FamilyCardGetCardRequest
import com.sisyphe.gaea.pojo.request.FamilyCardGiftingRequest
import com.sisyphe.gaea.pojo.request.FamilyCardLimitRequest
import com.sisyphe.gaea.pojo.request.FamilyCardLogoffCheckRequest
import com.sisyphe.gaea.pojo.request.FamilyCardLogoffRequest
import com.sisyphe.gaea.pojo.request.FamilyCardOpenVerificationRequest
import com.sisyphe.gaea.pojo.request.FamilyCardRecordRequest
import com.sisyphe.gaea.pojo.response.CommonResponse
import com.sisyphe.gaea.pojo.response.CommonResponseX
import com.sisyphe.gaea.pojo.response.FamilyCardPickupGiftResponse
import com.sisyphe.gaea.pojo.response.QueryFamilyCardGiftingResponse
import com.sisyphe.gaea.pojo.response.QueryFamilyCardRecordListResponse
import com.sisyphe.gaea.pojo.response.QueryFamilyCardSelectListResponse
import com.sisyphe.gaea.pojo.valuecard.bean.StoredValueCardBindingEntity
import com.sisyphe.gaea.pojo.valuecard.request.*
import com.sisyphe.gaea.pojo.valuecard.response.*
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * 储值卡接口
 */
@Provider
@ViewModel
interface MoneyCardApi {

    /**
     * 获取储值卡总金额
     */
    @GET("/app-application-common-api-v2/mine/valuecard/query-user-total-balance")
    fun getCardAmountMoney(): Call<CardMoneyAmountMoneyResponse>

//    /**
//     * 查询用户储值卡列表
//     * @param 卡类型、PREPAID_CARD=储值卡、GIFT_CARD=礼品卡,可用值:PREPAID_CARD,GIFT_CARD
//     */
//    @Deprecated("已被新接口userCardList替代")
//    @GET("/app-application-common-api-v2/mine/valuecard/query-user-value-card-list")
//    @WithoutThreadSchedule
//    fun cardList(@Query("cardTypeEnum") cardTypeEnum: String): Call<MoneyCardListResponse>

    /**
     * 储值卡、礼品卡验证
     */
    @GET("/app-application-common-api-v2/mine/valuecard/value-card-verify")
    @WithoutThreadSchedule
    fun bindingCardCheckCardNo(@Query("certificateCode") certificateCode: String): Call<MoneyCardBindingCardCheckCardNoResponse>

    /**
     * 储值卡绑定
     */
    @POST("/app-application-common-api-v2/mine/valuecard/value-card-binding")
    @WithoutThreadSchedule
    fun onlyBindingCard(@Body params: OnlyBindingCardRequest): Call<MoneyCardBadPasswordCardResponse>

    /**
     * 是否开启亲情卡
     */
    @GET("/app-application-common-api-v2/anonymous/familyCard/open")
    @WithoutThreadSchedule
    fun isFamilyCardEnable(): Call<FamilyCardEnableResponse>

    /**
     * 校验储值卡激活码
     */
    @POST("/app-application-common-api-v2/mine/valuecard/certificate-activation-code-check")
    @WithoutThreadSchedule
    fun bindingCardCheckActionCode(@Body params: CheckCodeActionCardRequest): Call<MoneyCardCardNormalResultResponse>

    /**
     * 储值卡激活且绑定
     */
    @POST("/app-application-common-api-v2/mine/valuecard/value-card-activate-bind")
    @WithoutThreadSchedule
    fun bindingActionCard(@Body params: BindingActionCardRequest): Call<MoneyCardBadPasswordCardResponse>

    /**
     * 弱密码校验
     */
    @GET("/app-application-common-api-v2/mine/valuecard/bad-password-verify")
    @WithoutThreadSchedule
    fun badPasswrodCheck(@Query("password") password: String): Call<MoneyCardBadPasswordCardResponse>

    /**
     * 查询旧储值卡是否首次查询详情
     */
    @GET("/app-application-common-api-v2/mine/valuecard/get-old-value-card-first-entry")
    @WithoutThreadSchedule
    fun oldCardFirstEntry(@Query("certificateCode") certificateCode: String): Call<MoneyCardCardNormalResultResponse>

    /**
     * 储值卡修改密码、忘记密码
     */
    @POST("/app-application-common-api-v2/mine/valuecard/modify-password")
    @WithoutThreadSchedule
    fun updatePassword(@Body params: PasswordOldCardRequest): Call<MoneyCardBadPasswordCardResponse>

    /**
     * 校验密码
     */
    @POST("/app-application-common-api-v2/mine/valuecard/verify-password")
    @WithoutThreadSchedule
    fun checkPassword(@Body params: PasswordCheckCardRequest): Call<MoneyCardBadPasswordCardResponse>

    /**
     * 旧储值卡首次进入查询详情上报
     */
    @GET("/app-application-common-api-v2/mine/valuecard/old-value-card-first-report")
    @WithoutThreadSchedule
    fun oldCardFirstReport(@Query("certificateCode") certificateCode: String): Call<MoneyCardCardNormalResultResponse>

    /**
     * 查询用户已购电子卡列表
     */
    @POST("/app-application-common-api-v2/mine/electronicsCard/query-user-electronics-cardList")
    @WithoutThreadSchedule
    fun queryUserElectronicsCardList(@Body params: CommonRequest): Call<CommonResponseX<PageEntity<ECardListEntity>>>

    /**
     * 电子卡绑定
     * @param params
     *      newPassword=密码
     *      certificateCode=凭证编码
     *      exchangeCode=兑换码
     */
    @POST("/app-application-common-api-v2/mine/electronicsCard/electronic-card-bind")
    @WithoutThreadSchedule
    fun electronicCardBind(@Body params: ElectronicCardBindRequest): Call<CommonResponseX<StoredValueCardBindingEntity>>

    /**
     * 查询电子卡的兑换码是否有效
     * @param exchangeCode 兑换码
     * @return
     *      isValid=false为无效,true为有效
     *      reason=无效:无效原因,成功:提示文案
     */
    @GET("/app-application-common-api-v2/mine/electronicsCard/check-exchange-code")
    @WithoutThreadSchedule
    fun checkExchangeCode(@Query("exchangeCode") exchangeCode: String): Call<CommonResponse>

    /**
     * 赠送好友查询兑换码接口
     * @param certificateCode 凭证编码
     * @return
     *      isSuccess=false为失败,true为成功
     *      content=无效:无效原因,成功:返回复制内容
     */
    @GET("/app-application-common-api-v2/mine/electronicsCard/query-exchange-code")
    @WithoutThreadSchedule
    fun queryExchangeCode(@Query("certificateCode") certificateCode: String): Call<CommonResponse>

    /*********************** 亲情卡修改部分 ************************/
    /**
     * 查询用户储值卡列表
     * @param 卡类型、PREPAID_CARD=储值卡、GIFT_CARD=礼品卡,可用值:PREPAID_CARD,GIFT_CARD
     */
    @GET("/app-application-common-api-v2/mine/valuecard/v2/query-user-value-card-list")
    @WithoutThreadSchedule
    fun userCardList(@Query("cardTypeEnum") cardTypeEnum: String): Call<MoneyCardListResponse>

    /**
     * 查询亲情卡飘红
     */
    @GET("/app-application-common-api-v2/mine/valuecard/v2/select-card-list")
    fun queryFamilyCardSelectList(): Call<QueryFamilyCardSelectListResponse>

    /**
     * 亲情卡-赠送记录
     */
    @GET("/app-application-common-api-v2/familyCard/queryGiftRecords")
    fun queryFamilyCardRecordList(@Query("certificateCode") certificateCode: String): Call<QueryFamilyCardRecordListResponse>

    /**
     * 亲情卡-赠送记录-取消赠送
     */
    @POST("/app-application-common-api-v2/familyCard/cancelGift")
    fun cancelFamilyCardRecordList(@Body params: FamilyCardRecordRequest): Call<CommonResponse>

    /**
     * 亲情卡-赠送记录-删除赠送记录
     */
    @POST("/app-application-common-api-v2/familyCard/deleteGiftCardRecord")
    fun delFamilyCardRecordList(@Body params: FamilyCardRecordRequest): Call<CommonResponse>

    /**
     * 亲情卡-开卡前校验
     */
    @POST("/app-application-common-api-v2/familyCard/preGiftCardVerification")
    fun familyCardOpenVerification(@Body params: FamilyCardOpenVerificationRequest): Call<CommonResponse>

    /**
     * 亲情卡-开卡赠送亲情卡
     */
    @POST("/app-application-common-api-v2/familyCard/cardGifting")
    fun familyCardGifting(@Body params: FamilyCardGiftingRequest): Call<QueryFamilyCardGiftingResponse>

    /**
     * 亲情卡-领取亲情卡
     */
    @POST("/app-application-common-api-v2/familyCard/pickupGiftCard")
    fun familyCardGetCard(@Body params: FamilyCardGetCardRequest): Call<FamilyCardPickupGiftResponse>

    /**
     * 储值卡-卡片详情
     */
    @GET("/app-application-common-api-v2/mine/valuecard/v2/get-value-card-detail-by-certificate-code")
    fun queryCardDetail(@Query("certificateCode") certificateCode: String): Call<CommonResponseX<StoredValueCardEntity>>

    /**
     * 储值卡-亲情卡限额
     */
    @POST("/app-application-common-api-v2/familyCard/update-limit")
    fun familyCardLimit(@Body params: FamilyCardLimitRequest): Call<CommonResponse>

    /**
     * 储值卡-亲情卡注销
     */
    @POST("/app-application-common-api-v2/familyCard/cancel")
    fun familyCardLogoff(@Body params: FamilyCardLogoffRequest): Call<CommonResponse>

    /**
     * 储值卡-注销亲情卡前置检查
     */
    @POST("/app-application-common-api-v2/familyCard/cancel-check")
    fun familyCardLogoffCheck(@Body params: FamilyCardLogoffCheckRequest): Call<CommonResponse>


}