package com.sisyphe.order.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.mobile.databinding.LibOrderActivityApplyAfterSaleProductBackItemBinding

class ApplyAfterSaleProductBackAdapter(
    private val context: Context,
    private val arrayList: MutableList<OrderProductEntity> = mutableListOf(),
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyHolder(
            LibOrderActivityApplyAfterSaleProductBackItemBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val applyAfterSaleProductEntity = arrayList[position]
        val isNormal = applyAfterSaleProductEntity.gifts == 0
        if (holder is MyHolder) {
            holder.binding.libOrderActivityApplyAfterSaleProductBackType.visibility = View.GONE
            val coverImageUrl = applyAfterSaleProductEntity.skuImageUrl

            val type = applyAfterSaleProductEntity.skuType

            val defaultDrawableRes = when (type) {
                1 -> {
                    R.mipmap.lib_framework_pld_book_corner
                }
                3 -> {
                    R.mipmap.lib_framework_pld_product_corner
                }
                4 -> {
                    R.mipmap.lib_framework_ic_book_default
                }
                else -> {
                    R.mipmap.lib_framework_pld_book_corner
                }
            }

            holder.binding.libOrderActivityApplyAfterSaleProductBackCover.setImageUrl(
                url = coverImageUrl,
                local = null,
                spuType = type,
                from = 0,
                placeDrawableRes = defaultDrawableRes,
                errorDrawableRes = defaultDrawableRes
            )

            if (1 == type || 4 == type) {
                holder.binding.libOrderActivityApplyAfterSaleProductBackProductAuthor.visibility = ConstraintLayout.VISIBLE
                holder.binding.libOrderActivityApplyAfterSaleProductBackProductPublisher.visibility = ConstraintLayout.VISIBLE
            } else if (3 == type) {
                holder.binding.libOrderActivityApplyAfterSaleProductBackProductAuthor.visibility = ConstraintLayout.GONE
                holder.binding.libOrderActivityApplyAfterSaleProductBackProductPublisher.visibility = ConstraintLayout.GONE
            }
            holder.binding.libOrderActivityApplyAfterSaleInformationProductSkuAttribute.visibility = ConstraintLayout.GONE
            if (applyAfterSaleProductEntity.skuAttribute.isNotEmpty()) {
                holder.binding.libOrderActivityApplyAfterSaleInformationProductSkuAttribute.visibility = ConstraintLayout.VISIBLE
                holder.binding.libOrderActivityApplyAfterSaleInformationProductSkuAttribute.text = applyAfterSaleProductEntity.skuAttribute
            }
            if (isNormal) {
                holder.binding.libOrderActivityApplyAfterSaleProductBackPricing.visibility = View.GONE
                holder.binding.libOrderActivityApplyAfterSaleProductBackMoneyNumber.text = String.format("%.2f", applyAfterSaleProductEntity.originalPrice.toFloat())
            } else {
                holder.binding.libOrderActivityApplyAfterSaleProductBackPricing.visibility = View.GONE
                holder.binding.libOrderActivityApplyAfterSaleProductBackMoneySymbol.visibility = View.GONE
                holder.binding.libOrderActivityApplyAfterSaleProductBackMoneyNumber.visibility = View.GONE
                holder.binding.libOrderActivityApplyAfterSaleProductBackProductPublisher.visibility = View.GONE
                holder.binding.libOrderActivityApplyAfterSaleProductBackProductAuthor.visibility = View.GONE
                if (position > 0 && arrayList[position - 1].gifts == 0) {
                    holder.binding.libOrderActivityApplyAfterSaleProductBackType.visibility = View.VISIBLE
                }
            }

            holder.binding.libOrderActivityApplyAfterSaleProductBackProductTitle.text = applyAfterSaleProductEntity.appShowName

            val authorList = applyAfterSaleProductEntity.authorAdapter.appendAuthorName()
            if (authorList.isNotEmpty()) {
                holder.binding.libOrderActivityApplyAfterSaleProductBackProductAuthor.text = String.format("%s", authorList)
            }

            if (1 == applyAfterSaleProductEntity.skuType || 4 == applyAfterSaleProductEntity.skuType) {
                holder.binding.libOrderActivityApplyAfterSaleProductBackProductPublisher.text = applyAfterSaleProductEntity.publisher
            } else if (3 == applyAfterSaleProductEntity.skuType) {
                holder.binding.libOrderActivityApplyAfterSaleProductBackProductPublisher.text = applyAfterSaleProductEntity.skuAttribute
            }

            holder.binding.libOrderActivityApplyAfterSaleProductBackProductCount.text = String.format("x%d", applyAfterSaleProductEntity.afterSaleAmount)
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(arrayList: MutableList<OrderProductEntity>?) {
        if (null != arrayList) {
            this.arrayList.also { it.clear() }.addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addData(arrayList: MutableList<OrderProductEntity>?) {
        if (null != arrayList) {
            this.arrayList.addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    inner class MyHolder(val binding: LibOrderActivityApplyAfterSaleProductBackItemBinding) : RecyclerView.ViewHolder(binding.root)
}