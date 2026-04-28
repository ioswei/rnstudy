package com.sisyphe.gaea.pojo.valuecard.bean

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 储值卡错误消息
 */
@Serializable
@Parcelize
data class StoredValueCardErrorEntity(
    var code: String? = "",
    var desc: String? = "",
    var errorMsg: String? = "",

    ) : Parcelable