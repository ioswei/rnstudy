package com.sisyphe.gaea.entity.childrens.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class ChildrenHallBrandListResponse(var data: ArrayList<ChildrenHallBrandListEntity> = arrayListOf()) : SuperResponse() {

    @Serializable
    @Parcelize
    data class ChildrenHallBrandListEntity(
        var title: String = "",
        var rankTypeEnum: RankTypeEnum = RankTypeEnum.TOP_100,
        var goodsInfos: ArrayList<ChildrenHallBrandEntity> = arrayListOf(),
    ) : Parcelable

    @Serializable
    @Parcelize
    data class ChildrenHallBrandEntity(var imgUrl: String = "", var name: String = "") : Parcelable

    enum class RankTypeEnum {
        TOP_100,
        ANNUAL,
        ZERO_THREE,
        THREE_SIX,
        SIX_EIGHT,
        EIGHT_TWELVE
    }
}