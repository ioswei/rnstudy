package com.sisyphe.user.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon

class SettingsViewModel : ViewModel() {

    /**
     * 会否登录
     */
    private val _isLogin = MutableLiveData(false)

    fun isLogin() = _isLogin

    fun getLoginStatus() {
        _isLogin.value = "" != Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")
    }

    fun logout() {
        _isLogin.value = false
    }

    /**
     * 是否有更新
     */
    private val _hasUpdate = MutableLiveData(false)

    fun hasUpdate() = _hasUpdate

    fun checkUpdate() {
        _hasUpdate.value = Poseidon.getBoolean(CommonConstant.EXTRA_HAVE_UPDATE, false)
    }

}