package com.sisyphe.market.dialog.specSelector.model

import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.market.dialog.specSelector.Contract

/**
 * 商品详情页-切换规格
 */
class ProductDetailChoiceModel(private val mPresenter: Contract.Presenter) : BaseModel(mPresenter) {

    override fun getProductInfoSuccess(goodsEntity: GoodsEntity) {
        mPresenter.setProductInfo(goodsEntity)
    }
}