package com.sisyphe.order.activity.shopping.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.SisypheBookCover
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.mobile.R

class ConfirmOrderProductAdapter(private val isShowPress: Boolean = true, private val block: () -> Unit) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var mProductBeans: MutableList<out Any> = mutableListOf()

    private var isSkus = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.lib_order_activity_confirm_product_view, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val mHolder: ViewHolder = holder as ViewHolder
        mHolder.mIvCoverImage?.setRepeatClickListener {
            block.invoke()
        }
        when (mProductBeans[position]) {
            is ProductBean -> {
                // 购物车购买
                val productEntity = mProductBeans[position] as ProductBean
                var imageUrl = productEntity.imgUrl
                var isAdvanceSale = productEntity.isAdvanceSale
                val spuType = productEntity.spuType
                if (isSkus) {
                    imageUrl = productEntity.skus?.get(0)?.imgUrl ?: ""
                    isAdvanceSale = productEntity.skus?.get(0)?.advanceSale == 1
                }
                mHolder.mIvCoverImage?.apply {
                    setImageUrl(
                        url = imageUrl,
                        localDrawableRes = null,
                        spuType = spuType ?: 1
                    )
                    setShowStyleOne(spuType ?: 1)
                }
                if (isShowPress) {
                    mHolder.mIvCoverImage?.setShowPresale(isAdvanceSale)
                }
            }

            is OrderProductEntity -> {
                val productEntity = mProductBeans[position] as OrderProductEntity
                val imageUrl = productEntity.skuImageUrl
                val type = productEntity.skuType
                if (isShowPress) {
                    mHolder.mIvCoverImage?.setShowPresale(productEntity.isPresell != 0)
                }
                mHolder.mIvCoverImage?.apply {
                    setImageUrl(
                        url = imageUrl,
                        localDrawableRes = null,
                        spuType = type
                    )
                    setShowStyleOne(type)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return mProductBeans.size
    }

    fun setData(productBeans: MutableList<out Any>, isSku: Boolean) {
        if (productBeans.size == 0) {
            return
        }
        isSkus = isSku
        mProductBeans = productBeans
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mIvCoverImage: SisypheBookCover? = itemView.findViewById(R.id.lib_order_product_cover)//商品图片
    }
}