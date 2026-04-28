package com.sisyphe.gaea.pojo.market.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商城首页金刚区实体
 */
@Serializable
@Parcelize
data class MarketHomeKingEntity(
    /**
     * 金刚区配置信息
     */
    var config: MutableList<Config> = mutableListOf(),
    /**
     * 是否有营销楼层数据
     */
    val marketingFloor: Boolean = false,
    /**
     * 是否有新人专区数据
     */
    val newUserData: Boolean = false,
) : Parcelable


@Serializable
@Parcelize
data class Config(
    /**
     *金刚区ID
     */
    var id: String = "",
    /**
     * 图片
     */
    val imgUrl: String = "",
    /**
     *
     */
    val compatibleImage: String = "",
    /**
     *跳转枚举（可用值:CATEGORY,CHANNEL,FIXED_TYPE）
     */
    val linkType: String = "",
    /**
     * item名称
     */
    val name: String = "",
    /**
     * 跳转页面CODE
     */
    val skipPageCode: String = "",
    /**
     * 跳转页面名称
     */
    val skipPageName: String = "",
    /****************************************************** 非接口字段 *******************************************************/

    /**
     * 1-2:优惠区：1:营销楼层，2：新人专区;0:不展示,3:热门区,4：分类区
     *
     * 非接口字段
     */
    var prefJumpType: Int = 0,
    /**
     * 用于卖点的DisplaySortNo
     */
    var displaySortNo:Int = 1,
) : Parcelable