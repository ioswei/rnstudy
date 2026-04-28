package com.sisyphe.gaea.pojo.user.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.user.request.RealNameAuthorizationType
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class RealNameAuthorizationResponse(var data: RealNameAuthorizationEntity = RealNameAuthorizationEntity()) : SuperResponse() {

    @Serializable
    @Parcelize
    data class RealNameAuthorizationEntity(
        var authCode: String = "",
        var authTime: String = "",
        var method: RealNameAuthorizationType = RealNameAuthorizationType.DEFAULT,
        var realName: String = "",
    ) : Parcelable
}