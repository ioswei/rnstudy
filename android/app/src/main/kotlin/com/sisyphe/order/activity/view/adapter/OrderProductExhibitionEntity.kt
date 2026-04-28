package com.sisyphe.order.activity.view.adapter

import com.sisyphe.gaea.pojo.order.response.AskCardEntity
import com.sisyphe.gaea.pojo.order.response.OfflineOrderProductEntity

data class OrderProductExhibitionEntity(
    /**
     * 当前领域内的序列号
     */
    var serialNumber: Int = -1,

    var productType: ProductType = ProductType.EMPTY,

    var title: String = "",

    var offlineOrderProductEntity: OfflineOrderProductEntity? = null,

    var askCardEntity: AskCardEntity? = null,

    var additionalEntity: OfflineOrderProductEntity? = null,

    var giftEntity: OfflineOrderProductEntity? = null,

    var pickUpEntity: OfflineOrderProductEntity? = null,
) {

    enum class ProductType(val code: Int, val describe: String) {
        GOODS(0, "商品"),
        ASK_CARD_SINGLE(1, "单张储值卡"),
        ASK_CARD_BATCH(2, "批量储值卡"),
        ADDITIONAL(3, "附加商品"),
        GIFT(4, "赠品"),
        TITLE(5, ""),
        EMPTY(6, ""),
        PICK_UP(7, "自提商品"),
    }
}