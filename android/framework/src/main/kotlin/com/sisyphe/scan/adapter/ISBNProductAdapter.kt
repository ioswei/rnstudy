package com.sisyphe.scan.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkDialogScanAdapterItemBinding
import com.sisyphe.framework.databinding.LibFrameworkDialogScanAdapterItemFootBinding
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.jumpShopAroundGoodsDetails
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.GoodsEntity

class ISBNProductAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<Any>()

    private val bodyItems = mutableListOf<GoodsEntity>()
    private var foodItem: FoodBean? = null
    var stationCode: String? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ITEM_TYPE_FOOT -> {
                FootViewHolder(
                    LibFrameworkDialogScanAdapterItemFootBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            else -> {
                BodyViewHolder(
                    LibFrameworkDialogScanAdapterItemBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is FootViewHolder -> {
            }

            is BodyViewHolder -> {
                val item = items[position] as GoodsEntity
                holder.binding.libFrameworkDialogScanAdapterItemGoods.setData(item)
                holder.binding.libFrameworkDialogScanAdapterItemGoods.setBackground(R.drawable.lib_framework_shape_gray_corner)
                holder.binding.libFrameworkDialogScanAdapterItemGoods.apply {
                    showMore()
                    setClickBlock { clickType, goodsEntity ->
                        if (clickType == GoodsListVerticalItemView.ClickType.TYPE_GO_DETAIL) {
                            if (stationCode?.isNotBlank() == true) {
                                jumpShopAroundGoodsDetails(
                                    spuCode = goodsEntity.spuCode,
                                    stationCode = stationCode ?: "",
                                    from = "扫码解书"
                                )
                            } else {
                                // 跳转商品详情
                                jumpGoodsDetails(
                                    spuCode = goodsEntity.spuCode,
                                    sourceFrom = sourceName
                                )
                            }
                        }
                        false
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        items.apply {
            clear()
            addAll(bodyItems)
            foodItem?.let { add(it) }
        }
        return items.size
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is FoodBean -> ITEM_TYPE_FOOT
            else -> ITEM_TYPE_BODY
        }
    }

    inner class BodyViewHolder(val binding: LibFrameworkDialogScanAdapterItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class FootViewHolder(val binding: LibFrameworkDialogScanAdapterItemFootBinding) :
        RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setFoodData(data: FoodBean?) {
        foodItem = data
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setBodyData(data: MutableList<GoodsEntity>, stationCode: String? = null) {
        this.stationCode = stationCode
        bodyItems.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    data class FoodBean(
        var content: String? = null
    )

    companion object {
        const val ITEM_TYPE_BODY = 1
        const val ITEM_TYPE_FOOT = 2
    }
}