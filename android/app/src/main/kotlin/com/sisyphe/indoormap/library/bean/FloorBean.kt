package com.sisyphe.indoormap.library.bean

import kotlinx.serialization.Serializable

/**
 * 楼层
 */
@Serializable
data class FloorBean(
    val stationCode: String, val imgUrl: String, val floor: Int, val proportion: Int,
    val zones: MutableList<ZonesBean>, val props: MutableList<PropsBean>
)

/**
 * 道具
 */
@Serializable
data class PropsBean(val propCode: String, val geo: GeoBean? = null)

/**
 * 坐标
 */
@Serializable
data class GeoBean(val type: String, val coordinates: MutableList<Float>? = null)

/**
 * 区域
 */
@Serializable
data class ZonesBean(val zoneName: String, val geo: GeoBean? = null)

@Serializable
data class DataBean(val data: MutableList<FloorBean>)

/**
 * 楼层信息，用于处理切换时，楼层的缩放逻辑记录
 */
data class FloorInfo(var floor: Int, var zoom: Float)