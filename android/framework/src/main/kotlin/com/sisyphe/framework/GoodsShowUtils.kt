package com.sisyphe.framework

import android.view.View
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.PreSaleEntity
import com.sisyphe.gaea.entity.SkuEntity
import java.util.Locale

/**
 * 商品展示工具
 */
object GoodsShowUtils {

    /**
     * 获取封面url
     */
    fun getCoverUrl(goodsEntity: GoodsEntity): String {
        val isExpired = 0 == goodsEntity.spuPublishStatus
        return if (isExpired) {
            ""
        } else {
            goodsEntity.appImgUrl
        }
    }

    /**
     * 获取封面drawable
     */
    fun getCoverDrawable(): Int {
        return R.mipmap.lib_framework_new_book_pld
    }

    /**
     * 获取标题
     */
    fun getTitleText(goodsEntity: GoodsEntity): String? {
        return if (goodsEntity.appShowName.isNullOrEmpty()) {
            goodsEntity.spuName
        } else {
            goodsEntity.appShowName
        }
    }

    /**
     * 获取作者显示状态
     */
    fun getAuthorVisible(goodsEntity: GoodsEntity): Int {
        val isExpired = 0 == goodsEntity.spuPublishStatus
        return when (goodsEntity.spuType) {
            1, 4 -> {
                if (isExpired) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }

            3 -> {
                View.GONE
            }

            else -> {
                View.GONE
            }
        }
    }

    /**
     * 获取作者显示内容
     */
    fun getAuthorText(goodsEntity: GoodsEntity): String {
        return goodsEntity.authorAdapter.appendAuthorName()
    }

    /**
     * 获取出版社显示状态
     */
    fun getPressVisible(goodsEntity: GoodsEntity): Int {
        val isExpired = 0 == goodsEntity.spuPublishStatus
        return when (goodsEntity.spuType) {
            1, 4 -> {
                if (isExpired) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }

            3 -> {
                View.GONE
            }

            else -> {
                View.GONE
            }
        }
    }

    /**
     * 获取出版社显示内容
     */
    fun getPressText(goodsEntity: GoodsEntity): String {
        return goodsEntity.pressName.ifEmpty {
            goodsEntity.pressInfo.pressName
        }
    }

    /**
     * 获取价格显示内容
     */
    fun getPriceText(goodsEntity: GoodsEntity): String {
        val price = when (goodsEntity.spuType) {
            1, 4 -> {
                if (goodsEntity.salePrice == 0.00) {
                    String.format(Locale.CHINA, "%.2f", goodsEntity.price)
                } else {
                    String.format(Locale.CHINA, "%.2f", goodsEntity.salePrice)
                }
            }

            3 -> {
                if (goodsEntity.minSalePrice >= goodsEntity.maxSalePrice) {
                    String.format(Locale.CHINA, "%.2f", goodsEntity.minSalePrice)
                } else {
                    String.format(Locale.CHINA, "%.2f - %.2f", goodsEntity.minSalePrice, goodsEntity.maxSalePrice)
                }
            }

            else -> {
                if (goodsEntity.salePrice == 0.0) {
                    String.format(Locale.CHINA, "%.2f", goodsEntity.price)
                } else {
                    String.format(Locale.CHINA, "%.2f", goodsEntity.salePrice)
                }
            }
        }
        return price
    }

