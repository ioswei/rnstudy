package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsSkuEntity
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.entity.OrderEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import kotlinx.serialization.Serializable


/**
 *Created by chm
 *on 2020/11/30
 */
@Serializable
data class ReceiptListResponseX(var `data`: MutableList<ReceiptBean> = mutableListOf()) : SuperResponse() {

    @Serializable
    data class ReceiptBean(
        /**
         * 开票的信息
         */
        var invoiceCompatibleHandleResultDTO: OrderDetailV2lResponseX.DataBean.InvoiceCompatibleHandleResultDTO? = null,

        /**
         * 发票信息
         */
        var orderInvoiceDetailV2DTO: InvoiceEntity? = null,

        /**
         * 订单商品明细
         */
        var orderListInfoV2DTO: ArrayList<GoodsSkuEntity> = arrayListOf(),

        /**
         * 订单主要信息
         */
        var orderMainInfoDTO: OrderEntity? = null,
    )
}