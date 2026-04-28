package com.sisyphe.gaea.entity.shoppingcart

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 购物车，商品信息（包括活动商品）
 * 上级实体：ProductBean
 */
@Serializable
@Parcelize
data class CurrentActionBean(
    /**
     * 活动子类型：条件活动类型、券活动类型共用 REACH_MINUS_REACH_DISCOUNT:满减满折,EACH_REACH:每满,COMBO_SHARE:套餐共享类,DRAW_LIST_PRICE:划线价,EXCHANGE_PURCHASE:换购,REACH_GIFT:满赠,可用值:REACH_MINUS_REACH_DISCOUNT,EACH_REACH,COMBO_SHARE,DRAW_LINE_PRICE,EXCHANGE_PURCHASE,REACH_GIFT,EACH_REACH_GIFT
     */
    var activityCategory: String = "",
    /**
     * 活动编码
     */
    var activityCode: String = "",
    /**
     * 活动状态,可用值:SELECTED,USABLE,SELECTABLE
     */
    var activityStatus: String = "",
    /**
     * 有效起始时间
     */
    var startDate: String = "",
    /**
     * 可见的活动名称
     */
    var visibleName: String = ""
) : Parcelable