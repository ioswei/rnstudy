package com.sisyphe.market.dialog.specSelector.model

import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.ProductGroupRequest
import com.sisyphe.gaea.pojo.mirror.request.RecordBuyRequest
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.GoodsActivitySkuListRequest
import com.sisyphe.gaea.pojo.request.QueryPurchaseLimitBySkuRequest
import com.sisyphe.market.dialog.specSelector.Contract

/**
 * 商品详情页-加入购物车
 */
class ProductDetailAddCartModel(private val mPresenter: Contract.Presenter) :
    BaseModel(mPresenter) {

    override fun getProductInfoSuccess(goodsEntity: GoodsEntity) {
        mPresenter.setProductInfo(goodsEntity)
    }

    /**
     * 获取活动详情
     */
    override fun requestActivityDetail(activityCode: String?, couponCode: String?) {
        val params = mutableMapOf<String, String>()
        if (!activityCode.isNullOrEmpty()) {
            params["activityCode"] = activityCode
        }
        if (!couponCode.isNullOrEmpty()) {
            params["couponCode"] = couponCode
        }
        productViewModel?.getActivityDetailsInfo(params)?.observeForever { response ->
            response.response?.let {
                mPresenter.setActivityDetailInfo(goodsActivityEntity = it.data)
            } ?: response.errorResponse?.let {
                mPresenter.setActivityDetailInfo(errorResponse = it)
            }
        }
    }

    override fun requestComboList(spuCode: String, skuCode: String) {
        marketViewModel?.getProductGroupList(
            ProductGroupRequest(
                spuCode = spuCode,
                skuCode = skuCode
            )
        )?.observeForever { response ->
            response.response?.let {
                mPresenter.setComboDataInfo(data = it.data)
            } ?: response.errorResponse?.let {
                mPresenter.setComboDataInfo(errorResponse = it)
            }
        }
    }

    override fun requestPresaleDetail(spuCode: String) {
        marketViewModel?.getPresaleGoodsList(spuCode)?.observeForever { response ->
            response.response?.let {
                mPresenter.setPresaleDetailInfo(data = it.data)
            } ?: response.errorResponse?.let {
                mPresenter.setPresaleDetailInfo(errorResponse = it)
            }
        }
    }

    override fun requestPurchaseLimit(skuCode: String, presaleId: String) {
        productViewModel?.queryPurchaseLimitBySku(
            QueryPurchaseLimitBySkuRequest(
                skuCode = skuCode,
                presaleId = presaleId,
            )
        )?.observeForever { response ->
            response.response?.let {
                mPresenter.setPurchaseLimitInfo(data = it.data)
            } ?: response.errorResponse?.let {
                mPresenter.setPurchaseLimitInfo(errorResponse = it)
            }
        }
    }

    override fun requestAddShoppingCart(cartExecuteCommandRequest: CartExecuteCommandRequest) {
        lifecycleOwner?.let { lifecycleOwner ->
            shoppingCartViewModel?.cartExecuteCommand(
                cartExecuteCommandRequest
            )?.observe(lifecycleOwner) { response ->
                response.response?.let {
                    mPresenter.setAddShoppingCartCallBack(
                        data = true,
                        shoppingCardCount = it.data?.productAmount ?: 0
                    )
                } ?: response.errorResponse?.let {
                    mPresenter.setAddShoppingCartCallBack(errorResponse = it)
                }
            }
        }
    }

    override fun requestAddGoodsTypeRecord(quantity: Int, spuCode: String, stationCode: String) {
        mirrorViewModel?.addGoodsTypeRecord(
            RecordBuyRequest(
                quantity = quantity,
                spuCode = spuCode,
                stationCode = stationCode
            )
        )
    }

    override fun requestComboAddShoppingCart(cartExecuteCommandRequest: CartExecuteCommandRequest) {
        lifecycleOwner?.let { lifecycleOwner ->
            shoppingCartViewModel?.cartExecuteCommand(
                cartExecuteCommandRequest
            )?.observe(lifecycleOwner) { response ->
                response.response?.let {
                    mPresenter.setComboAddShoppingCartCallBack(
                        data = true,
                        shoppingCardCount = it.data?.productAmount ?: 0
                    )
                } ?: response.errorResponse?.let {
                    mPresenter.setComboAddShoppingCartCallBack(errorResponse = it)
                }
            }
        }
    }

    override fun requestActivityList(skuCode: String, quantity: Int, filterCoupon: Int) {
        productViewModel?.querySkuActivityListInfo(
            GoodsActivitySkuListRequest(
                skuCode = skuCode,
                quantity = quantity,
                goodsTypeEnum = "SKU"
            )
        )?.observeForever { response ->
            response.response?.let {
                mPresenter.setActivityListInfo(data = it.data)
            } ?: response.errorResponse?.let {
                mPresenter.setActivityListInfo(errorResponse = it)
            }
        }
    }

}