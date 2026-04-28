package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 门店店铺详情页布局内容-模块
 */
@Serializable
@Parcelize
data class StoreShowLayoutModelEntity(
    /**
     * 标题
     */
    val title: String = "",
    /**
     * 副标题
     */
    val subTitle: String = "",
    /**
     * 类型 1区位 2前台类目
     */
    val type: Int = 0,
    /**
     * 关联code 区位code/前台类目code 根据type而定
     */
    val refCode: String = "",
    /**
     * 站点编号
     */
    val stationCode: String = "",
    /**
     * 模块类型 1 滚动列表区域 2 方形固定区域
     */
    val layoutType: Int = 0,
    /**
     * 是否显示
     */
    val display: Boolean = false

) : Parcelable