package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 门店店铺详情页布局内容
 */
@Serializable
@Parcelize
data class StoreShowLayoutEntity(
    /**
     * 站点编号
     */
    val stationCode: String = "",
    /**
     * 区位商品分类展示区
     */
    val locationItems: MutableList<StoreShowLayoutModelEntity> = mutableListOf(),
    /**
     * 商品分类区展示模块
     */
    val categoryItems: MutableList<StoreShowLayoutModelEntity> = mutableListOf(),
    /**
     * 金刚区分类展示区
     */
    val kingKongItems: MutableList<StoreShowLayoutModelEntity> = mutableListOf()
) : Parcelable