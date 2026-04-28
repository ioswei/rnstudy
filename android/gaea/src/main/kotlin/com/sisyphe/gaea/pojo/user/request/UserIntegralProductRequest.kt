package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

@Serializable
data class UserIntegralProductRequest(
    /**
     * 积分商品类目Id
     */
    var integralShopCategoryIds: MutableList<String>?,
    /**
     * 排序规则
     * STOCK_PRIORITY：按照优先有货排序（默认排序基础上）
     * INTEGRAL_NUM_ASC：按照积分值正序排序
     * INTEGRAL_NUM_DESC：按照积分值倒序排序
     * INTEGRAL_BACKEND_CONFIG：按照积分后台设置的排序:默认排序 ,可用值:STOCK_PRIORITY,INTEGRAL_NUM_ASC,INTEGRAL_NUM_DESC,INTEGRAL_BACKEND_CONFIG
     */
    var orderBy: String,
    /**
     * [分页]当前页码
     */
    var pageNum: Int,
    /**
     * [分页]每页记录数
     */
    var pageSize: Int,
    /**
     * 查询的库存类型,可用值:ALL,IN_STOCK,OUT_OF_STOCK
     */
    var queryStockType: String = "ALL"
)