package com.sisyphe.gaea.entity

import android.os.Parcelable
import com.sisyphe.gaea.pojo.response.MarketCategoryListResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商品分类实体
 */
@Serializable
@Parcelize
data class GoodsCategoryEntity(

    var isPicked: Boolean = false,
    /**
     * 分类code
     */
    var categoryCode: String = "",
    /**
     * 分类名
     */
    var categoryName: String = "",
    /**
     * 分类名完整路径
     */
    var categoryFullName: String = "",
    /**
     * 前台类目描述词
     */
    var categoryDescription: String = "",
    /**
     * 分类树深度
     */
    var level: Int = -1,
    var isSelected: Boolean = false,
    /**
     * 子分类
     */
    var childList: MutableList<MarketCategoryListResponse.MarketCategoryEntity> = mutableListOf(),

    /**
     * 图标地址(文创有效)
     */
    var iconUrl: String = "",

    /**
     * 是否为文创类目
     */
    var hasCulture: Boolean = false,

    /**
     * 商品列表
     */
    @Transient
    var goodsList: MutableList<GoodsEntity> = mutableListOf(),

    ) : Parcelable
