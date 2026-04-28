package com.sisyphe.gaea.pojo.order.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class ExpressListResponse(var data: ArrayList<ExpressInfo> = arrayListOf()) : SuperResponse() {

    @Serializable
    data class ExpressInfo(
        /**
         * 快递公司名称
         */
        var companyName: String = "",
        /**
         * 快递公司编码
         */
        var companyCode: String = "",
        /**
         * 快递公司电话
         */
        var phone: String = "",

        /**
         * 快递公司类型
         */
        var deliveryModeTypes: ArrayList<DeliveryModeTypes> = arrayListOf(),

        /**
         * 快递公司简称（英文）
         */
        var otherDeliverCode: String = "",
    ) {

        enum class DeliveryModeTypes {
            /**
             * 物流
             */
            EXPRESS,

            /**
             * 快递
             */
            FAST_EXPRESS
        }
    }
}