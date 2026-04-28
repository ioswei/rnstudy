package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * @param stationCode 站点编码
 * @param imgUrl 地图底图
 * @param floor 楼层
 * @param proportion 缩放倍数
 * @param marks 区位+道具
 */
@Serializable
@Parcelize
class IndoorEntity(
    var stationCode: String = "",
    var imgUrl: String = "",
    var floor: Int = 1,
    var proportion: Int = 38,
    var zones: ArrayList<ZoneEntity> = arrayListOf(),
    var props: ArrayList<PropEntity> = arrayListOf()
) : Parcelable

/**
 * @param zoneName 区位名称
 * @param frontCategoryCode 前台分类
 * @param geo 坐标点
 */
@Serializable
@Parcelize
data class ZoneEntity(
    var zoneName: String? = null,
    var frontCategoryCode: String? = null,
    var geo: CoordinateEntity? = null
) : Parcelable

/**
 * @param propCode 道具编码
 * @param geo 坐标点
 */
@Serializable
@Parcelize
data class PropEntity(var propCode: String? = null, var geo: CoordinateEntity? = null) : Parcelable

/**
 * @param type Point
 * @param coordinates 坐标点
 */
@Serializable
@Parcelize
data class CoordinateEntity(var type: String? = null, var coordinates: MutableList<Float>? = null) : Parcelable