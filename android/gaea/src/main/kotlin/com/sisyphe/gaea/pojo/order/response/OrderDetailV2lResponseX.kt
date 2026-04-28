package com.sisyphe.gaea.pojo.order.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.AddressEntity
import com.sisyphe.gaea.entity.AppOrderDeliveryDetailsEntity
import com.sisyphe.gaea.entity.DiscountComboEntity
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.entity.LogisticsEntity
import com.sisyphe.gaea.entity.OrderCreateInfoEntity
import com.sisyphe.gaea.entity.OrderDiscountInfoDTOEntity
import com.sisyphe.gaea.entity.OrderEntity
import com.sisyphe.gaea.entity.OrderOutOfStockInfoEntity
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.gaea.entity.OrderShipmentInfoEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class OrderDetailV2lResponseX(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    @Parcelize
    class DataBean(
        /**
         * 发票信息
         */
        var orderInvoiceDetailV2DTO: InvoiceEntity? = null,

        /**
         * 历史发票兼容处理DTO 1.4.8及以后启用
         */
        var invoiceCompatibleHandleResultDTO: InvoiceCompatibleHandleResultDTO? = null,

        /**
         * 收货人信息
         */
        var orderConsigneeInfoV2DTO: AddressEntity? = null,

        /**
         * 订单商品明细
         */
        var orderDetailV2DTOList: List<OrderProductEntity> = arrayListOf(),

        /**
         * 订单活动优惠信息
         */
        var orderDiscountInfoDTO: MutableList<OrderDiscountInfoDTOEntity>? = null,

        /**
         * 订单运费活动优惠信息
         */
        var orderFreightInfoDTO: MutableList<OrderDiscountInfoDTOEntity>? = null,
        /**
         * 商品组合优惠信息
         */
        var comboDiscountInfos: MutableList<DiscountComboEntity> = mutableListOf(),

        /**
         * 订单券活动优惠信息
         */
        var orderCouponInfoDTO: MutableList<OrderDiscountInfoDTOEntity>? = null,

        /**
         * 物流包裹跟踪信息
         */
        var orderLogisticsV2DTOS: ArrayList<LogisticsEntity> = arrayListOf(),

        /**
         * 订单主要信息
         */
        var orderMainInfoDTO: OrderEntity = OrderEntity(),

        /**
         * 支付信息
         */
        var orderPayInfoV2DTO: OrderEntity? = null,

        /**
         * App下单信息(目前只有一条数据,取第一个就行了)
         */
        var appOrderCreateInfoDTOS: MutableList<OrderCreateInfoEntity> = mutableListOf(),

        /**
         * 缺货订单信息
         */
        var orderOutOfStockInfoV2DTOS: MutableList<OrderOutOfStockInfoEntity> = mutableListOf(),

        /**
         * 订单发货信息
         */
        var orderShipmentInfoV2DTOS: MutableList<OrderShipmentInfoEntity> = mutableListOf(),

        /**
         * App订单发货详情信息
         */
        var appOrderDeliveryDetailsDTOS: ArrayList<AppOrderDeliveryDetailsEntity> = arrayListOf(),
    ) : Parcelable {

        @Serializable
        @Parcelize
        data class InvoiceCompatibleHandleResultDTO(
            /**
             * true=老订单已开票、false=老订单未开票
             */
            var isMakeInvoice: Boolean? = null,
            /**
             * true=老订单、false=新订单
             */
            var isOldOrder: Boolean? = null,
        ) : Parcelable

    }
}