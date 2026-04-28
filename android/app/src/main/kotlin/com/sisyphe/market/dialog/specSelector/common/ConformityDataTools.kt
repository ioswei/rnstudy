package com.sisyphe.market.dialog.specSelector.common

import android.annotation.SuppressLint
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.PressEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.entity.shoppingcart.ProductBean.SingleSkuGiftEntity
import com.sisyphe.gaea.pojo.response.QueryPurchaseLimitBySkuResponse
import com.sisyphe.toolkit.pick

/**
 * 整合数据工具
 */
object ConformityDataTools {

    /**
     * 获取跳转订单确认页商品信息
     */
    fun getToOrderConfirmProductData(
        goodsEntity: GoodsEntity,
        currentSkuEntity: SkuEntity,
        currentCount: Int
    ): ArrayList<ProductBean> {
        val productList = arrayListOf<ProductBean>()
        val productBean = ProductBean(
            spuCode = goodsEntity.spuCode,
            appShowName = goodsEntity.spuName,
            isAdvanceSale = currentSkuEntity.advanceSale != 0,
            skuId = currentSkuEntity.skuCode,
            skuName = currentSkuEntity.aggregateName.ifEmpty { currentSkuEntity.skuName },
            imgUrl = currentSkuEntity.imgUrl,
            spuType = currentSkuEntity.spuType,
            pressInfo = currentSkuEntity.pressInfo.pressName.let { PressEntity(pressName = it) },
            quantity = if (0 == currentCount) 1 else currentCount,
            stockAmount = currentSkuEntity.stockAmount,
            authorAdapter = currentSkuEntity.authorAdapter,
            goodsType = 1,
            singleReachGiftProductInfo = SingleSkuGiftEntity(),
        )
        productBean.skuProperty = currentSkuEntity.primaryProperty
        productBean.price = currentSkuEntity.standardPrice.toString()
        productBean.standardPrice = currentSkuEntity.standardPrice.toString()
        productList.add(productBean)
        return productList
    }


    /**
     * 格式化限购数据
     */
    fun formatLimitData(
        data: QueryPurchaseLimitBySkuResponse.DataBean,
        currentSkuCode: String,
        goodsEntity: GoodsEntity
    ) {
        val stock = data.stock
        val limit = data.limit
        val purchased = data.purchased
        val realStock = if (0 == limit) {
            stock
        } else {
            val surplus = limit - purchased
            if (stock < surplus) {
                stock
            } else {
                surplus
            }
        }

        goodsEntity.goodsAggList.find { skuEntity -> skuEntity.skuCode == currentSkuCode }
            ?.apply {
                stockAmountWithUser = realStock
                stockAmount = stock
            }
        goodsEntity.skus.find { skuEntity -> skuEntity.skuCode == currentSkuCode }?.apply {
            stockAmountWithUser = realStock
            stockAmount = stock
        }
    }

    /**
     * 拼接普通商品
     */
    fun assembleSkuCodeList(
        skuEntity: SkuEntity?,
        goodsEntity: GoodsEntity?,
        activityEntity: GoodsActivityEntity?,
        buyCount: Int,
        singleSkuGiftEntity: ProductBean.SingleSkuGiftEntity
    ): ArrayList<ProductBean> {


        val productList = arrayListOf<ProductBean>()
        val productBean = ProductBean(
            spuCode = skuEntity?.skuCode ?: "",
            appShowName = goodsEntity?.spuName ?: "",
            isAdvanceSale = skuEntity?.advanceSale != 0,
            skuId = skuEntity?.skuCode ?: "",
            skuName = skuEntity?.aggregateName?.ifEmpty { skuEntity.skuName } ?: "",
            imgUrl = skuEntity?.imgUrl ?: "",
            spuType = skuEntity?.spuType,
            pressInfo = skuEntity?.pressInfo?.pressName?.let { PressEntity(pressName = it) },
            quantity = if (0 == buyCount) 1 else buyCount,
            stockAmount = skuEntity?.stockAmount ?: 0,
            authorAdapter = skuEntity?.authorAdapter ?: arrayListOf(),
            activityCode = if (
                (activityEntity?.conditionActivityType == "REACH_GIFT" || activityEntity?.conditionActivityType == "EACH_REACH_GIFT") && 0 >= activityEntity.selectedGoods.size
            ) {
                /*如果选中活动为满赠或每满赠且未选择赠品，就移除活动code*/
                ""
            } else {
                activityEntity?.activityCode ?: ""
            },
            giftsSkuCodes = activityEntity?.selectedGoodsSkuIdsLocal,
            goodsType = 1,
            //满赠券
            singleReachGiftProductInfo = SingleSkuGiftEntity(
                activityCode = singleSkuGiftEntity.activityCode,
                giftProductList = singleSkuGiftEntity.giftProductList
            ),
            couponActivityInfoCode = activityEntity?.activityCode ?: "",
            activityInfoCode = activityEntity?.activityCode ?: "",
            activityType = activityEntity?.activityType ?: ""
        )
        productBean.skuProperty = skuEntity?.primaryProperty
        productBean.price = skuEntity?.salePrice.toString()
        productBean.standardPrice = skuEntity?.standardPrice.toString()
        productList.add(productBean)
        activityEntity?.selectedGoods?.forEach { gift ->
            val giftsBean = ProductBean(
                activityCode = activityEntity.activityCode ?: "",
                spuCode = gift.spuCode,
                appShowName = gift.appShowName,
                skuCode = gift.skuCode,
                skuId = gift.skuCode,
                skuName = gift.skuName ?: "",
                imgUrl = gift.imgUrl ?: "",
                recommendAmount = gift.recommendAmount,
                stockAmount = gift.stockAmount,
                authorAdapter = gift.authorAdapter,
                giftTypeEnum = gift.giftTypeEnum ?: "REAL_GIFT",
                goodsType = 3,
                isGift = true,
                singleReachGiftProductInfo = SingleSkuGiftEntity(
                    activityCode = singleSkuGiftEntity.activityCode,
                    giftProductList = singleSkuGiftEntity.giftProductList
                ),
            )
            productList.add(giftsBean)
        }
        return productList
    }

