package com.sisyphe.framework

import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity

class ProductDetailDialogConfig private constructor(
    val skuCode: String?,
    val spuCode: String?,
    val stationCode: String?,
    var goodsEntity: GoodsEntity?,
    val displayChannel: String?,
    val productViewModel: ProductViewModel?,
    val shoppingCartViewModel: ShoppingCartViewModel?,
    val mirrorViewModel: MirrorViewModel?,
    val activityCode: String?,
    val couponCode: String?,
    val isGift: Boolean,
    val productUUID: String,
    val count: UInt,
    /**
     * 大数据埋点id
     */
    val bigDataId: String? = null,
    val onSwitchPropertiesListener: (skuEntity: SkuEntity, currentCount: Int, comboEntity: ProductGroupResponse.ProductGroupEntity?) -> Unit,
    val onCancelListener: () -> Unit,
    val onAddShoppingCartListener: (Boolean,Int) -> Unit,
) {

    @JvmOverloads
    fun newBuilder() = Builder()

    class Builder {
        private var skuCode: String?
        private var spuCode: String?
        private var goodsEntity: GoodsEntity?
        private var stationCode: String?
        private var displayChannel: String?
        private var productViewModel: ProductViewModel?
        private var shoppingCartViewModel: ShoppingCartViewModel?
        private var mirrorViewModel: MirrorViewModel?
        private var activityCode: String?
        private var couponCode: String?
        private var isGift: Boolean
        private var productUUID: String
        private var count: UInt
        /**
         * 大数据埋点id
         */
        private var bigDataId: String? = null
        private var onSwitchPropertiesListener: (skuEntity: SkuEntity, currentCount: Int, comboEntity: ProductGroupResponse.ProductGroupEntity?) -> Unit
        private var onCancelListener: () -> Unit
        private var onAddShoppingCartListener: (Boolean,Int) -> Unit

        constructor() {
            skuCode = null
            spuCode = null
            goodsEntity = null
            stationCode = null
            displayChannel = null
            productViewModel = null
            shoppingCartViewModel = null
            mirrorViewModel = null
            activityCode = null
            couponCode = null
            isGift = false
            productUUID = ""
            count = 0u
            onSwitchPropertiesListener = { _, _, _ -> }
            onCancelListener = {}
            onAddShoppingCartListener = {_,_->}
        }

        @JvmOverloads
        constructor(config: ProductDetailDialogConfig) {
            skuCode = config.skuCode
            spuCode = config.spuCode
            goodsEntity = config.goodsEntity
            stationCode = config.stationCode
            displayChannel = config.displayChannel
            productViewModel = config.productViewModel
            shoppingCartViewModel = config.shoppingCartViewModel
            mirrorViewModel = config.mirrorViewModel
            activityCode = config.activityCode
            couponCode = config.couponCode
            isGift = config.isGift
            productUUID = config.productUUID
            count = config.count

            /**
             * 大数据埋点id
             */
            bigDataId = config.bigDataId
            onSwitchPropertiesListener = config.onSwitchPropertiesListener
            onCancelListener = config.onCancelListener
            onAddShoppingCartListener = config.onAddShoppingCartListener
        }

        fun setSkuCode(skuCode: String) {
            this.skuCode = skuCode
        }

        fun setSpuCode(spuCode: String) {
            this.spuCode = spuCode
        }

        fun setGoodsEntity(goodsEntity: GoodsEntity?,) {
            this.goodsEntity = goodsEntity
        }

        fun setStationCode(stationCode: String) = apply {
            this.stationCode = stationCode
        }

        fun setDisplayChannel(displayChannel: String) = apply {
            this.displayChannel = displayChannel
        }

        fun setProductViewModel(productViewModel: ProductViewModel) = apply {
            this.productViewModel = productViewModel
        }

        fun setShoppingCartViewModel(shoppingCartViewModel: ShoppingCartViewModel) = apply {
            this.shoppingCartViewModel = shoppingCartViewModel
        }

        fun setMirrorViewModel(mirrorViewModel: MirrorViewModel) = apply {
            this.mirrorViewModel = mirrorViewModel
        }

        fun setProductUUID(productUUID: String) {
            this.productUUID = productUUID
        }

        fun setActivityCode(activityCode: String) = apply {
            this.activityCode = activityCode
        }

        fun setCouponCode(couponCode: String) = apply {
            this.couponCode = couponCode
        }

        fun setOnSwitchPropertiesListener(onSwitchPropertiesListener: (skuEntity: SkuEntity, currentCount: Int, comboEntity: ProductGroupResponse.ProductGroupEntity?) -> Unit) {
            this.onSwitchPropertiesListener = onSwitchPropertiesListener
        }

        fun setOnCancelListener(onCancelListener: () -> Unit) {
            this.onCancelListener = onCancelListener
        }

        fun setOnAddShoppingCartListener(onAddShoppingCartListener: (Boolean,Int) -> Unit) {
            this.onAddShoppingCartListener = onAddShoppingCartListener
        }

        fun setIsGift(isGift: Boolean) {
            this.isGift = isGift
        }

        fun setCount(count: UInt) {
            this.count = count
        }

        fun setMajorReleaseId(bigDataId: String) {
            this.bigDataId = bigDataId
        }

        fun build(): ProductDetailDialogConfig {
            return ProductDetailDialogConfig(
                skuCode = skuCode,
                spuCode = spuCode,
                goodsEntity = goodsEntity,
                stationCode = stationCode,
                displayChannel = displayChannel,
                productViewModel = productViewModel,
                shoppingCartViewModel = shoppingCartViewModel,
                mirrorViewModel = mirrorViewModel,
                activityCode = activityCode,
                couponCode = couponCode,
                isGift = isGift,
                productUUID = productUUID,
                count = count,
                bigDataId = bigDataId,
                onSwitchPropertiesListener = onSwitchPropertiesListener,
                onCancelListener = onCancelListener,
                onAddShoppingCartListener = onAddShoppingCartListener,
            )
        }
    }
}