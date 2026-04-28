package com.sisyphe.order.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.mobile.databinding.LibOrderActivityApplyAfterSaleProductItemBinding

class ApplyAfterSaleProductAdapter(
    private val context: Context,
    private val arrayList: MutableList<OrderProductEntity> = mutableListOf(),
    private var commitCountNum: Int = -1,
    private var isClick: Boolean = false
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {


    fun setEnableClick(isClick: Boolean) {
        this.isClick = isClick
    }

    var sourceName: String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyHolder(
            LibOrderActivityApplyAfterSaleProductItemBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val applyAfterSaleProductEntity = arrayList[position]
        val isNormal = applyAfterSaleProductEntity.gifts == 0
        if (holder is MyHolder) {
            holder.binding.libOrderActivityApplyAfterSaleInformationType.visibility = View.GONE
            if (position == 0) {
                holder.binding.libOrderActivityApplyAfterSaleInformationLine.visibility = View.GONE
            } else {
                holder.binding.libOrderActivityApplyAfterSaleInformationLine.visibility =
                    View.VISIBLE
            }
            holder.binding.libOrderActivityApplyAfterSaleInformationProductSkuAttribute.visibility = View.GONE
            if (1 == applyAfterSaleProductEntity.skuType || 4 == applyAfterSaleProductEntity.skuType) {
                holder.binding.libOrderActivityApplyAfterSaleInformationProductAuthor.visibility = View.VISIBLE
                holder.binding.libOrderActivityApplyAfterSaleInformationProductPublisher.visibility = View.VISIBLE
                holder.binding.libOrderActivityApplyAfterSaleInformationProductPublisher.text = applyAfterSaleProductEntity.publisher
            } else if (3 == applyAfterSaleProductEntity.skuType) {
                holder.binding.libOrderActivityApplyAfterSaleInformationProductAuthor.visibility = ConstraintLayout.GONE
                holder.binding.libOrderActivityApplyAfterSaleInformationProductPublisher.visibility = ConstraintLayout.GONE
            }
            if (applyAfterSaleProductEntity.skuAttribute.isNotEmpty()) {
                holder.binding.libOrderActivityApplyAfterSaleInformationProductSkuAttribute.apply {
                    visibility = View.VISIBLE
                    text = applyAfterSaleProductEntity.skuAttribute
                }
            }

            if (isNormal) {
//                holder.binding.libOrderActivityApplyAfterSaleInformationPricing.visibility =
//                    View.GONE
                /**
                 * ver:1.10.0调整内容
                 * 调整内容1：
                 * 不再显示商品优惠后价格，仅显示商品原价(定价)
                 * 涉及所有状态下的售后详情页
                 */
                holder.binding.libOrderActivityApplyAfterSaleInformationMoneyNumber.text =
                    String.format("%.2f", applyAfterSaleProductEntity.originalPrice.toFloat())//applyAfterSaleProductEntity.price.toFloat()

                val countNum = if (commitCountNum == -1) {
                    applyAfterSaleProductEntity.afterSaleAmount//deliverAmount
                } else {
                    commitCountNum
                }
                holder.binding.libOrderActivityApplyAfterSaleInformationProductCount.text =
                    String.format("x%d", countNum)
            } else {
//                holder.binding.libOrderActivityApplyAfterSaleInformationPricing.visibility = View.GONE
                holder.binding.libOrderActivityApplyAfterSaleInformationMoneySymbol.visibility = View.GONE
                holder.binding.libOrderActivityApplyAfterSaleInformationMoneyNumber.visibility = View.GONE
                holder.binding.libOrderActivityApplyAfterSaleInformationProductPublisher.visibility = View.GONE
                holder.binding.libOrderActivityApplyAfterSaleInformationProductAuthor.visibility = View.GONE
                if (position > 0 && arrayList[position - 1].gifts == 0) {
                    // 当前位置不是第一个item && 上一个商品是正常商品 -> 显示赠品标题
                    holder.binding.libOrderActivityApplyAfterSaleInformationType.visibility = View.VISIBLE
                }
                holder.binding.libOrderActivityApplyAfterSaleInformationLine.visibility = View.GONE
                holder.binding.libOrderActivityApplyAfterSaleInformationProductCount.text =
                    String.format("x%d", applyAfterSaleProductEntity.afterSaleAmount)
            }

            holder.binding.libOrderActivityApplyAfterSaleInformationCover.apply {
                setImageUrl(
                    url = applyAfterSaleProductEntity.skuImageUrl,
                    spuType = applyAfterSaleProductEntity.skuType,
                    localDrawableRes = null,
                )
                setShowStyleTwo(applyAfterSaleProductEntity.skuType)
            }

            holder.binding.libOrderActivityApplyAfterSaleInformationProductTitle.apply {
                text = applyAfterSaleProductEntity.appShowName
                maxLines = if (applyAfterSaleProductEntity.skuType == 3) 1 else {
                    if (holder.binding.libOrderActivityApplyAfterSaleInformationProductSkuAttribute.visibility == View.VISIBLE && (applyAfterSaleProductEntity.skuType == 1 || applyAfterSaleProductEntity.skuType == 4)) 1 else 2
                }
            }

            val authorList = applyAfterSaleProductEntity.authorAdapter.appendAuthorName()
            if (authorList.isNotEmpty()) {
                holder.binding.libOrderActivityApplyAfterSaleInformationProductAuthor.text =
                    String.format("%s", authorList)
            }

            if (isClick) {
                holder.itemView.setRepeatClickListener {
                    jumpGoodsDetails(
                        spuCode = applyAfterSaleProductEntity.spuCode,
                        skuCode = applyAfterSaleProductEntity.skuCode,
                        sourceFrom = sourceName,
                        isGift = 1 == applyAfterSaleProductEntity.openSearch
                    )
                }
            }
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

    fun setCommitCountNum(count: Int) {
        this.commitCountNum = count
    }

    fun getData(): MutableList<OrderProductEntity> {
        return this.arrayList
    }

    inner class MyHolder(val binding: LibOrderActivityApplyAfterSaleProductItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}