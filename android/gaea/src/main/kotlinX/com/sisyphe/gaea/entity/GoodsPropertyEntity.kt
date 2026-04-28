package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
class GoodsPropertyEntity(

    var propertyCode: String = "",
    /**
     * 属性名称
     */
    var propertyName: String = "",

    var propertyType: Int = 0,
    /**
     * 属性值
     */
    var propertyValue: String = ""
) : Parcelable