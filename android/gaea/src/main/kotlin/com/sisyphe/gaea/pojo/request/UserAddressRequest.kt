package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class UserAddressRequest(
    var address: String? = null,
    var addressId: Int? = null,
    var addressee: String? = null,
    var areaId: Int? = null,
    var cityId: Int? = null,
    var isDefault: Int? = null,
    var provinceId: Int? = null,
    var telephone: String? = null,
    var areaType: Int = 0,
)