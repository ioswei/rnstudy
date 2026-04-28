package com.sisyphe.market.view.themebook.enity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@kotlinx.serialization.Serializable
@Parcelize
class PointLeo(
    var x: Int,
    var y: Int,
    var x1: Int,
    var y1: Int,
    var parentId: String = "",
    var categoryId: String = "",
    var type: Int = 0,

    ) : Parcelable