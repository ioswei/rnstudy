package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 门店商品信息-站点信息-各页面需要用到相关字段，请自行添加解析
 */
@Serializable
@Parcelize
data class ProductStationsInfoEntity(
    var stationCode: String = "",
    /**
     * 区位编号,用于区分（A:新品区，B:畅销区）
     */
    var currentZoneDetail: String = "",
    var zoneName: String = "",
    var displayProps: ArrayList<String> = arrayListOf(),
) : Parcelable