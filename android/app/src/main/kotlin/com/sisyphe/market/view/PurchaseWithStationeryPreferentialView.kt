package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.framework.event.GiftsListEvent
import com.sisyphe.market.view.adapter.PurchaseWithStationeryPreferentialViewAdapter
import com.sisyphe.mobile.databinding.LibMarketViewPurchaseWithStationeryPreferentialBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert

/**
 * 商品规格选择器中的活动列表
 */
class PurchaseWithStationeryPreferentialView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding = LibMarketViewPurchaseWithStationeryPreferentialBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * params0
     * params1-是否用户自主选择
     */
    private var backBlock: (GoodsActivityEntity?, Boolean) -> Unit = { _, _ -> }

    private var giftsListEvent: GiftsListEvent? = null

    /**
     * 购买商品数量
     */
    private var quantity: Int = 0

    /**
     * 商品skuCode
     */
    private var skuCode: String = ""

    /**
     * 商品是否是组合
     */
    private var isCombo: Boolean = false

    /**
     * 活动列表
     */
    private val mData = mutableListOf<GoodsActivityEntity>()

    private val mAdapter = PurchaseWithStationeryPreferentialViewAdapter { type, _, entity ->
        when (type) {
            PurchaseWithStationeryPreferentialViewAdapter.ClickType.CHOICE_ITEM -> {
                selectPreferential(entity)
            }

            PurchaseWithStationeryPreferentialViewAdapter.ClickType.CLICK_ITEM -> {
                selectPreferential(entity, true)
            }

            PurchaseWithStationeryPreferentialViewAdapter.ClickType.CLICK_GIFT -> {
                ARouter.getInstance()
                    .build(Router.ActivityScope.giftsListActivity)
                    .withString(CommonConstant.BundleKey.GOODS_SKU_CODE, skuCode)
                    .withBoolean(CommonConstant.BundleKey.GOODS_IS_COMBO, isCombo)
                    .withInt(CommonConstant.BundleKey.GOODS_QUANTITY, quantity)
                    .withStringArrayList(CommonConstant.BundleKey.GOODS_CODES, giftsListEvent?.skuCodes?.convert())
                    .withParcelable(CommonConstant.BundleKey.GOODS_ACTIVITY, entity)
                    .navigation()
            }
        }
    }

    // 选择的活动
    private var selActivityEntity: GoodsActivityEntity? = null

    init {
        binding.libMarketViewPurchaseWithStationeryPreferentialList.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
        }
        mAdapter.setContext(context)
    }

    fun refresh(data: MutableList<GoodsActivityEntity>, quantity: Int = 0, skuCode: String = "", isCombo: Boolean = false) {
        this.quantity = quantity
        this.skuCode = skuCode
        this.isCombo = isCombo
        mData.apply {
            clear()
            addAll(data)
        }
    }

    /**
     * 设置选中活动
     */
    fun setSelected(activityCode: String? = null) {
        var selPosition: Int? = null
        mData.forEach {
            if (it.activityCode == (activityCode ?: selActivityEntity?.activityCode) && it.conditionActivityType != "EXCHANGE_PURCHASE" && it.isCanJoin == true) {
                selPosition = mData.indexOf(it)
            }
        }
        if (selPosition == null) {
            selActivityEntity = null
        } else {
            mData.find { entity -> entity.activityCode == selActivityEntity?.activityCode }?.apply {
                selectedGoods = selActivityEntity?.selectedGoods ?: arrayListOf()
                selectedGoodsSkuIdsLocal = selActivityEntity?.selectedGoodsSkuIdsLocal
            }
        }
        mAdapter.setData(mData, selPosition)
        giftsListEvent?.let { mAdapter.setGiftsListSkuCodes(it) }
    }

    /**
     * 选中活动
     * @param isClick 是否用户自主选择
     */
    private fun selectPreferential(entity: GoodsActivityEntity, isClick: Boolean = false) {
        selActivityEntity = entity
        backBlock.invoke(entity, isClick)
    }

    /**
     * 设置回调监听
     */
    fun setBackBlock(backBlock: (GoodsActivityEntity?, Boolean) -> Unit = { _, _ -> }) {
        this.backBlock = backBlock
    }

    /**
     * 设置选中的赠品列表
     */
    fun setGiftsListSkuCodes(giftsListEvent: GiftsListEvent) {
        this.giftsListEvent = giftsListEvent
        mAdapter.setGiftsListSkuCodes(giftsListEvent)
    }

}