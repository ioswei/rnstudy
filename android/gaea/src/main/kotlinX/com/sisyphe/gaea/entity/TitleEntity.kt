package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 标题实体
 */
@Serializable
@Parcelize
class TitleEntity(
    var id: String = "",
    var titleStr: String = "",
    var hasBackground: Boolean = false,
) : Parcelable