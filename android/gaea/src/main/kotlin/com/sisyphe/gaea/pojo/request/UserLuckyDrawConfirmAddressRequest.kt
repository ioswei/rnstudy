package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class UserLuckyDrawConfirmAddressRequest(
    /**
     * 收件地址
     */
    var consigneeAddress: String,
    /**
     * 收货人
     */
    var consigneeName: String,
    /**
     *收件人电话
     */
    var consigneeTel: String,
    /**
     *中奖记录ID
     */
    var recordId: String,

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
     * 区号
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
     * 省编码
     */
    var provinceCode: String? = null,

    /**
     * 省名称
     */
    var provinceName: String? = null,

    /**
     * 收货地址坐标-经度
     */
    var receiptLongitude: Double = 0.0,

    /**
     * 收货地址坐标-纬度
     */
    var receiptLatitude: Double = 0.0,
)