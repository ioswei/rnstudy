package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 问闻书店-热门主题
 */
@Serializable
@Parcelize
data class WinWillHotThemeEntity(
    //详细地址
    val tagCode: String = "",
    //所在区编码
    val tagName: String = "",
    //是否选中（非接口数据）
    var isSelected: Boolean = false,
    //组装数据
    var productInfos: MutableList<GoodsEntity> = mutableListOf()
) : Parcelable