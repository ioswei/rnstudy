package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class MarketCategoryListResponse(var data: ArrayList<MarketCategoryEntity> = arrayListOf()) : SuperResponse() {

    @Serializable
    @Parcelize
    data class MarketCategoryEntity(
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
         * 分类Code整路径
         */
        var categoryFullCode: String = "",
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
        var childList: MutableList<MarketCategoryEntity> = mutableListOf(),

        /**
         * 图标地址(文创有效)
         */
        var iconUrl: String = "",

        /**
         * 是否为文创类目
         */
        var hasCulture: Boolean = false
    ) : Parcelable
}