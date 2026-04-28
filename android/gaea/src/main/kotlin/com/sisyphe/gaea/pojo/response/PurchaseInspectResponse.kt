package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 计算订单价格
 */
@Serializable
data class PurchaseInspectResponse(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    class DataBean {
        /**
         * 购买数量超限商品列表
         */
        var quantityOutOfLimitList: MutableList<ProductBean> = mutableListOf()

        /**
         * 库存超限商品列表
         */
        var stockOutOfLimitList: MutableList<ProductBean> = mutableListOf()

    }
}