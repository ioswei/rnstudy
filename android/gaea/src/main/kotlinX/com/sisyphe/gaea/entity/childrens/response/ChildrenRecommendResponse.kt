package com.sisyphe.gaea.entity.childrens.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class ChildrenRecommendResponse(var data: ArrayList<ChildrenRecommendData> = arrayListOf()) : SuperResponse()

@Serializable
@Parcelize
data class ChildrenRecommendData(
    var imgUrl: String = "",
    var linkType: String = "",
    var skipName: String = "",
    var skipValue: String = "",
    var subSkipValue: String = "",
    var subSkipType: String = ""
) : Parcelable