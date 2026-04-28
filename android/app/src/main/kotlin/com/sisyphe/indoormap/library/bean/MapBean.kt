package com.sisyphe.indoormap.library.bean

/**
 * @param stationCode 站点编码
 * @param imgUrl 地图底图
 * @param floor 楼层
 * @param proportion 缩放倍数
 * @param marks 区位+道具
 */
data class MapBean(val stationCode: String, val imgUrl: String, val floor: Int, val proportion: Int, val marks: ArrayList<MarkBean>)