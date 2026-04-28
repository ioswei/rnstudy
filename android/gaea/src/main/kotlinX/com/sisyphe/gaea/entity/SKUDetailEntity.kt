package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * SKU详情
 */
@Serializable
@Parcelize
data class SKUDetailEntity(
    val imgUrl: String? = "",
    val advanceSale: Int? = 0
) : Parcelable