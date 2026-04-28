package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 购物车限购/库存购买检测
 */
@Serializable
open class NearByShopRequest(
    /**
     * 纬度 百度坐标系 (BD-09)
     */
    var blatitude: Double? = null,
    /**
     *经度 百度坐标系 (BD-09)
     */
    var blongitude: Double? = null,
    /**
     * 纬度 火星坐标系 (GCJ-02)
     */
    var glatitude: Double? = null,
    /**
     *经度 火星坐标系 (GCJ-02)
     */
    var glongitude: Double? = null,
    /**
     *商品skuCode
     */
    var skuCode: String? = null,
    /**
     *商品spuCode
     */
    var spuCode: String? = null,

    )