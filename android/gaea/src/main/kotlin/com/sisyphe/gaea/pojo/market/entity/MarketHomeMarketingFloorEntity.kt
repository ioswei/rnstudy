package com.sisyphe.gaea.pojo.market.entity

import android.os.Parcelable
import com.sisyphe.gaea.entity.GoodsEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商城首页营销楼层实体
 */
@Serializable
@Parcelize
data class MarketHomeMarketingFloorEntity(
    /**
     * 楼层背景图
     */
    val bgImage: String = "",
    /**
     *楼层形式为标准时取当前字段
     */
    val goods: MutableList<GoodsEntity> = mutableListOf(),
    /**
     * 1-标准,2-自定义,可用值:1,2
     */
    val layout: Int = 0,
    /**
     * 楼层形式为自定义时取当前字段
     */
    val recommends: MutableList<MarketHomeCommonEntity> = mutableListOf(),
    /**
     * 楼层副标题
     */
    val subTitle:String = "",
    /**
     * 楼层标题
     */
    val title:String = "",
    /**
     * 跳转对象类型
     */
    val linkType:String = "",
    /**
     *跳转名称
     */
    val skipName:String = "",
    /**
     *跳转页面
     */
    val skipValue:String = "",

    ) : Parcelable
