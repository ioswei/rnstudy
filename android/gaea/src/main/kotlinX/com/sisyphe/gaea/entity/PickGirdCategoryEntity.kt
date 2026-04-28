package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@kotlinx.serialization.Serializable
@Parcelize
data class PickGirdCategoryEntity(
    /**
     * 类目CODE
     */
    var categoryCode: String = "",
    /**
     * 类目名
     */
    var categoryName: String = "",
    /**
     * 类目级别
     */
    var categoryLevel: Int = 0,
    /**
     * 前端展示名字
     */
    var name: String = "",
    /**
     * 前端展示图片
     */
    var imgUrl: String = "",
    /**
     * 类型1重磅2全部3普通
     */
    var type: Int = 0,
) : Parcelable