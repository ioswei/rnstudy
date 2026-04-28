package com.sisyphe.im.bean

/**
 *Created by chm
 *on 2020/11/27
 */
data class OrderBean(
    var skuName: String = "",
    var skuImageUrl: String? = null,
    var orderCode: String = "",
    //订单状态
    //待付款:1 待发货:2 运输中:3 派送中:4 已完成:5 待评价:6 已取消:7
    var orderStatus: Int = 0,
    var totalFee: Int = 0,
    var goodsCount: String = "",
    var createTime: String = "",
    var isAfterSale: Int = 0
)