package com.sisyphe.gaea.entity.read

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文章-分类信息
 */
@Serializable
@Parcelize
data class ArticleCategoryInfo(
    /**
     *id
     */
    var id: String? = "",
    /**
     *关联id
     */
    var categoryCode: String? = "",
    /**
     *前端展示名字
     */
    var name: String? = "",
    /**
     *排序
     */
    var sort: String? = "",
    /**
     *类型 1文章类型 2书单一级分类 3专栏一级分类
     */
    var type: String? = "0",


//自定义

    /**
     * 是否为（全部分类）
     */
    var isAll: Boolean = false,
) : Parcelable
