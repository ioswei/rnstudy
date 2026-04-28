package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文章分类TAB实体
 */
@Serializable
@Parcelize
data class ArticleCategoryEntity(
    var isSelected: Boolean,
    var id: String? = "",
    var name: String? = ""
) : Parcelable