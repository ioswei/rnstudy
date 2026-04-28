package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 筛选过滤标签
 */
@Serializable
@Parcelize
class FilterCodeEntity(

    /**
     * 过滤标签code
     */
    var code: String = "",
    /**
     * 过滤标签名称
     */
    var label: String = "",

    /**
     * 非接口数据
     */
    var isSelect: Boolean = false

) : Parcelable