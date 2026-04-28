package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

/**
 * @author Kevin.He
 * @description
 * @date 2020/7/14
 */
@Serializable
data class OrderNewListRequest(
    /**
     * 0: 待付款 1：已付款 2：已发货 3：已完成 4：已关闭 不传：全部
     */
    var orderStatus: Int? = null,

    var pageNum: Int = 1,

    var pageSize: Int = 10,

    /**
     * 查询订单关键字
     */
    var keyWord: String? = null,
)