package com.sisyphe.order.activity.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.mobile.databinding.LibOrderDialogShoppingCartStockItemBinding
import com.sisyphe.mobile.databinding.LibOrderDialogShoppingCartStockTitleBinding

/**
 * 购物车超库存提示弹窗适配器
 */
class ShoppingCart2StockDialogAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var arrayList: MutableList<Any> = mutableListOf()
    private var mContext: Context? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return if (viewType == 0) {
            TitleViewHolder(LibOrderDialogShoppingCartStockTitleBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        } else {
            MyViewHolder(LibOrderDialogShoppingCartStockItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is TitleViewHolder -> {
                holder.binding.libOrderDialogShoppingCartStockTitle.apply {
                    text = arrayList[position] as String
                }
            }

            is MyViewHolder -> {
                val productBean = arrayList[position] as ProductBean
                val productName = productBean.appShowName
                val productImageUrl = productBean.imgUrl
                val spuType = productBean.spuType

                holder.binding.libOrderDialogShoppingCartStockItemCategory.apply {
                    visibility = if (productBean.aggregateName.isNotEmpty()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                    text = productBean.aggregateName
                }

                holder.binding.libOrderDialogShoppingCartStockItemTitle.text = productName

                //加载商品封面
                val coverImageView = holder.binding.libOrderDialogShoppingCartStockItemCoverImage

                val drawableResource = if (1 == spuType) R.mipmap.lib_framework_pld_book_corner else R.mipmap.lib_framework_pld_product_corner
                coverImageView.loadSrcImage(
                    url = productImageUrl ?: "",
                    placeResource = drawableResource,
                    errorResource = drawableResource,
                    radius = 2
                )

                holder.binding.libOrderDialogShoppingCartStockItemAdvanceSale.apply {
                    visibility = if (productBean.advanceSale == 1) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }

            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun getItemViewType(position: Int): Int {
        return if (arrayList[position] is String) {
            0
        } else {
            1
        }
    }

    fun addAllData(mList: MutableList<Any>) {
        this.arrayList.addAll(mList)
        notifyItemRangeChanged(0, arrayList.size)
    }

    private class MyViewHolder(val binding: LibOrderDialogShoppingCartStockItemBinding) : RecyclerView.ViewHolder(binding.root)

    private class TitleViewHolder(val binding: LibOrderDialogShoppingCartStockTitleBinding) : RecyclerView.ViewHolder(binding.root)

}