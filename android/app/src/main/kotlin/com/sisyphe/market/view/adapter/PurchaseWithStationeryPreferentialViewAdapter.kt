package com.sisyphe.market.view.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.setDrawableRes
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.framework.event.GiftsListEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterPurchaseWithStationeryPreferentialViewBinding

/**
 * 选择规格-活动列表
 */
class PurchaseWithStationeryPreferentialViewAdapter(private val clickBlock: ((ClickType, Int, GoodsActivityEntity) -> Unit)? = null) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<GoodsActivityEntity>()

    private var context: Context? = null


    fun setContext(context: Context) {
        this.context = context
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(
            LibMarketAdapterPurchaseWithStationeryPreferentialViewBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libMarketAdapterPurchaseWithDialogPreferentialType.text =
                item.activityCategoryName
            holder.binding.libMarketAdapterPurchaseWithDialogPreferentialName.text =
                if (item.conditionActivityType == "EXCHANGE_PURCHASE") {
                    "${item.visibleName}（可在购物车参与换购活动）"
                } else {
                    item.visibleName
                }
            val selectResources = if (item.isCanCheck) {
                when (item.localActivityStatus) {
                    0 -> R.drawable.lib_market_ic_preferential_unselect_red
                    1 -> R.drawable.lib_market_ic_preferential_select_red
                    else -> R.drawable.lib_market_ic_preferential_disabled_red
                }
            } else {
                R.drawable.lib_market_ic_preferential_disabled_red
            }

            if (item.localActivityStatus != 1) {
                item.selectedGoods.clear()
                item.selectedGoodsSkuIdsLocal?.clear()
            }
            if (item.conditionActivityType == "REACH_GIFT" || item.conditionActivityType == "EACH_REACH_GIFT") {
                /* 满赠||每满赠 */
                if (item.localActivityStatus == 1 && item.noStock == false && item.isGetGiftsData) {
                    /* 已选中 */
                    holder.binding.libMarketAdapterPurchaseWithDialogReplace.apply {
                        visibility = View.VISIBLE
                        isEnabled = true
                        setTextColor(Color.parseColor("#C50000"))
                        text = if (item.selectedGoods.isNotEmpty()) {
                            "更换赠品"
                        } else {
                            "领取赠品"
                        }
                        setDrawableRes(
                            rightDrawableRes = R.drawable.lib_framework_ic_go_red,
                            drawablePadding = 4f
                        )
                    }
                } else if (item.isCanJoin == true && item.noStock == true) {
                    /* 未选中&&可参加&&赠品激励库存为0 */
                    holder.binding.libMarketAdapterPurchaseWithDialogReplace.apply {
                        visibility = View.VISIBLE
                        setTextColor(Color.parseColor("#989898"))
                        isEnabled = false
                        text = "赠品已领完"
                        setDrawableRes()
                    }
                } else {
                    /* 未选中 */
                    holder.binding.libMarketAdapterPurchaseWithDialogReplace.visibility = View.GONE
                }
            } else {
                holder.binding.libMarketAdapterPurchaseWithDialogReplace.visibility = View.GONE
            }

            holder.binding.libMarketAdapterPurchaseWithDialogPreferentialSelect.setImageResource(
                selectResources
            )
            holder.binding.root.setRepeatClickListener {
                if (item.conditionActivityType != "EXCHANGE_PURCHASE" && item.isCanJoin == true) {
                    if (item.conditionActivityType == "REACH_GIFT" || item.conditionActivityType == "EACH_REACH_GIFT") {
                        /* 满赠||每满赠 */
                        if (item.noStock == false) {
                            /* 全部赠品库存不为0 */
                            clickPosition(position, true)
                        }
                    } else {
                        clickPosition(position, true)
                    }
                } else {
                    Toast.makeText(context, "暂不满足活动条件", Toast.LENGTH_SHORT).show()
                }
            }
            holder.binding.libMarketAdapterPurchaseWithDialogReplace.setRepeatClickListener {
                if (item.localActivityStatus == 1) {
                    clickBlock?.invoke(ClickType.CLICK_GIFT, position, item)
                }
            }
        }
    }


    /**
     * 设置选中的赠品列表
     */
    fun setGiftsListSkuCodes(giftsListEvent: GiftsListEvent) {

        items.forEach {
            if (it.activityCode == giftsListEvent.goodsActivityCode) {
                it.isGetGiftsData = true
                it.selectedGoodsSkuIdsLocal = giftsListEvent.skuCodes
                it.selectedGoods = giftsListEvent.goodsList as ArrayList<ActivityGiftGoodsEntity>
            } else {
                it.isGetGiftsData = false
                it.selectedGoodsSkuIdsLocal = null
                it.selectedGoods = arrayListOf()
            }
        }
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return items.size
    }

    /**
     * 点击选中
     */
    private fun clickPosition(position: Int? = -1, isClick: Boolean = false) {
        for (i in 0 until items.size) {
            items[i].localActivityStatus = when {
                position == i && items[i].isCanCheck -> {
                    1
                }

                items[i].conditionActivityType == "EXCHANGE_PURCHASE" -> {
                    2
                }

                else -> {
                    items[i].selectedGoodsSkuIdsLocal = null
                    items[i].selectedGoods = arrayListOf()
                    0
                }
            }
        }


        //解决数据不同步问题
        for (i in 0 until items.size) {
            if (position == i && items[i].isCanCheck) {
                /*选中且非换购商品*/
                clickBlock?.invoke(
                    if (isClick) ClickType.CLICK_ITEM else ClickType.CHOICE_ITEM,
                    position,
                    items[i]
                )
            }
        }
        notifyDataSetChanged()
    }

    fun setData(data: MutableList<GoodsActivityEntity>, selPosition: Int? = null) {
        items.apply {
            clear()
            addAll(data)
        }
        val position: Int? = selPosition ?: run {
            // 设置默认第一个选中，过滤第一个时换购的情况
            val mData = items.filter { it.isCanCheck }
            if (mData.isNotEmpty()) {
                items.indexOf(mData[0])
            } else {
                null
            }
        }
        clickPosition(position)
    }

    inner class MyViewHolder(val binding: LibMarketAdapterPurchaseWithStationeryPreferentialViewBinding) :
        RecyclerView.ViewHolder(binding.root)

    enum class ClickType(key: Int, value: String) {
        CLICK_ITEM(0, "点击选中"),
        CHOICE_ITEM(2, "选中"),
        CLICK_GIFT(1, "点击选中赠品")
    }

}