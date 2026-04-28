package com.sisyphe.gaea.pojo.order.response

import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.entity.OrderEntity
import com.sisyphe.gaea.entity.OrderProductEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 * @author Kevin.He
 * @description
 * @date 2020/7/14
 */
@Serializable
data class OrderNewListResponseX(var data: PageEntity<DataBean> = PageEntity()) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 发票信息
         */
        val orderInvoiceDetailV2DTO: InvoiceEntity? = null,
        /**
         * 订单商品明细
         */
        val orderListInfoV2DTO: MutableList<OrderProductEntity>? = null,
        /**
         * 订单主要信息
         */
        val orderMainInfoDTO: OrderEntity? = null,
    )

}