package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 可售卖门店请求(目前可用于30周年庆活动与初音项目)
 * blatitude 纬度 百度坐标系 (BD-09)
 * blongitude 经度 百度坐标系 (BD-09)
 * glatitude 纬度 火星坐标系 (GCJ-02)
 * glongitude 经度 火星坐标系 (GCJ-02)
 * wlatitude 纬度 地心坐标系 (WGS-84)
 * wlongitude 经度 地心坐标系 (WGS-84)
 * cityAddressName 城市名
 * filterStock 是否过滤无库存信息
 * located 是否已定位
 * preSaleId 预售活动Id
 * preSaleSkuCode 预售活动skuCode
 */
@Serializable
data class StoreListRequest(
    var blatitude: Double? = 0.0,
    var blongitude: Double? = 0.0,
    var glatitude: Double? = 0.0,
    var glongitude: Double? = 0.0,
    var wlatitude: Double? = 0.0,
    var wlongitude: Double? = 0.0,
    var cityAddressName: String?,
    var filterStock: Boolean,
    var located: Boolean,
    var preSaleId: String?,
    var preSaleSkuCode: String?
)