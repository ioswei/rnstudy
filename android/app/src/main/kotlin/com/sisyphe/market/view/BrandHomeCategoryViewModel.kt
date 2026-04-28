package com.sisyphe.market.view

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.response.BrandHomeCommonCategoryConfigResponse

class BrandHomeCategoryViewModel : ViewModel() {

    val categoryList = mutableStateListOf<BrandHomeCommonCategoryConfigResponse.BrandHomeCommonCategoryConfigEntity>()

    fun insertCategoryList(categoryList: List<BrandHomeCommonCategoryConfigResponse.BrandHomeCommonCategoryConfigEntity>) {
        this.categoryList.clear()
        this.categoryList.addAll(categoryList)
    }

    fun appendGoodsEntityList(categoryCode: String, goodsEntityList: List<GoodsEntity>) {
        this.categoryList.find { it.categoryCode == categoryCode }?.goodsEntityList?.addAll(goodsEntityList)
    }

    fun removeCategoryFromList(categoryCode: String) {
        this.categoryList.removeIf { it.categoryCode == categoryCode }
    }
}