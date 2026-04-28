package com.sisyphe.market.dialog.specSelector.common

import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.framework.trackLambda
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 规格选择器埋点统计工具
 */
object SpecSelectorStatisticsUtil {

    // 按钮内容
    private var buttonContent: String = ""
    // 主商品
    private var goodsEntity: GoodsEntity? = null
    // 普通商品sku
    private var currentSkuEntity: SkuEntity? = null
    // 普通商品数量
    private var currentCount: Int = 0
    // 组合商品
    private var currentComboEntity: ProductGroupResponse.ProductGroupEntity? = null
    // 组合商品数量
    private var currentComboCount: Int = 0
    // 来源名称
    private var sourceName: String? = ""
    // 重磅发售id
    private var majorReleaseId: String? = ""

    /**
     * 购买按钮点击埋点
     * @param buttonContent 按钮内容
     * @param goodsEntity 主商品
     * @param currentSkuEntity 普通商品sku
     * @param currentCount 普通商品数量
     * @param currentComboEntity 组合商品
     * @param currentComboCount 组合商品数量
     * @param sourceName 来源名称
     * @param majorReleaseId 重磅发售id
     */
    fun buyButtonStatistics(
        buttonContent: String,
        goodsEntity: GoodsEntity? = null,
        currentSkuEntity: SkuEntity? = null,
        currentCount: Int = 0,
        currentComboEntity: ProductGroupResponse.ProductGroupEntity? = null,
        currentComboCount: Int = 0,
        sourceName: String? = "",
        majorReleaseId: String? = "",
    ) {
        SpecSelectorStatisticsUtil.buttonContent = buttonContent
        SpecSelectorStatisticsUtil.goodsEntity = goodsEntity
        SpecSelectorStatisticsUtil.currentSkuEntity = currentSkuEntity
        SpecSelectorStatisticsUtil.currentCount = currentCount
        SpecSelectorStatisticsUtil.currentComboEntity = currentComboEntity
        SpecSelectorStatisticsUtil.currentComboCount = currentComboCount
        SpecSelectorStatisticsUtil.sourceName = sourceName
        SpecSelectorStatisticsUtil.majorReleaseId = majorReleaseId
        
        when (buttonContent) {
            "预售购买" -> {
                presaleStatistics()
                presaleBuyStatistics()
            }
            "立即购买" -> {
                nowBuyStatistics()
                nowBuyBuriedPoint()
            }
            "确定" -> {
                confirmStatistics()
                nowBuyBuriedPoint()
            }
        }
    }

    /**
     * 加购按钮点击埋点
     * @param buttonContent 按钮内容
     * @param goodsEntity 主商品
     * @param currentSkuEntity 普通商品sku
     * @param currentCount 普通商品数量
     * @param currentComboEntity 组合商品
     * @param currentComboCount 组合商品数量
     * @param sourceName 来源名称
     * @param majorReleaseId 重磅发售id
     */
    fun addShoppingCartButtonStatistics(
        buttonContent: String,
        goodsEntity: GoodsEntity? = null,
        currentSkuEntity: SkuEntity? = null,
        currentCount: Int = 0,
        currentComboEntity: ProductGroupResponse.ProductGroupEntity? = null,
        currentComboCount: Int = 0,
        sourceName: String? = "",
        majorReleaseId: String? = "",
    ) {
        SpecSelectorStatisticsUtil.buttonContent = buttonContent
        SpecSelectorStatisticsUtil.goodsEntity = goodsEntity
        SpecSelectorStatisticsUtil.currentSkuEntity = currentSkuEntity
        SpecSelectorStatisticsUtil.currentCount = currentCount
        SpecSelectorStatisticsUtil.currentComboEntity = currentComboEntity
        SpecSelectorStatisticsUtil.currentComboCount = currentComboCount
        SpecSelectorStatisticsUtil.sourceName = sourceName
        SpecSelectorStatisticsUtil.majorReleaseId = majorReleaseId

        when (buttonContent) {
            "加入购物车" -> {
                addCartStatistics()
            }
            "确定" -> {
                confirmStatistics()
            }
        }
    }

    /**
     * 点击"确定"按钮埋点
     */
    private fun confirmStatistics() {
        trackLambda("GoodsPageComfirmPopupComfirmButtonClick") {
            buildJsonObject {
                put("GoodsSpuCode", goodsEntity?.spuCode)
                put("GoodsSpuName", goodsEntity?.spuName)
                put("GoodsSkuCode", currentComboEntity?.comboCode ?: currentSkuEntity?.skuCode)
                put("GoodsSkuName", currentComboEntity?.comboName ?: currentSkuEntity?.skuName)
                put("GoodsSkuQty", currentComboEntity?.let { currentComboCount } ?: currentCount)
            }
        }
    }

