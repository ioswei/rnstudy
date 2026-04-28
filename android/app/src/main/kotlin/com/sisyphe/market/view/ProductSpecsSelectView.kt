package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.SkuPropertiesEntity
import com.sisyphe.mobile.databinding.LibMarketLayoutProductSpecsSelectBinding
import com.sisyphe.market.view.adapter.PurchaseWithStationerySpecificationsAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

/**
 * 商品规格选择器
 */
@AndroidEntryPoint
class ProductSpecsSelectView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private val binding = LibMarketLayoutProductSpecsSelectBinding.inflate(LayoutInflater.from(context), this)

    /**
     * 选中规格提示，状态说明，sku中包含选中规格的价格区间，库存，选中的sku
     */
    private var onItemSelectListener: (String, String, String, Int, SkuEntity?) -> Unit = { _, _, _, _, _ -> }

    @Inject
    lateinit var purchaseWithStationerySpecificationsAdapter: PurchaseWithStationerySpecificationsAdapter

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)

        binding.libMarketLayoutProductSpecsSelectRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = purchaseWithStationerySpecificationsAdapter.apply {
                setOnItemClickListener { _, _, arrayList, selectSkuList ->
                    launch(Dispatchers.IO) {
                        val info = getChoiceSpecificationsInfo(arrayList)
                        val price = getSelSkuPrice(selectSkuList)
                        val stock = getSelSkuStock(selectSkuList)
                        withContext(Dispatchers.Main) {
                            onItemSelectListener.invoke(
                                info["tips"] ?: "",
                                info["state"] ?: "",
                                price,
                                stock,
                                if ((selectSkuList.size > 0) && (info["selectOk"] == "1")) selectSkuList[0] else null
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * @param goodsEntity 商品实例
     * @param defaultSelectSkuCode 默认选中skuCode
     */
    fun setData(goodsEntity: GoodsEntity, defaultSelectSkuCode: String = "") {
        // 展示的规格列表
        val skuPropertiesList = mutableListOf<SkuPropertiesEntity>()
        // 展示的sku列表
        val skuList = mutableListOf<SkuEntity>()
        // 准备展示数据
        formatShowData(goodsEntity, skuPropertiesList, skuList)
        // 选中的sku的规格名称
        val defaultSelectPropertyName = skuList.find { it.skuCode == defaultSelectSkuCode }?.primaryProperty

        if (skuPropertiesList.isNotEmpty()) {
            purchaseWithStationerySpecificationsAdapter.setData(skuPropertiesList, skuList, defaultSelectPropertyName)
        } else {
            val tips = ""
            val state = when (goodsEntity.spuStatus) {
                0 -> {
                    "有现货"
                }

                1 -> {
                    "已下架"
                }

                2 -> {
                    "已售罄"
                }

                3 -> {
                    "已删除"
                }

                else -> ""
            }
            val salePrice = if (skuList.isNotEmpty()) {
                String.format("%.2f", skuList[0].salePrice)
            } else {
                "0.0"
            }

            val stock = if (skuList.isNotEmpty()) {
                skuList[0].stockAmount
            } else {
                0
            }
            val skuEntity = if (skuList.isNotEmpty()) {
                skuList[0]
            } else {
                null
            }
            onItemSelectListener.invoke(tips, state, salePrice, stock, skuEntity)
        }
    }

    /**
     * 整合展示数据
     */
    private fun formatShowData(
        goodsEntity: GoodsEntity,
        skuPropertiesList: MutableList<SkuPropertiesEntity>,
        skuList: MutableList<SkuEntity>
    ) {
        /* 处理聚合商品的规格属性，因为多规格使用“primaryProperty”字段进行规格匹配，聚合商品使用“aggregateName”字段匹配。
                为了统一处理，所以将聚合商品的“primaryProperty”字段重新赋值 */
        goodsEntity.goodsAggList.forEach { goodsAgg ->
            goodsAgg.primaryProperty = goodsAgg.aggregateName
        }
        // 有组合商品
        if (goodsEntity.goodsComboList.isNotEmpty()) {
            val propertyValues = mutableListOf<String>()
            val skuPropertiesEntity = SkuPropertiesEntity(
                propertyName = "规格",
                propertyValues = propertyValues,
            )
            skuPropertiesList.add(skuPropertiesEntity)

            // 整理组合商品
            goodsEntity.goodsComboList.forEach {
                propertyValues.add(it.comboName)
                skuList.add(SkuEntity(
                    primaryProperty = it.comboName,
                    stockAmount = it.stockAmount,
                    salePrice = it.comboPrice,
                    skuCode = it.comboCode,
                    isCombo = true,
                    skuStatus = it.comboStatus,
                    // 组合商品只有两个状态，需要转换成商品对应的状态
                    publishStatus = if (it.publishStatus == 1) 2 else 0,
                    advanceStatus = it.presaleStatus,
                    soldOut = it.soldOut,
                    presaleId = it.presaleId,
                ))
            }
            if (goodsEntity.goodsAggList.isNotEmpty()) {
                goodsEntity.goodsAggList.forEach {
                    propertyValues.add(it.primaryProperty)
                    skuList.add(it)
                }
            } else {
                goodsEntity.skus.forEach {
                    propertyValues.add(it.primaryProperty.ifEmpty { it.skuName })
                    it.primaryProperty = it.primaryProperty.ifEmpty { it.skuName }
                    skuList.add(it)
                }
            }
        } else {
            skuPropertiesList.addAll(goodsEntity.skuPrimaryProperty)
            skuList.addAll(goodsEntity.goodsAggList.ifEmpty { goodsEntity.skus })
        }
    }

    /**
     * 设置回调
     */
    fun setOnItemSelectListener(onItemSelectListener: (String, String, String, Int, SkuEntity?) -> Unit) {
        this.onItemSelectListener = onItemSelectListener
    }

    /**
     * 获取选择规格后的提示语
     */
    private fun getChoiceSpecificationsInfo(specifications: MutableList<SkuPropertiesEntity>): MutableMap<String, String> {
        var selTips = "已选："
        var unSelTips = "请选择："
        // 是否选择完成
        var isSelOk = true
        var specificationStateStr = ""
        specifications.forEach { groupEntity ->
            if (groupEntity.isSelected == true) {
                groupEntity.propertyEntities?.filter { entity -> entity.isSelect == true }?.forEach { childEntity ->
                    selTips = "$selTips${childEntity.value}，"
                    if (childEntity.isPublish) {
                        specificationStateStr = "$specificationStateStr(下架)"
                    }
                    if (childEntity.isSoldOut) {
                        specificationStateStr = "$specificationStateStr(缺货)"
                    }
                    if (childEntity.isProperty) {
                        specificationStateStr = "$specificationStateStr(无组合)"
                    }
                }
            } else {
                isSelOk = false
                unSelTips = "$unSelTips${groupEntity.propertyName}，"
            }
        }

        val specificationInfo = mutableMapOf<String, String>()

        // 规格是否选择完成
        specificationInfo["selectOk"] = if (isSelOk) {
            /*完成*/
            "1"
        } else {
            /*未完成*/
            "0"
        }

//        specificationInfo["tips"] = if (isSelOk) {
//            if (selTips.length > 3) {
//                selTips.substring(0, selTips.length - 1)
//            } else {
//                selTips
//            }
//        } else {
//            if (unSelTips.length > 4) {
//                unSelTips.substring(0, unSelTips.length - 1)
//            } else {
//                unSelTips
//            }
//        }
        specificationInfo["tips"] = if (selTips.length > 3) {
            selTips.substring(0, selTips.length - 1)
        } else {
            "${selTips}请选择规格"
        }
        specificationInfo["state"] = when {
            specificationStateStr.contains("(下架)") -> {
                "已下架"
            }

            specificationStateStr.contains("(缺货)") -> {
                "已售罄"
            }

            specificationStateStr.contains("(无组合)") -> {
                "已删除"
            }

            else -> {
                if (isSelOk) {
                    "有现货"
                } else {
                    ""
                }
            }
        }
        return specificationInfo
    }

    /**
     * 获取选中sku价格区间
     */
    private fun getSelSkuPrice(selSkus: MutableList<SkuEntity>): String {
        val priceList = mutableListOf<Double>()
        selSkus.forEach {
            if (it.publishStatus != 0) {
                priceList.add(it.salePrice)
            }
        }
        val minPrice = priceList.minOrNull()
        val maxPrice = priceList.maxOrNull()
        return if (minPrice == maxPrice) {
            String.format("%.2f", minPrice)
        } else {
            String.format("%.2f-%.2f", minPrice, maxPrice)
        }
    }

    /**
     * 获取选中sku库存
     */
    private fun getSelSkuStock(selSkus: MutableList<SkuEntity>): Int {
        val stockList = mutableListOf<Int>()
        selSkus.forEach { stockList.add(it.stockAmount) }
        return stockList.maxOrNull() ?: 0
    }

}