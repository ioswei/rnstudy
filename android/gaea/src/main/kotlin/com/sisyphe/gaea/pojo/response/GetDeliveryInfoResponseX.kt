package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class GetDeliveryInfoResponseX(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 收货人信息
         */
        val consigneeInfoResponse: UserAddressListResponseX.DataBean? = null,
        /**
         * 配送信息
         */
        val deliveryInfoResponse: DeliveryInfoResponse? = null,
    )

    @Serializable
    data class DeliveryInfoResponse(
        /**
         * 配送区域描述
         */
        val deliveryAreaDesc: String? = "",
        /**
         * 运费描述
         */
        val freightDesc: String? = "",
    )
}