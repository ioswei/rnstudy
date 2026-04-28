package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 获取内容管控
 */
@Serializable
@Parcelize
data class ContentControlEntity(
    /**
     * ID
     */
    var id: String? = "",
    /**
     * 提示，长度25
     */
    var toast: String = "",

    /**
     * 0未启用 1启用
     */
    var toggle: String = "",
    /**
     * 类型 1评论
     */
    var type: String = "",
) : Parcelable