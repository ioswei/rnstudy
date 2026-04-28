package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 缺货订单信息
 */
@Serializable
@Parcelize
class OrderOutOfStockInfoEntity(
    /**
     * 缺货数量
     */
    var amount: Int = 0,
    /**
     * 商品缺货信息ID
     */
    var id: String?,
    /**
     * sku条码
     */
    var isbn: String = "",
    /**
     * 订单code
     */
    var orderCode: String = "",
    /**
     * 商品明细ID. 匹配 订单明细 details -> id
     */
    var orderDetailId: String?,
    /**
     * 订单ID
     */
    var orderId: String?,
    /**
     * sku编号
     */
    var skuCode: String = "",
    /**
     * sku名称
     */
    var skuName: String = "",
    /**
     * 站点编号
     */
    var stationCode: String = "",
    /**
     * 站点名称
     */
    var stationName: String = "",

    ) : Parcelable