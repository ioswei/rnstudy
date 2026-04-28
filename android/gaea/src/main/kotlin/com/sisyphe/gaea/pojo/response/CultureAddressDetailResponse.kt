package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 获取我的活动列表
 */
@Serializable
data class CultureAddressDetailResponse(var data: CultureAddressDetailBean = CultureAddressDetailBean()) : SuperResponse() {

    @Serializable
    data class CultureAddressDetailBean(
        var baiDuAddress: AddressInfo = AddressInfo(),
        var gaoDeAddress: AddressInfo = AddressInfo(),
        var appleAddress: AddressInfo = AddressInfo(),
        var relateStationCode: String = "",
        var relateStationType: String = "",
    ) {

        @Serializable
        data class AddressInfo(var latitude: Double = 0.0, var longitude: Double = 0.0)
    }
}