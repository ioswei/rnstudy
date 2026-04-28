package com.sisyphe.user.viewModel

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MutableLiveData
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.authorization.SmsCode
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.authorization.retrofit.request.CheckMessageForOriginRequest
import com.sisyphe.authorization.retrofit.request.ModifyPasswordRequest
import com.sisyphe.authorization.retrofit.request.ModifyPhoneRequest
import com.sisyphe.authorization.retrofit.request.ModifyUserInfoRequest
import com.sisyphe.authorization.retrofit.request.SendMessageForNewPhoneRequest
import com.sisyphe.authorization.retrofit.request.SendMessageRequest
import com.sisyphe.framework.Cache

/**
 * 主要用于修改昵称页面
 */
class LocalAuthorizationViewModel(application: Application) : AuthorizationViewModel(application) {

    private val _authorizationLiveData = MutableLiveData(ModifyUserInfoRequest())

    val feedBackRequestLiveData: MutableLiveData<ModifyUserInfoRequest> = _authorizationLiveData

    /**
     * 更新昵称
     */
    fun updateTextState(value: String) {
        _authorizationLiveData.value = _authorizationLiveData.value?.copy(nickName = value)
    }

    private var _sendMessageRequest: MutableState<SendMessageRequest> = mutableStateOf(SendMessageRequest())

    val sendMessageRequest: MutableState<SendMessageRequest> = _sendMessageRequest

    /**
     * 更新手机区号
     */
    fun updatePhoneAreaCode() {
        _sendMessageRequest.value = _sendMessageRequest.value.copy(phoneAreaCode = Cache.userInfo?.phoneAreaCode?.code ?: "", phoneAreaCodeForShow = Cache.userInfo?.phoneAreaCode?.alias ?: "")
    }

    /**
     * 更新手机号
     */
    fun updatePhone() {
        _sendMessageRequest.value = _sendMessageRequest.value.copy(phone = Cache.userInfo?.phone ?: "", codeType = SmsCode.MODIFY_PASSWORD.code)
    }

    private var _sendMessageForNewPhoneRequest: MutableState<SendMessageForNewPhoneRequest> = mutableStateOf(SendMessageForNewPhoneRequest())

    val sendMessageForNewPhoneRequest: MutableState<SendMessageForNewPhoneRequest>
        get() = _sendMessageForNewPhoneRequest

    /**
     * 更新手机区号
     */
    fun updatePhoneAreaCodeForModifyPhone(phoneAreaCode: PhoneAreaCode = Cache.userInfo?.phoneAreaCode ?: PhoneAreaCode.MAINLAND) {
        _sendMessageForNewPhoneRequest.value = _sendMessageForNewPhoneRequest.value.copy(phoneAreaCode = phoneAreaCode.code, phoneAreaCodeForShow = phoneAreaCode.alias)
        _modifyPhoneRequest.value = _modifyPhoneRequest.value.copy(phoneAreaCode = phoneAreaCode.code)
    }

    fun updatePhone(phoneNumber: String) {
        _sendMessageForNewPhoneRequest.value = _sendMessageForNewPhoneRequest.value.copy(phone = phoneNumber)
        _modifyPhoneRequest.value = _modifyPhoneRequest.value.copy(phone = phoneNumber)
    }

    fun insertOriginPhoneSignCode(signCode: String) {
        _sendMessageForNewPhoneRequest.value = _sendMessageForNewPhoneRequest.value.copy(sign = signCode)
    }

    private var _modifyPasswordRequest: MutableState<ModifyPasswordRequest> = mutableStateOf(ModifyPasswordRequest())

    val modifyPasswordRequest: MutableState<ModifyPasswordRequest> = _modifyPasswordRequest

    /**
     * 更新密码
     */
    fun updatePassword(password: String) {
        _modifyPasswordRequest.value = _modifyPasswordRequest.value.copy(password = password)
    }

    /**
     * 更新验证码（修改密码）
     */
    fun updateVerifyCodeForModifyPassword(verifyCode: String) {
        _modifyPasswordRequest.value = _modifyPasswordRequest.value.copy(verificationCode = verifyCode)
    }

    private var _checkMessageForOriginRequest: MutableState<CheckMessageForOriginRequest> = mutableStateOf(CheckMessageForOriginRequest())

    val checkMessageForOriginRequest: MutableState<CheckMessageForOriginRequest>
        get() = _checkMessageForOriginRequest

    /**
     * 更新验证码（修改手机号）
     */
    fun updateVerifyCodeForCheckOriginPhone(verifyCode: String) {
        _checkMessageForOriginRequest.value = _checkMessageForOriginRequest.value.copy(verificationCode = verifyCode)
    }

    private var _modifyPhoneSheetVisible: MutableState<Boolean> = mutableStateOf(false)

    val modifyPhoneSheetVisible: MutableState<Boolean>
        get() = _modifyPhoneSheetVisible

    /**
     * 设置区号选择器是否显示
     */
    fun setModifyPhoneSheetVisible(isShow: Boolean) {
        _modifyPhoneSheetVisible.value = isShow
    }

    private var _modifyPhoneRequest: MutableState<ModifyPhoneRequest> = mutableStateOf(ModifyPhoneRequest())

    val modifyPhoneRequest: MutableState<ModifyPhoneRequest>
        get() = _modifyPhoneRequest

    fun updateVerifyCodeForModifyPhone(verifyCode: String) {
        _modifyPhoneRequest.value = _modifyPhoneRequest.value.copy(verificationCode = verifyCode)
    }
}