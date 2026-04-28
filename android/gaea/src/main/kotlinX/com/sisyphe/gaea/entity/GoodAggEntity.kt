package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 聚合关联商品信息
 */
@Deprecated(
    message = "该字段废弃，已经合并",
    replaceWith = ReplaceWith(expression = "SkuEntity", imports = arrayOf("com.sisyphe.gaea.entity")),
    level = DeprecationLevel.WARNING
)
@Serializable
@Parcelize
data class GoodsAggEntity(
    /**
     * 购物车规格选择名称
     */
    var aggregateName: String? = null,
    /**
     * 商品图片
     */
    var image: String? = null,
    /**
     * 上架状态, 2：已上架 1：上架中 0： 下架 前端设置:上架状态, 2：立即上架 1：定时上架 0：下架
     */
    var publishStatus: Int? = null,
    /**
     * sku编码
     */
    var skuCode: String? = null,
    /**
     * sold_out
     */
    var soldOut: Int? = null,
    /**
     * spu编码
     */
    var spuCode: String? = null,
    /**
     * stock_amount
     */
    var stockAmount: Int? = null,

    ) : Parcelable {

}