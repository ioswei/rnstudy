package com.sisyphe.order.activity.shopping

import com.sisyphe.gaea.entity.GoodsSkuEntity
import com.sisyphe.gaea.entity.OrderProductEntity

/**
 * 订单/购物车-新老实体转换工具类
 */
object CovertToEntity {

    /**
     * 新旧实体转换(GoodsSkuEntity->OrderProductEntity)
     */
    fun covertSkuToOrderProductEntity(productBean: GoodsSkuEntity): OrderProductEntity {
        return OrderProductEntity().apply {
            skuImageUrl = productBean.skuImageUrl
            appShowName = productBean.appShowName
            authorAdapter = productBean.authorAdapter
            skuType = productBean.skuType
            publisher = productBean.publisher
            skuAttribute = productBean.skuAttribute
            deliverAmount = productBean.deliverAmount
            afterSaleAmount = productBean.afterSaleAmount
            price = productBean.price
            originalPrice = productBean.originalPrice
            isNormal = productBean.gifts == 0
            gifts = productBean.gifts
            skuCode = productBean.skuCode
            spuCode = productBean.spuCode
            unSale = productBean.unSale
            openSearch = productBean.openSearch
        }
    }
}