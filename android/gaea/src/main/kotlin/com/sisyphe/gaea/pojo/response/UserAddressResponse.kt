package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 收件人地址
 */
@Serializable
class UserAddressResponse(var data: UserAddressListResponseX.DataBean? = null) : SuperResponse()