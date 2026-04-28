package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 修改地址
 */
@Serializable
data class UpdateOrderAddressResponse(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 是否修改成功
         */
        var modificationSuccessful: Boolean? = false,
        /**
         * 文案信息
         */
        var msg: String? = "",
    )
}