    /**
     * 拼接组合商品
     */
    @SuppressLint("DefaultLocale")
    fun assembleComboData(
        productGroupEntity: ProductGroupResponse.ProductGroupEntity?,
        buyCount: Int,
        activityEntity: GoodsActivityEntity?,
        singleSkuGiftEntity: ProductBean.SingleSkuGiftEntity
    ): ArrayList<ProductBean> {
        val selectEntityList = productGroupEntity?.comboGroupList?.pick {
            val targetEntity = it.comboGroupDetails.find { goodsEntity -> goodsEntity.isCheck }
                ?: it.comboGroupDetails.getOrNull(0)


            ProductBean(
                comboName = productGroupEntity.comboName,
                optionalNum = it.optionalNum,
                spuCode = targetEntity?.spuCode ?: "",
                spuType = targetEntity?.skuType ?: 1,
                comboGroupName = it.comboGroupName,
                comboCode = it.comboCode,
                comboGroupCode = it.comboGroupCode,
                skuId = it.comboCode,
                skuCode = it.comboGroupDetails.getOrNull(0)?.skuCode ?: "",
                imgUrl = it.comboGroupDetails.getOrNull(0)?.imgUrl,
                appShowName = it.comboGroupDetails.getOrNull(0)?.appShowName ?: "",
                pressInfo = it.comboGroupDetails.getOrNull(0)?.pressInfo,
                authorAdapter = it.comboGroupDetails.getOrNull(0)?.authorAdapter ?: arrayListOf(),
                skuProperty = it.comboGroupDetails.getOrNull(0)?.primaryProperty,
                skuName = productGroupEntity.comboName,
                quantity = it.optionalNum,
                isAdvanceSale = it.comboGroupDetails.getOrNull(0)?.advanceSale == 1,
                singleReachGiftProductInfo = SingleSkuGiftEntity(
                    activityCode = singleSkuGiftEntity.activityCode,
                    giftProductList = singleSkuGiftEntity.giftProductList
                ),
                couponActivityInfoCode = activityEntity?.activityCode ?: "",
                activityInfoCode = activityEntity?.activityCode ?: "",
                activityType = activityEntity?.activityType ?: ""
            )
        }

        val productList = arrayListOf<ProductBean>()

        val productBean = ProductBean(
            comboName = productGroupEntity?.comboName ?: "",
            skuName = productGroupEntity?.comboName ?: "",
            comboPrice = productGroupEntity?.comboPrice ?: 0.0,
            activityCode = activityEntity?.activityCode ?: "",
            price = String.format("%.2f", productGroupEntity?.comboPrice),
            goodsTypeEnum = "COMBO",
            quantity = buyCount,
            skuCode = productGroupEntity?.comboCode ?: "",
            skuId = productGroupEntity?.comboCode ?: "",
            comboDetail = selectEntityList ?: arrayListOf(),
            singleReachGiftProductInfo = SingleSkuGiftEntity(
                activityCode = singleSkuGiftEntity.activityCode,
                giftProductList = singleSkuGiftEntity.giftProductList
            ),
            couponActivityInfoCode = activityEntity?.activityCode ?: "",
            activityInfoCode = activityEntity?.activityCode ?: "",
            activityType = activityEntity?.activityType ?: ""
        )
        productList.add(productBean)
        activityEntity?.selectedGoods?.forEach { gift ->
            val giftsBean = ProductBean(
                activityCode = activityEntity.activityCode ?: "",
                spuCode = gift.spuCode,
                appShowName = gift.appShowName,
                skuCode = gift.skuCode,
                skuId = gift.skuCode,
                skuName = gift.skuName ?: "",
                imgUrl = gift.imgUrl ?: "",
                recommendAmount = gift.recommendAmount,
                stockAmount = gift.stockAmount,
                authorAdapter = gift.authorAdapter,
                giftTypeEnum = gift.giftTypeEnum ?: "REAL_GIFT",
                goodsType = 3,
                isGift = true,
                singleReachGiftProductInfo = SingleSkuGiftEntity(
                    activityCode = singleSkuGiftEntity.activityCode,
                    giftProductList = singleSkuGiftEntity.giftProductList
                ),
            )
            productList.add(giftsBean)
        }
        return productList
    }
}