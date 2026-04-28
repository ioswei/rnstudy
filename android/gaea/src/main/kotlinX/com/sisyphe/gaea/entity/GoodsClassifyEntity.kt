package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商品分类实体
 */
@Serializable
@Parcelize
class GoodsClassifyEntity(

    var isSelected: Boolean = false,
    var categoryCode: String? = null,
    var categoryDescription: String? = null,
    /**
     * 分类名完整路径
     */
    var categoryFullName: String? = null,
    /**
     * 分类名
     */
    var categoryName: String? = null,
    var parentCategoryCode: String? = null,
    var contentType: Int? = null,
    var childList: MutableList<GoodsClassifyEntity> = mutableListOf(),
    /**
     * 判断几级类目
     */
    var level: Int? = null,

    //组装数据
    var productInfos: MutableList<GoodsEntity> = mutableListOf(),

    ) : Parcelable, ClassifyEntity {

    override var isClassifySelected: Boolean? = false

    override fun getClassifyName(): String {
        return categoryName ?: ""
    }
}
