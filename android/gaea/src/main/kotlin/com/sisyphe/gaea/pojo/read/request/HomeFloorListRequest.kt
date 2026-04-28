package com.sisyphe.gaea.pojo.read.request

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * APP首页获取品类新书楼层信息
 */
@Serializable
@Parcelize
data class HomeFloorListRequest(
    var pressPublishDate: String? = null,
) : Parcelable
