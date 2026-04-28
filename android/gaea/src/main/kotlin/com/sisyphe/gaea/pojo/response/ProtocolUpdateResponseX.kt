package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class ProtocolUpdateResponseX(var data: DataBean) : SuperResponse(), Parcelable {
    @Serializable
    @Parcelize
    data class DataBean(
        /**
         * 用户协议远程版本 （当 popupConfirm 等于 1 并且 protocolVersion 大于本地存储时才弹窗）
         */
        var protocolVersion: Int = 0,
        /**
         * 用户协议远程开关 （当 protocolVersion 大于本次存储并且 popupConfirm 等于 1 时才弹窗）
         */
        var popupConfirm: Int = 0
    ) : Parcelable
}