package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class GetDeliveryInfoRequest(
    /**
     * 收货人信息
     */
    var consigneeInfoRequest: ConsigneeInfoRequest? = null,
    /**
     * 商品信息
     */
    var goodsInfoRequest: GoodsInfoRequest? = null,
    /**
     * 位置信息
     */
    var locationInfoRequest: LocationInfoRequest? = null,
) {
    @Serializable
    data class ConsigneeInfoRequest(
        /**
         * 收货地址详细信息
         */
        var address: String? = null,
        /**
         * 收货ID
         */
        var addressId: String? = null,
        /**
         * 市编码
         */
        var cityId: String? = null,
        /**
         * 市名称
         */
        var cityName: String? = null,
        /**
         * 区编码
         */
        var areaId: String? = null,
        /**
         * 区名称
         */
        var areaName: String? = null,
        /**
         * 省编码
         */
        var provinceId: String? = null,
        /**
         * 省名称
         */
        var provinceName: String? = null,
    )

    @Serializable
    data class GoodsInfoRequest(
        /**
         * skuCode
         */
        var skuCode: String? = null,
    )

    @Serializable
    data class LocationInfoRequest(
        /**
         * 维度值
         */
        var lat: String? = null,
        /**
         * 经度值
         */
        var lng: String? = null,
        /**
         * 省名称
         */
        var provinceName: String? = null,
    )
}
