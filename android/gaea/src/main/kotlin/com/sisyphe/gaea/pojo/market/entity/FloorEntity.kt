package com.sisyphe.gaea.pojo.market.entity

import android.os.Parcelable
import com.sisyphe.gaea.entity.GoodsEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class FloorEntity(
    var title: String? = "",
    val code: String? = "",
    val name: String? = "",
    var index: Int = 0,
    var productBeans: MutableList<GoodsEntity>?,
    var isFirst: Boolean,
    var sort: Int,
    var imgUrl:String? = "",
) : Parcelable