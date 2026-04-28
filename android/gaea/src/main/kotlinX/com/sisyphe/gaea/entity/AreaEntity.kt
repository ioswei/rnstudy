package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class AreaEntity(
    var id: String? = null,
    var code: String? = null,
    var name: String? = null,
    var parent: String? = null,
    var isSelect: Boolean? = false,
    var child: MutableList<AreaEntity>? = null
) : Parcelable
