package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 本地已选择sku属性
 */
@Serializable
@Parcelize
data class PropertyValuesLocalEntity(
    /**
     * 属性值
     */
    var value: String? = null,
    /**
     * 是否选中
     */
    var isSelect: Boolean? = null,
    /**
     * 是否下架
     */
    var isPublish: Boolean = true,
    /**
     * 是否缺货
     */
    var isSoldOut: Boolean = true,
    /**
     * 是否无组合
     */
    var isProperty: Boolean = true,
    /**
     * 开售状态： 0 未开售； 1 已开售； 2 已停售
     */
    var isSale: Int = 1,

    ) : Parcelable {

    /**
     * 是否可选择
     */
    val isChoice: Boolean
        get() {
            return !(isPublish || isProperty)
        }

}