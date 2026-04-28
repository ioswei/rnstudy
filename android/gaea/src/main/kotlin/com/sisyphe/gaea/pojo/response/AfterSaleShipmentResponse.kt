package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.AddressEntity
import com.sisyphe.gaea.entity.AppOrderDeliveryDetailsEntity
import com.sisyphe.gaea.entity.LogisticsEntity
import com.sisyphe.gaea.entity.OrderProductEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class AfterSaleShipmentResponse(
    var data: AfterSaleShipmentEntity = AfterSaleShipmentEntity()
) : SuperResponse()


@Serializable
data class AfterSaleShipmentEntity(
    /**
     * 	售后单编号
     */
    var afterSaleOrderCode: String = "",

    /**
     * 交货流水
     */
    var detailsDTOList: ArrayList<AppOrderDeliveryDetailsEntity> = arrayListOf(),

    /**
     * 	收货人信息
     */
    var orderConsigneeInfoV2DTO: AddressEntity = AddressEntity(),

    /**
     * 商品明细
     */
    var orderDetailV2DTOList: MutableList<OrderProductEntity>? = null,

    /**
     * 物流包裹跟踪信息
     */
    var orderLogisticsV2DTOS: MutableList<LogisticsEntity>? = null
)
