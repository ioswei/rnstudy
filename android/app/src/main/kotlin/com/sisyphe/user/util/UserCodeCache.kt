package com.sisyphe.user.util

import android.os.Parcelable
import com.gaea.viewModel.UserViewModel
import com.poseidon.Poseidon
import com.sisyphe.gaea.pojo.response.UserDynamicQRCodeResponse
import com.sisyphe.toolkit.CommonConstant
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


/**
 * 二维码缓存
 */
object UserCodeCache {
    fun requestUserCode(userViewModel: UserViewModel) {
        userViewModel.getDynamicQRCode().observeForever {
            if (null != it.response) {
                val bean: UserDynamicQRCodeResponse.DataBean? = it.response?.data
                val packagesName = bean?.rightsPackagesName
                val dynamicQrcode = bean?.userCode
                val type = bean?.type
                val userCodeCacheBean = UserCodeCacheBean(packagesName = packagesName, dynamicQrcode = dynamicQrcode, type = type)
                Poseidon.putObject(CommonConstant.SpKey.RECORD_USER_VIP_CODE, userCodeCacheBean)
            }
        }
    }


    fun getUserCodeCacheData(): UserCodeCacheBean? {
        val userCodeCacheBean = Poseidon.getObject(CommonConstant.SpKey.RECORD_USER_VIP_CODE, UserCodeCacheBean::class.java)
        return userCodeCacheBean
    }


    fun updateUserCodeCacheData(packagesName: String?, dynamicQrcode: String?, type: Int?) {
        val userCodeCacheBean = UserCodeCacheBean(packagesName = packagesName, dynamicQrcode = dynamicQrcode, type = type)
        Poseidon.putObject(CommonConstant.SpKey.RECORD_USER_VIP_CODE, userCodeCacheBean)
    }


    @Serializable
    @Parcelize
    class UserCodeCacheBean(
        var packagesName: String?,
        var dynamicQrcode: String?,
        var type: Int?
    ) : Parcelable


}