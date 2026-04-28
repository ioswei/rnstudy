package com.sisyphe.order.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.text.Spanned
import android.text.style.LeadingMarginSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.mobile.databinding.LibOrderActivityApplyAfterSaleMoreProductItemBinding
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.roundPx

class ApplyAfterSaleMoreProductAdapter(
    private val arrayList: MutableList<OrderProductEntity> = mutableListOf(),
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var context: Context? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        context = parent.context
        return Holder(
            LibOrderActivityApplyAfterSaleMoreProductItemBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int = arrayList.size

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val productEntity = arrayList[position]
        if (holder is Holder) {
            val checked = productEntity.isChecked
            val productName = productEntity.appShowName
            val coverImageUrl = productEntity.skuImageUrl
            val skuType = productEntity.skuType
            val count = productEntity.deliverAvailableAfterSaleAmount
            val salePrice = productEntity.originalPrice
            val author = productEntity.authorAdapter.appendAuthorName()
            val publisher = productEntity.publisher
            val skuAttribute: String = productEntity.skuAttribute.replace("|", "  ").trimEnd()


            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCheckbox.tag = position
            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCounter.tag = position
            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemLabel.apply {
                visibility = if (productEntity.replaceGood) {
                    /* 新换购商品 */
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemTitle.apply {
                text = if (productEntity.replaceGood) {
                    /* 新换购商品 */
                    buildSpannedString {
                        append(" ", LeadingMarginSpan.Standard(56f.roundPx(), 0), Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
                        append(productName)
                    }
                } else {
                    /* 其他商品 */
                    productName
                }
                maxLines = if (productEntity.skuType == 3) 1 else 2
            }
            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCoverImage.setShowPresale(
                productEntity.isPresell != 0
            )

            if (skuType == 1 || skuType == 4) {
                holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCoverImage.setImageUrl(
                    coverImageUrl,
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner,
                    skuType
                )
            } else {
                holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCoverImage.apply {
                    setImageUrl(
                        coverImageUrl,
                        com.sisyphe.framework.R.mipmap.lib_framework_pld_product,
                        skuType
                    )
                    setShowStyleTwo(skuType)
                }
            }
            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemItemPrice.text = BigDecimalUtils.formatPrice(salePrice)
            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemItemCount.text = "x${count}"
            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCounter.apply {
                setMax(count)
                setMin(1)
                text(productEntity.quantity)
                setNotify(true)
            }

            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemAuthor.visibility =
                View.GONE
            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemPress.visibility = View.GONE
            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemSelectCategory.visibility =
                View.GONE
            if (skuType == 1 || skuType == 4) {
                //1图书
                holder.binding.libOrderActivityApplyAfterSaleMoreProductItemAuthor.visibility =
                    View.VISIBLE
                holder.binding.libOrderActivityApplyAfterSaleMoreProductItemPress.visibility =
                    View.VISIBLE

                holder.binding.libOrderActivityApplyAfterSaleMoreProductItemAuthor.text = author
                holder.binding.libOrderActivityApplyAfterSaleMoreProductItemPress.text = publisher
            } else if (skuType == 3) {
                // 3文创
                if (skuAttribute == "") {
                    holder.binding.libOrderActivityApplyAfterSaleMoreProductItemSelectCategory.visibility =
                        View.GONE
                } else {
                    holder.binding.libOrderActivityApplyAfterSaleMoreProductItemSelectCategory.visibility =
                        View.VISIBLE
                    holder.binding.libOrderActivityApplyAfterSaleMoreProductItemSelectCategory.text =
                        skuAttribute
                }
            }

            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCheckbox.isChecked =
                checked

            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCheckbox.setOnCheckedChangeListener { _, isChecked ->
                if (holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCheckbox.tag == position) {
                    arrayList[position].isChecked = isChecked
                }
            }
            holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCounter.setOnCounterListener(
                onSub = {
                    if (holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCounter.tag == position) {
                        arrayList[position].quantity = it
                    }
                },
                onAdd = {
                    if (holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCounter.tag == position) {
                        arrayList[position].quantity = it
                    }
                },
                onEdit = {
                    if (holder.binding.libOrderActivityApplyAfterSaleMoreProductItemCounter.tag == position) {
                        arrayList[position].quantity = it
                    }
                }
            )
        }

    }

    /**
     * 获取选中数据
     */
    fun getCheckProducts(): MutableList<OrderProductEntity> {
        return arrayList.filter { it.isChecked }.toMutableList()
    }

    fun putDatas(orderDetailV2DTOList: MutableList<OrderProductEntity>) {
        arrayList.addAll(orderDetailV2DTOList)
        notifyItemRangeChanged(0, arrayList.size)
    }

    inner class Holder(val binding: LibOrderActivityApplyAfterSaleMoreProductItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}