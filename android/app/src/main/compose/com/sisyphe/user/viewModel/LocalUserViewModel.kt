package com.sisyphe.user.viewModel

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.gaea.viewModel.UserViewModel
import com.poseidon.Poseidon
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.authorization.ThirdPartCode
import com.sisyphe.authorization.response.UserInfoResponse
import com.sisyphe.framework.Cache
import com.sisyphe.gaea.pojo.request.UserAutographRequest
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.ui.ThirdPartUtils


class LocalUserViewModel(application: Application) : UserViewModel(application) {

    /**
     * 修改个人简介请求
     */
    private var _userAutographRequestLiveData = MutableLiveData(UserAutographRequest())

    val userAutographRequestLiveData: MutableLiveData<UserAutographRequest>
        get() = _userAutographRequestLiveData

    fun updateText(value: String) {
        _userAutographRequestLiveData.value = _userAutographRequestLiveData.value?.copy(displayMessage = value)
    }

    /**
     * 实名认证状态
     */
    private var _hasRealNameAuthorization = MutableLiveData(false)

    val hasRealNameAuthorization: MutableLiveData<Boolean>
        get() = _hasRealNameAuthorization

    fun updateRealNameAuthorization(realNameAuthorizationStatus: Boolean) {
        _hasRealNameAuthorization.value = realNameAuthorizationStatus
    }

    /**
     * 账号安全页信息
     */
    private var _accountSecurityLiveData = MutableLiveData(UserInfoResponse())

    val accountSecurityLiveData: MutableLiveData<UserInfoResponse>
        get() = _accountSecurityLiveData


    fun updateAccountSecurityInfo() {
        _accountSecurityLiveData.value = Cache.userInfo
    }

    fun refreshAccountSecurityInto() {
        Cache.userInfo?.phoneAreaCode?.let {
            _accountSecurityLiveData.value = _accountSecurityLiveData.value?.copy(phoneAreaCode = it, phone = Cache.userInfo?.phone)
        }
    }

    fun updateWechatBindingStatue(isBinding: Boolean) {
        _accountSecurityLiveData.value = _accountSecurityLiveData.value?.copy(hasThirdPart = isBinding)

        Cache.userInfo?.hasThirdPart = isBinding
        if (!isBinding) {
            Cache.userInfo?.thirdPartList?.removeIf {
                it.thirdPartCode == ThirdPartCode.WE_CHAT
            }
        } else {
            if (Cache.userInfo?.thirdPartList == null) {
                val thirdPartList = arrayListOf<UserInfoResponse.ThirdPartInfo>()
                thirdPartList.add(UserInfoResponse.ThirdPartInfo(thirdPartCode = ThirdPartCode.WE_CHAT))
                Cache.userInfo?.thirdPartList = thirdPartList
            } else {
                Cache.userInfo?.thirdPartList?.add(
                    UserInfoResponse.ThirdPartInfo(
                        thirdPartCode = ThirdPartCode.WE_CHAT
                    )
                )
            }
        }
    }

    /**
     * 更新实名认证状态
     */
    fun updateRealNameAuthorizationStatus() {
        _accountSecurityLiveData.value = _accountSecurityLiveData.value?.copy(realNameAuth = Cache.userInfo?.realNameAuth ?: false)
    }

    /**
     * 绑定微信
     */
    fun bindWechat(lambda: (String) -> Unit) {
        ThirdPartUtils.thirdPartBind { _, msg ->
            lambda(msg)
        }
    }

    /**
     * 解绑微信
     */
    fun unbindWechat(lambda: (String) -> Unit) {
        ThirdPartUtils.thirdPartUnbind(
            success = {
                updateWechatBindingStatue(false)
                lambda("解绑成功")
            },
            failure = { _, msg ->
                lambda(msg)
            })
    }

    /**
     * 更新手机区号
     */
    fun updatePhoneAreaCode(areaCode: String) {
        when (areaCode) {
            PhoneAreaCode.MAINLAND.alias -> {
                Cache.userInfo?.phoneAreaCode = PhoneAreaCode.MAINLAND
                _accountSecurityLiveData.value = _accountSecurityLiveData.value?.copy(phoneAreaCode = PhoneAreaCode.MAINLAND)
            }

            PhoneAreaCode.HK.alias -> {
                Cache.userInfo?.phoneAreaCode = PhoneAreaCode.HK
                _accountSecurityLiveData.value = _accountSecurityLiveData.value?.copy(phoneAreaCode = PhoneAreaCode.HK)
            }

            PhoneAreaCode.MACAO.alias -> {
                Cache.userInfo?.phoneAreaCode = PhoneAreaCode.MACAO
                _accountSecurityLiveData.value = _accountSecurityLiveData.value?.copy(phoneAreaCode = PhoneAreaCode.MACAO)
            }

            PhoneAreaCode.TAIWAN.alias -> {
                Cache.userInfo?.phoneAreaCode = PhoneAreaCode.TAIWAN
                _accountSecurityLiveData.value = _accountSecurityLiveData.value?.copy(phoneAreaCode = PhoneAreaCode.TAIWAN)
            }
        }
    }

    /**
     * 更新手机号
     */
    fun updateUserPhoneNumber(phoneNumber: String) {
        Cache.userInfo?.phone = phoneNumber
        _accountSecurityLiveData.value = _accountSecurityLiveData.value?.copy(phone = phoneNumber)
    }

    /**
     * 登录状态
     */
    private val _loginStatus: MutableLiveData<Boolean> = MutableLiveData(Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "").isNotEmpty())

    val loginStatus: MutableLiveData<Boolean>
        get() = _loginStatus

    fun updateLoginStatus() {
        _loginStatus.value = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "").isNotEmpty()
    }

}