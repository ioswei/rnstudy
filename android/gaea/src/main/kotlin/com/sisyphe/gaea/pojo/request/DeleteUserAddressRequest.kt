package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class DeleteUserAddressRequest(var addressId: String)