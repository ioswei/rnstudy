package com.sisyphe.gaea.pojo.market.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商城首页-分类详情-分类动实体
 */
@Serializable
@Parcelize
data class MarketHomeCategoryDetailCategoryEntity(
    /**
     * 内容分类Id
     */
    val categoryContentId: String = "",
    /**
     * 内容分类名称
     */
    val categoryContentName: String = "",
    /**************************************** 非接口字段 *************************************************/
    /**
     * 选中
     */
    var isSelect: Boolean = false,
) : Parcelable
