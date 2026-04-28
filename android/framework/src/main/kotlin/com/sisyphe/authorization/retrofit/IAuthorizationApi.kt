package com.sisyphe.authorization.retrofit

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.authorization.retrofit.request.*
import com.sisyphe.authorization.retrofit.response.AuthorizationUserInfoResponse
import com.sisyphe.authorization.retrofit.response.CheckMessageForOriginResponse
import com.sisyphe.authorization.retrofit.response.LoginResponse
import com.sisyphe.authorization.retrofit.response.WechatLoginResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

@Provider
@ViewModel
interface IAuthorizationApi {

    /**
     * 密码登录
     */
    @POST("/user-center-web/signon/password")
    fun passwordLogin(@Body request: PasswordLoginRequest): Call<LoginResponse>

    /**
     * 短信验证码登录
     */
    @POST("/user-center-web/signon/sms-code")
    fun messageLogin(@Body request: MessageLoginRequest): Call<LoginResponse>

    /**
     * 微信登录
     */
    @POST("/user-center-web/third-part/weixin/sigon")
    fun wechatLogin(@Body request: WechatLoginRequest): Call<WechatLoginResponse>

    /**
     * 发送登录验证码
     */
    @POST("/user-center-web/verifycode/send")
    fun sendMessage(@Body request: SendMessageRequest): Call<SuperResponse>

    /**
     * 验证手机号格式
     */
    @POST("/user-center-web/Phone/Check")
    fun checkPhoneFormat(@Body request: CheckPhoneFormatRequest): Call<SuperResponse>

    /**
     * 原手机发送短信验证码
     */
    @POST("/user-center-web/account/account-modify-phone/send-verify-code")
    fun sendMessageForOriginPhone(@Body request: AuthorizationBaseRequest): Call<SuperResponse>

    /**
     * 检查原手机验证码
     */
    @POST("/user-center-web/account/account-modify-phone/verify")
    fun checkMessageForOrigin(@Body request: CheckMessageForOriginRequest): Call<CheckMessageForOriginResponse>

    /**
     * 检查忘记密码验证码
     */
    @POST("/user-center-web/verifycode/check")
    fun checkForgetPasswordMessageForOrigin(@Body request: CheckForgetPasswordMessageForOriginRequest): Call<CheckMessageForOriginResponse>

    /**
     * 新手机发送短信验证码
     */
    @POST("/user-center-web/account/account-modify-phone/send-verify-code-new")
    fun sendMessageForNewPhone(@Body request: SendMessageForNewPhoneRequest): Call<SuperResponse>

    /**
     * 修改手机号
     */
    @POST("/user-center-web/account/account-modify-phone/modify")
    fun modifyPhone(@Body request: ModifyPhoneRequest): Call<SuperResponse>

    /**
     * 修改密码
     */
    @POST("/user-center-web/account/update-password-by-phone")
    fun modifyPassword(@Body request: ModifyPasswordRequest): Call<SuperResponse>

    /**
     * 找回密码
     */
    @POST("/user-center-web/account/reset-password-by-phone-reset")
    fun forgetPassword(@Body request: ForgetPasswordRequest): Call<SuperResponse>

    /**
     * 登出
     */
    @POST("/user-center-web/signout")
    fun logout(@Body request: AuthorizationBaseRequest): Call<SuperResponse>

    /**
     * 查询用户信息
     */
    @POST("/user-center-web/user/getUserInfo")
    fun queryUserInfo(@Body request: AuthorizationBaseRequest): Call<AuthorizationUserInfoResponse>

    /**
     * 修改用户信息
     */
    @POST("/user-center-web/user/usermodifyapply/apply-modify")
    @ComposeSupport
    fun modifyUserInfo(@Body request: ModifyUserInfoRequest): Call<SuperResponse>

    /**
     * 修改账户信息
     */
    @POST("/user-center-web/account/modify/info")
    fun modifyAccountInfo(@Body request: ModifyUserInfoRequest): Call<SuperResponse>

    /**
     * 批量修改用户信息
     */
    @POST("/user-center-web/user/usermodifyapply/apply-multi-modify")
    fun modifyUserInfoBatch(@Body request: ModifyUserInfoRequest): Call<SuperResponse>

}