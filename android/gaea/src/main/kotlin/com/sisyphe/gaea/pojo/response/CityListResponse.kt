package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class CityListResponse(var data: MutableList<CityBean> = mutableListOf()) : SuperResponse(), Parcelable {

    @Serializable
    @Parcelize
    data class CityBean(
        var cityAddress: String = "",
        var cityAddressName: String = "",
        var provinceAddress: String = "",
        var provinceAddressName: String = "",
        var latitude: Double = 0.0,
        var longitude: Double = 0.0,
    ) : Parcelable
}