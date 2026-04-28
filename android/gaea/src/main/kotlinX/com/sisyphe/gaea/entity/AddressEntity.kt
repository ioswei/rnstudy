package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 收货地址实体
 */
@Serializable
@Parcelize
data class AddressEntity(
    /**
     * 收货地址Id
     */
    var addressId: String? = null,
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
) : Parcelable