    /**
     * 点击"预售购买"按钮埋点
     */
    private fun presaleBuyStatistics() {
        trackLambda("GoodsPageComfirmPopupBuyPresaleButtonClick"){
            buildJsonObject {
                put("GoodsSpuCode", goodsEntity?.spuCode) // 商品SPU编码
                put("GoodsSpuName", goodsEntity?.spuName) // 商品SPU名称
                put("GoodsSkuCode", currentComboEntity?.comboCode ?: currentSkuEntity?.skuCode) // 商品SKU编码
                put("GoodsSkuName", currentComboEntity?.comboName ?: currentSkuEntity?.skuName) // 商品SKU名称
                put("GoodsSkuQty", currentComboEntity?.let { currentComboCount } ?: currentCount) // 商品SKU数
            }
        }
    }

    /**
     * 点击"立即购买"按钮埋点
     */
    private fun nowBuyStatistics() {
        trackLambda("GoodsPageComfirmPopupBuyNowButtonClick"){
            buildJsonObject {
                put("GoodsSpuCode", goodsEntity?.spuCode) // 商品SPU编码
                put("GoodsSpuName", goodsEntity?.spuName) // 商品SPU名称
                put("GoodsSkuCode", currentComboEntity?.comboCode ?: currentSkuEntity?.skuCode) // 商品SKU编码
                put("GoodsSkuName", currentComboEntity?.comboName ?: currentSkuEntity?.skuName) // 商品SKU名称
                put("GoodsSkuQty", currentComboEntity?.let { currentComboCount } ?: currentCount) // 商品SKU数
            }
        }
    }

    /**
     * 点击"加入购物车"按钮埋点
     */
    private fun addCartStatistics() {
        trackLambda("GoodsPageComfirmPopupAddToCartButtonClick"){
            buildJsonObject {
                put("GoodsSpuCode", goodsEntity?.spuCode) // 商品SPU编码
                put("GoodsSpuName", goodsEntity?.spuName) // 商品SPU名称
                put("GoodsSkuCode", currentComboEntity?.comboCode ?: currentSkuEntity?.skuCode) // 商品SKU编码
                put("GoodsSkuName", currentComboEntity?.comboName ?: currentSkuEntity?.skuName) // 商品SKU名称
                put("GoodsSkuQty", currentComboEntity?.let { currentComboCount } ?: currentCount) // 商品SKU数
            }
        }
    }

    /**
     * 重磅发售商品预售埋点
     */
    private fun presaleStatistics(
        sourceName: String = "",
        majorReleaseId: String = "",
        goodsEntity: GoodsEntity? = null,
        currentSkuEntity: SkuEntity? = null,
        currentCount: Int = 0
    ) {
        // 重磅发售商品页 预售购买埋点
        if (sourceName == "重磅发售商品页") {
            trackLambda("MajorReleaseGoodsPageComfirmPopupComfirmButtonClick") {
                buildJsonObject {
                    put("BuyType", "预售购买") // 购买方式
                    put("GoodsSpuCode", goodsEntity?.spuCode) // 商品SPU编码
                    put("GoodsSpuName", goodsEntity?.spuName) // 商品SPU名称
                    put("GoodsSkuCode", currentSkuEntity?.skuCode) // 商品SKU编码
                    put("GoodsSkuName", currentSkuEntity?.skuName) // 商品SKU名称
                    put("GoodsSkuQty", currentCount) // 商品SKU数
                    put("MajorReleaseId", majorReleaseId) // 重磅发售id
                }
            }
        }
    }

    /**
     * 重磅发售商品购买埋点
     */
    private fun nowBuyBuriedPoint(
        sourceName: String = "",
        majorReleaseId: String = "",
        goodsEntity: GoodsEntity? = null,
        currentSkuEntity: SkuEntity? = null,
        currentCount: Int = 0
    ) {
        if (sourceName == "重磅发售商品页") {
            trackLambda("MajorReleaseGoodsPageComfirmPopupComfirmButtonClick") {
                buildJsonObject {
                    put("BuyType", "立即购买") // 购买方式
                    put("GoodsSpuCode", goodsEntity?.spuCode) // 商品SPU编码
                    put("GoodsSpuName", goodsEntity?.spuName) // 商品SPU名称
                    put("GoodsSkuCode", currentSkuEntity?.skuCode) // 商品SKU编码
                    put("GoodsSkuName", currentSkuEntity?.skuName) // 商品SKU名称
                    put("GoodsSkuQty", currentCount) // 商品SKU数
                    put("MajorReleaseId", majorReleaseId) // 重磅发售id
                }
            }
        }
    }
}