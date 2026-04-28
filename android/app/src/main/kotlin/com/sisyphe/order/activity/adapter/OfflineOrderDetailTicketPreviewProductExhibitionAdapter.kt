package com.sisyphe.order.activity.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.order.activity.view.adapter.OrderProductExhibitionEntity
import com.sisyphe.mobile.databinding.*
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 线下订单小票预览商品展示列表
 *
 * 父页面 @see [com.sisyphe.order.activity.OfflineOrderDetailTicketPreviewActivity]
 */
class OfflineOrderDetailTicketPreviewProductExhibitionAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<OrderProductExhibitionEntity>()

    override fun getItemViewType(position: Int): Int {
        return arrayList[position].productType.code
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return when (viewType) {
            OrderProductExhibitionEntity.ProductType.GOODS.code -> {
                GoodsHolder(LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGoodsBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
            OrderProductExhibitionEntity.ProductType.ASK_CARD_SINGLE.code -> {
                AskCardSingleHolder(LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAskCardSingleBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
            OrderProductExhibitionEntity.ProductType.ASK_CARD_BATCH.code -> {
                AskCardBatchHolder(LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAskCardBatchBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
            OrderProductExhibitionEntity.ProductType.ADDITIONAL.code -> {
                AdditionalHolder(LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAdditionalBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
            OrderProductExhibitionEntity.ProductType.GIFT.code -> {
                GiftHolder(LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGiftBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
            OrderProductExhibitionEntity.ProductType.TITLE.code -> {
                TitleHolder(LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionTitleBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
            OrderProductExhibitionEntity.ProductType.PICK_UP.code -> {
                GoodsHolder(LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGoodsBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
            else -> {
                EmptyHolder(View(context))
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = arrayList[position]
        when (holder) {
            is GoodsHolder -> {
                val offlineOrderProductEntity = bean.offlineOrderProductEntity

                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGoodsName.text = String.format("%s", offlineOrderProductEntity?.name)
                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGoodsPrice.text = String.format("%.2f", offlineOrderProductEntity?.originalPrice)
                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGoodsNum.text = String.format("%d", offlineOrderProductEntity?.num)

                val discountAmount = offlineOrderProductEntity?.preferentialAmount
                if (0.0 == (discountAmount ?: 0.0)) {
                    holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGoodsDiscountSymbol.text = String.format("- %s", "¥")
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGoodsDiscountSymbol.text = String.format("- %s", "¥")
                }
                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGoodsDiscount.text = String.format("%.2f", discountAmount)

                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGoodsPayableAmount.text = String.format("%.2f", offlineOrderProductEntity?.tradeAmount)
            }
            is AskCardSingleHolder -> {
                val askCardEntity = bean.askCardEntity

                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAskCardSingleCardCode.text = String.format("%s", askCardEntity?.cardCode)
                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAskCardSingleCardType.text = String.format("%s", askCardEntity?.askCardTypeName)
            }
            is AskCardBatchHolder -> {
                val askCardEntity = bean.askCardEntity

                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAskCardBatchCardCode.text = String.format("%s", askCardEntity?.cardCode)
                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAskCardBatchCardType.text = String.format("%s", askCardEntity?.askCardTypeName)
                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAskCardBatchCardPrice.text = String.format("%.2f", askCardEntity?.amount)
                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAskCardBatchCardNum.text = String.format("%d", askCardEntity?.num)
            }
            is AdditionalHolder -> {
                val additionalEntity = bean.additionalEntity

                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAdditionalName.text = String.format("%s", additionalEntity?.name)
                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAdditionalPrice.text = String.format("%.2f", additionalEntity?.originalPrice)
                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAdditionalNum.text = String.format("%d", additionalEntity?.num)

                val discountAmount = additionalEntity?.preferentialAmount
                if (0.0 == (discountAmount ?: 0.0)) {
                    holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAdditionalDiscountSymbol.text = String.format("- %s", "¥")
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAdditionalDiscountSymbol.text = String.format("- %s", "¥")
                }
                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAdditionalDiscount.text = String.format("%.2f", discountAmount)

                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAdditionalPayableAmount.text = String.format("%.2f", additionalEntity?.tradeAmount)
            }
            is GiftHolder -> {
                val giftEntity = bean.giftEntity
                val serialNumber = bean.serialNumber

                if (-1 == serialNumber) {
                    holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGiftSerialNumber.visibility = View.GONE
                } else {
                    with(holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGiftSerialNumber) {
                        text = String.format("%d.", serialNumber + 1)
                        visibility = View.VISIBLE
                    }
                }

                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGiftName.text = String.format("%s", giftEntity?.name)
            }
            is TitleHolder -> {
                val title = bean.title
                holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionTitleName.text = String.format("%s", title)
                with(holder.binding.root) {
                    visibility = if (title.isNotEmpty()) View.VISIBLE else View.GONE
                    layoutParams = (this.layoutParams as RecyclerView.LayoutParams).apply {
                        setPadding(0, 0, 0, 8.roundPx())
                    }
                }

                /* 数据中同时存在储值卡和赠品时需要隐藏分割线 */
                if (
                    (this.arrayList.any { OrderProductExhibitionEntity.ProductType.ASK_CARD_SINGLE == it.productType } || this.arrayList.any { OrderProductExhibitionEntity.ProductType.ASK_CARD_BATCH == it.productType })
                    && this.arrayList.any { OrderProductExhibitionEntity.ProductType.GIFT == it.productType }
                ) {
                    holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionTitleCutLine.visibility = View.GONE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionTitleCutLine.visibility = View.VISIBLE
                }
            }
            is EmptyHolder -> {
                holder.itemView.visibility = View.GONE
            }
        }
    }

    fun insert(arrayList: ArrayList<OrderProductExhibitionEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    /**
     * 商品信息
     */
    inner class GoodsHolder(val binding: LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGoodsBinding) : ViewHolder(binding.root)

    /**
     * 单张储值卡
     */
    inner class AskCardSingleHolder(val binding: LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAskCardSingleBinding) : ViewHolder(binding.root)

    /**
     * 批量储值卡
     */
    inner class AskCardBatchHolder(val binding: LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAskCardBatchBinding) : ViewHolder(binding.root)

    /**
     * 附加商品
     */
    inner class AdditionalHolder(val binding: LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionAdditionalBinding) : ViewHolder(binding.root)

    /**
     * 赠品
     */
    inner class GiftHolder(val binding: LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionGiftBinding) : ViewHolder(binding.root)

    /**
     * 标题
     */
    inner class TitleHolder(val binding: LibOrderAdapterOfflineOrderDetailTicketPreviewProductExhibitionTitleBinding) : ViewHolder(binding.root)

    /**
     * 默认布局
     */
    inner class EmptyHolder(view: View) : ViewHolder(view)
}