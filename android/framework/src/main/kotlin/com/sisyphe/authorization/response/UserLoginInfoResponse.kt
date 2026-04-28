package com.sisyphe.authorization.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class UserLoginInfoResponse(var data: Data = Data()) : Parcelable {

    @Serializable
    @Parcelize
    data class Data(
        var isFirstLogin: Boolean = false,
        var lastTime: String = "",
    ) : Parcelable
}