package com.sisyphe.market.dialog.specSelector.model

import androidx.lifecycle.LifecycleOwner
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.OrderViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.request.CalcPriceRequest
import com.sisyphe.gaea.pojo.request.MarketActivityGiftRequest
import com.sisyphe.gaea.pojo.request.ProductDetailRequest
import com.sisyphe.gauge.selector.viewmodel.SpecGiftsListEvent
import com.sisyphe.market.dialog.specSelector.Contract

abstract class BaseModel(private val mainPresenter: Contract.Presenter) : Contract.Model {

    protected var productViewModel: ProductViewModel? = null
    protected var shoppingCartViewModel: ShoppingCartViewModel? = null
    protected var marketViewModel: MarketViewModel? = null
    protected var orderViewModel: OrderViewModel? = null
    protected var mirrorViewModel: MirrorViewModel? = null
    protected var lifecycleOwner: LifecycleOwner? = null

    override fun initData(data: MutableMap<String, Any>) {
        productViewModel = data["productViewModel"] as ProductViewModel?
        shoppingCartViewModel = data["shoppingCartViewModel"] as ShoppingCartViewModel?
        marketViewModel = data["marketViewModel"] as MarketViewModel?
        orderViewModel = data["orderViewModel"] as OrderViewModel?
        lifecycleOwner = data["lifecycleOwner"] as LifecycleOwner?
    }


    /**
     * 查询spu-main-info 接口
     */
    override fun getProductInfo(spuCode: String?, stationCode: String?, displayChannel: String?) {
        productViewModel?.getProductDetail2Spec(
            ProductDetailRequest(
                spuCode = spuCode,
                stationCode = stationCode,
                displayChannel = displayChannel
            )
        )?.observeForever {
            it.response?.let { response ->
                getProductInfoSuccess(response.data)
            }
        }
    }

    /**
     * 获取主商品成功
     */
    abstract fun getProductInfoSuccess(goodsEntity: GoodsEntity)

    /**
     * 提醒补货
     */
    override fun requestRemindReplenishment(spuCode: String, skuCode: String) {
        shoppingCartViewModel?.toastReplenishStock(skuCode, spuCode)?.observeForever { response ->
            response.response?.let {
                mainPresenter.remindReplenishmentCallBack(isSuccess = it.data)
            } ?: response.errorResponse?.let {
                mainPresenter.remindReplenishmentCallBack(errorMessage = it.errorMessage)
            }
        }
    }


    override fun requestCalcPrice(activityCode: String?, quantity: Int, skuCode: String,goodsTypeEnum:String, activityType:String?) {
        productViewModel?.calcPrice(
            CalcPriceRequest(activityCode = activityCode, quantity = quantity, skuCode = skuCode, goodsTypeEnum, activityType)
        )?.observeForever { response ->
            response.response?.let {
                mainPresenter.getCalcPrice(response.response?.data?.amount.toString())
            } ?: response.errorResponse?.let {
                mainPresenter.getCalcPrice("")
            }
        }
    }

    override fun requestPerFullGift(
        activityCode: String,
        quantity: Int,
        skuCode: String,
        isCombo: Boolean
    ) {
        if (activityCode.isNotBlank()) {
            val params = MarketActivityGiftRequest(
                activityCode = activityCode,
                productInfoList = arrayListOf(
                    MarketActivityGiftRequest.ProductEntity(
                        amount = quantity,
                        productCode = skuCode,
                        productType = if (isCombo) {
                            MarketActivityGiftRequest.ProductType.MEAL_PACKAGE
                        } else {
                            MarketActivityGiftRequest.ProductType.SKU
                        },
                    )
                ),
            )

            productViewModel?.queryActivityGiftsBuyImmediately(params)?.observeForever {
                val data = it.response?.data
                val specGiftsListEvent = SpecGiftsListEvent(
                    goodsActivityCode = activityCode,
                    skuCodes = data?.selectedSkuCodeList?.toMutableList(),
                    goodsList = data?.gifts?.toMutableList(),
                )
                mainPresenter.getPerFullGifts(specGiftsListEvent)
            }
        }
    }
}