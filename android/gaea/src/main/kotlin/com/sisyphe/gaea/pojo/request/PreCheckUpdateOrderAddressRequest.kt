package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 新订单支付
 */
@Serializable
data class PreCheckUpdateOrderAddressRequest(
    /**
     * 收货地址详细信息
     */
    var addressDetail: String? = null,
    /**
     * 市编码
     */
    var cityCode: String? = null,
    /**
     * 市名称
     */
    var cityName: String? = null,
    /**
     * 收货人名称
     */
    var consignee: String? = null,
    /**
     * 收货人联系电话
     */
    var consigneePhone: String? = null,
    /**
     * 手机区号
     */
    var consigneePhoneAreaCode: String? = null,
    /**
     * 区编码
     */
    var districtCode: String? = null,
    /**
     * 区名称
     */
    var districtName: String? = null,
    /**
     * 订单编号
     */
    var orderCode: String? = null,
    /**
     * 省编码
     */
    var provinceCode: String? = null,
    /**
     * 省名称
     */
    var provinceName: String? = null,
    /**
     * 收货地址坐标-纬度
     */
    var receiptLatitude: Double? = null,
    /**
     * 收货地址坐标-经度
     */
    var receiptLongitude: Double? = null,
    /**
     * 备注信息
     */
    var remark: String? = null,
)