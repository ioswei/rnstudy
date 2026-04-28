package com.sisyphe.gauge.selector.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.gaea.viewModel.ProductViewModel
import com.sisyphe.gaea.entity.GoodsActivityEntity


class GaugeSelectorViewModel(application: Application) : ProductViewModel(application) {

    var singleReachGiftActivityList: SnapshotStateList<GoodsActivityEntity> = mutableStateListOf()

    fun updateSingleReachGift(singleReachGiftActivityList: MutableList<GoodsActivityEntity>) {
        this.singleReachGiftActivityList.clear()
        this.singleReachGiftActivityList.addAll(singleReachGiftActivityList)
    }

    /**
     * 购买商品数量
     */
    var quantity: Int = 0

    /**
     * 商品skuCode
     */
    var skuCode: String = ""

    /**
     * 商品是否是组合
     */
    var isCombo: Boolean = false

    /**
     * 活动列表
     */
    val mData = mutableListOf<GoodsActivityEntity>()

    /**
     * 商品类型
     */
    var spuType: Int = 1


    fun refresh(
        data: MutableList<GoodsActivityEntity>,
        quantity: Int = 0,
        skuCode: String = "",
        isCombo: Boolean = false
    ) {
        this.quantity = quantity
        this.skuCode = skuCode
        this.isCombo = isCombo
        mData.apply {
            clear()
            addAll(data)
        }
    }

    var perFullSkuList: ArrayList<String> = arrayListOf()
    fun updateFullSkuList(list: ArrayList<String>) {
        perFullSkuList.clear()
        perFullSkuList.addAll(list)
    }


    var giftsListEvent: SpecGiftsListEvent? = null
    fun setGiftsListSkuCodes(giftsListEvent: SpecGiftsListEvent) {
        this.giftsListEvent = giftsListEvent
    }
}

