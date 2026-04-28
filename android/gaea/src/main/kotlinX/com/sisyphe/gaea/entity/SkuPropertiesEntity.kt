package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import java.util.concurrent.CopyOnWriteArrayList

/**
 * sku 属性值
 */
@Serializable
@Parcelize
data class SkuPropertiesEntity(
    /**
     * 属性名称
     */
    var propertyName: String? = null,
    /**
     * 属性值
     */
    var propertyValues: MutableList<String>? = null,

    var propertyValuesLocal: MutableList<PropertyValuesLocalEntity>? = null,

    var isSelected: Boolean? = false
) : Parcelable {

    /**
     * 属性集合
     */
    var propertyEntities: MutableList<PropertyValuesLocalEntity>? = null
        get() {
            if (field == null) {
                var propertyList: MutableList<PropertyValuesLocalEntity>? = CopyOnWriteArrayList()
                propertyValues?.forEach {
                    val entity = PropertyValuesLocalEntity(
                        value = it,
                        isSelect = false,
                    )
                    propertyList?.add(entity)
                } ?: run {
                    propertyList = null
                }
                field = propertyList
            }
            return field
        }

}