package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
class UserAddressListResponseX(var data: ArrayList<DataBean> = arrayListOf()) : SuperResponse() {

    @Serializable
    @Parcelize
    class DataBean(
        var address: String = "",
        var addressId: String = "",
        var addressee: String = "",
        var areaId: Int = 0,
        var areaName: String = "",
        var cityId: Int = 0,
        var cityName: String = "",
        /**
         * 是否默认地址：0 非默认，1 默认
         */
        var isDefault: Int = 0,
        var provinceId: Int = 0,
        var provinceName: String = "",
        var telephone: String = "",
        var isSelected: Boolean = false,
        /**
         * 默认选中
         */
        var defaultSelected: Boolean = false,
        var areaCode: String = "1",
        var lng: Double = 0.0,
        var lat: Double = 0.0,
        /**
         * 是否可选
         */
        @Transient
        var isEnabled: Boolean = true,
    ) : Parcelable
}