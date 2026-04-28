package com.sisyphe.market.dialog.specSelector.model

import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.request.ProductDetailRequest
import com.sisyphe.market.dialog.specSelector.Contract

/**
 * 新人规格选择
 */
class NewcomerModel(private val mPresenter: Contract.Presenter): BaseModel(mPresenter) {

    override fun getProductInfo(spuCode: String?, stationCode: String?, displayChannel: String?) {
        productViewModel?.selectSku(
            ProductDetailRequest(
                spuCode = spuCode
            )
        )?.observeForever {
            it.response?.let { response ->
                getProductInfoSuccess(response.data)
            }
        }
    }

    override fun getProductInfoSuccess(goodsEntity: GoodsEntity) {
        mPresenter.setProductInfo(goodsEntity)
    }
}