    /**
     * 获取预售显示状态
     */
    fun getPreSaleVisible(goodsEntity: GoodsEntity): Int {
        val isExpired = 0 == goodsEntity.spuPublishStatus
        return if (goodsEntity.spuAdvanceSale > 0 && !isExpired) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    /**
     * 获取商品当前展示状态
     */
    fun getGoodsNowShowState(
        goodsEntity: GoodsEntity? = null,
        skuEntity: SkuEntity? = null,
        preSaleEntity: PreSaleEntity? = null
    ): PurchaseAreaButtonStatus {
        return if (goodsEntity?.spuPublishStatus == 0) {
            /* 下架（所有sku下架） */
            PurchaseAreaButtonStatus.OFF_THE_SHELF
        } else {
            if (skuEntity?.appChannelOpen == 0) {
                /* 无App售卖渠道 */
                if (goodsEntity?.skuPrimaryProperty?.isNotEmpty() == true) {
                    /* 有销售属性 */
                    PurchaseAreaButtonStatus.NOT_SALE_CHANNEL_HAVE_SALE_PROPERTIES_NO_STOCK
                } else {
                    /* 无销售属性 */
                    PurchaseAreaButtonStatus.NOT_SALE_CHANNEL_NO_HAVE_SALE_PROPERTIES_NO_STOCK
                }
            } else {
                /* 有App售卖渠道 */
                when (skuEntity?.onSale) {
                    0 -> {
                        /* 待开售 */
                        if (goodsEntity?.skuPrimaryProperty?.isNotEmpty() == true) {
                            /* 有销售属性 */
                            PurchaseAreaButtonStatus.TO_BE_SOLD_HAVE_SALE_PROPERTIES
                        } else {
                            /* 无销售属性 */
                            PurchaseAreaButtonStatus.TO_BE_SOLD_NO_HAVE_SALE_PROPERTIES
                        }
                    }

                    1 -> {
                        /* 已开售 */
                        getOnSaleShowState(goodsEntity, preSaleEntity)
                    }

                    else -> {
                        /* 已停售 */
                        if (goodsEntity?.skuPrimaryProperty?.isNotEmpty() == true) {
                            /* 有销售属性 */
                            PurchaseAreaButtonStatus.STOP_SALE_HAVE_SALE_PROPERTIES
                        } else {
                            /* 无销售属性 */
                            PurchaseAreaButtonStatus.STOP_SALE_NO_HAVE_SALE_PROPERTIES
                        }
                    }
                }
            }
        }
    }

    /**
     * 获取已开售展示状态
     */
    private fun getOnSaleShowState(
        goodsEntity: GoodsEntity? = null,
        preSaleEntity: PreSaleEntity? = null
    ): PurchaseAreaButtonStatus {
        return if (preSaleEntity != null && 0 != goodsEntity?.spuAdvanceSale) {
            /* 预售 */
            getPreSaleShowState(preSaleEntity)
        } else {
            /* 非预售 */
            if (0 == goodsEntity?.spuStatus) {
                /* 有库存 */
                PurchaseAreaButtonStatus.NOT_PRESALE_IN_STOCK
            } else if (2 == goodsEntity?.spuStatus) {
                /* 无库存 */
                if (goodsEntity.skuPrimaryProperty.isNotEmpty()) {
                    /* 有销售属性 */
                    PurchaseAreaButtonStatus.NOT_PRESALE_HAVE_SALE_PROPERTIES_NO_STOCK
                } else {
                    /* 无销售属性 */
                    PurchaseAreaButtonStatus.NOT_PRESALE_NO_HAVE_SALE_PROPERTIES_NO_STOCK
                }
            } else {
                PurchaseAreaButtonStatus.OFF_THE_SHELF
            }
        }
    }

    /**
     * 获取预售展示状态
     */
    private fun getPreSaleShowState(
        preSaleEntity: PreSaleEntity? = null
    ): PurchaseAreaButtonStatus {
        return when (preSaleEntity?.advanceStatus) {
            1 -> {
                /* 预售未开始 */
                PurchaseAreaButtonStatus.PRESALE_NOT_START
            }

            2 -> {
                /* 预售中 */
                if (0 == preSaleEntity.presentAdvanceStock) {
                    /* 预售无库存 */
                    PurchaseAreaButtonStatus.PRESALE_NO_STOCK
                } else {
                    /* 预售有库存 */
                    PurchaseAreaButtonStatus.PRESALE_IN_STOCK
                }
            }

            else -> {
                /* 预售取消、预售结束 */
                PurchaseAreaButtonStatus.PRESALE_STOP
            }
        }
    }

    enum class PurchaseAreaButtonStatus(val describe: String) {
        DELETE("商品删除"),
        OFF_THE_SHELF("商品下架"),
        TO_BE_SOLD_HAVE_SALE_PROPERTIES("待开售有销售属性"),
        TO_BE_SOLD_NO_HAVE_SALE_PROPERTIES("待开售无销售属性"),
        STOP_SALE_NO_HAVE_SALE_PROPERTIES("停售无销售属性"),
        STOP_SALE_HAVE_SALE_PROPERTIES("停售有销售属性"),
        PRESALE_NOT_START("预售未开始"),
        PRESALE_STOP("预售结束"),
        PRESALE_NO_STOCK("预售无库存"),
        PRESALE_IN_STOCK("预售有库存"),
        NOT_PRESALE_IN_STOCK("非预售有库存"),
        NOT_PRESALE_HAVE_SALE_PROPERTIES_NO_STOCK("非预售有销售属性无库存"),
        NOT_PRESALE_NO_HAVE_SALE_PROPERTIES_NO_STOCK("非预售无销售属性无库存"),
        NOT_SALE_CHANNEL_HAVE_SALE_PROPERTIES_NO_STOCK("无APP销售渠道有销售属性"),
        NOT_SALE_CHANNEL_NO_HAVE_SALE_PROPERTIES_NO_STOCK("无APP销售渠道无销售属性"),
    }

    fun format(str: String?): String? {
        var string: StringBuilder? = null
        if (!str.isNullOrEmpty()) {
            val array = str.split(" ")
            var date = ""
            if (array.isNotEmpty() && array[0].split("-").size > 2) {
                date = "${array[0].split("-")[1]}-${array[0].split("-")[2]}"
            }
            var time = ""
            if (array.size > 1 && array[1].split(":").size > 1) {
                time = " ${array[1].split(":")[0]}:${array[1].split(":")[1]}"
            }
            string = StringBuilder()
            string.append(date).append(time)
        }
        return string?.toString()
    }

}