package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 门店商品信息-前台类目分类信息-各页面需要用到相关字段，请自行添加解析
 */
@Serializable
@Parcelize
data class ProductFrontCategoryInfoEntity(
    //分类名完整路径 (一级分类拆分“/"，取第一个)
    val categoryFullName: String = "",
) : Parcelable