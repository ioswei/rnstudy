package com.sisyphe.market.dialog.specSelector.model

import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.ProductGroupRequest
import com.sisyphe.gaea.pojo.market.request.PresaleInspectRequest
import com.sisyphe.gaea.pojo.request.GoodsActivitySkuListRequest
import com.sisyphe.gaea.pojo.request.MarketActivityGiftRequest
import com.sisyphe.gaea.pojo.request.QueryPurchaseLimitBySkuRequest
import com.sisyphe.gaea.pojo.request.ShoppingCartControlStatusRequest
import com.sisyphe.gaea.pojo.request.user.ReceiveCouponRequest
import com.sisyphe.market.dialog.specSelector.Contract

/**
 * 商品详情页-立即购买
 */
class ProductDetailPurchaseModel(private val mPresenter: Contract.Presenter) :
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

    override fun requestComboActivityList(comboCode: String, quantity: Int) {
        productViewModel?.querySkuActivityListInfo(
            GoodsActivitySkuListRequest(
                skuCode = comboCode,
                quantity = quantity,
                goodsTypeEnum = "COMBO"

            )
        )?.observeForever { response ->
            response.response?.let {
                mPresenter.setActivityListInfo(data = it.data)
            } ?: response.errorResponse?.let {
                mPresenter.setActivityListInfo(errorResponse = it)
            }
        }
    }

    override fun requestPickUpCoupon(baseCouponCodes: MutableList<String>) {
        orderViewModel?.bastReceiveCoupon(
            ReceiveCouponRequest(baseCouponCodes)
        )?.observeForever { response ->
            response.response?.let {
                mPresenter.setPickUpCouponInfo(data = true)
            } ?: response.errorResponse?.let {
                mPresenter.setPickUpCouponInfo(errorResponse = it)
            }
        }
    }

    override fun requestProductControlStatus(skuCodes: MutableList<String>) {
        shoppingCartViewModel?.queryControlStatus2ShoppingCart(
            ShoppingCartControlStatusRequest(
                goodsSkuList = skuCodes
            )
        )?.observeForever { response ->
            response.response?.let {
                mPresenter.setProductControlStatusInfo(data = true)
            } ?: response.errorResponse?.let {
                mPresenter.setProductControlStatusInfo(errorResponse = it)
            }
        }
    }

    override fun requestPresaleInspect(
        buyCount: Int,
        skuCode: String,
        goodsTypeEnum: String,
        presaleId: String
    ) {
        marketViewModel?.presaleInspect(
            PresaleInspectRequest(
                amount = buyCount,
                skuCode = skuCode,
                goodsTypeEnum = goodsTypeEnum,
                id = presaleId
            )
        )?.observeForever { response ->
            response.response?.let {
                mPresenter.setPresaleInspectInfo(data = true)
            } ?: response.errorResponse?.let {
                mPresenter.setPresaleInspectInfo(errorResponse = it)
            }
        }
    }

    override fun requestComboPurchaseCheck(buyCount: Int, skuCode: String, goodsTypeEnum: String) {
        marketViewModel?.comboPurchaseCheck(
            PresaleInspectRequest(
                amount = buyCount,
                skuCode = skuCode,
                goodsTypeEnum = goodsTypeEnum
            )
        )?.observeForever { response ->
            response.response?.let {
                mPresenter.setComboPurchaseCheckInfo(data = true)
            } ?: response.errorResponse?.let {
                mPresenter.setComboPurchaseCheckInfo(errorResponse = it)
            }
        }
    }

    override fun requestGiftList(
        activityCode: String?,
        cancelAll: Int,
        gifts: MutableList<MarketActivityGiftRequest.GiftEntity>?,
        productInfoList: MutableList<MarketActivityGiftRequest.ProductEntity>?
    ) {
        val params = MarketActivityGiftRequest(
            activityCode = activityCode ?: "",
            productInfoList = productInfoList ?: arrayListOf(),
            gifts = gifts ?: arrayListOf(),
            cancelAll = cancelAll
        )
        productViewModel?.queryActivityGiftsBuyImmediately(
            params
        )?.observeForever { response ->
            response.response?.let {
                mPresenter.setGiftListInfo(data = it.data?.gifts)
            } ?: response.errorResponse?.let {
                mPresenter.setGiftListInfo(errorResponse = it)
            }
        }
    }
}