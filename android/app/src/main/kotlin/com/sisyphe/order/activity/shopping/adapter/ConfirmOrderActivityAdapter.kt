package com.sisyphe.order.activity.shopping.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.view.SisypheBookCover
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.mobile.R
import javax.inject.Inject

class ConfirmOrderActivityAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var mProductBeans: MutableList<ProductBean> = mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.lib_order_activity_confirm_activity_view, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val mHolder: ViewHolder = holder as ViewHolder
        val productEntity = mProductBeans[position]
        if (productEntity.giftTypeEnum == "COUPON" || productEntity.giftTypeEnum == "GIVE_AWAY" || productEntity.giftTypeEnum == "QUALIFICATION_CODE") {
            mHolder.mIvCoverImage?.setImageUrl(
                url = null,
                localDrawableRes = R.drawable.lib_framework_pld_order_excitation_coupon,
                spuType = 0
            )
            mHolder.mIvCoverImage?.setShowPresale(false)
        } else {
            val spuType = productEntity.spuType
            val imageUrl = productEntity.skus?.get(0)?.imgUrl ?: ""
            mHolder.mIvCoverImage?.apply {
                setImageUrl(
                    url = imageUrl,
                    localDrawableRes = null,
                    spuType = spuType ?: 1
                )
                setShowStyleOne(spuType ?: 1)
            }
            mHolder.mIvCoverImage?.setShowPresale(false)
        }
    }

    override fun getItemCount(): Int {
        return mProductBeans.size
    }

    fun setData(productBeans: MutableList<ProductBean>) {
        if (productBeans.size == 0) {
            return
        }
        mProductBeans = productBeans
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mIvCoverImage: SisypheBookCover? = itemView.findViewById(R.id.lib_order_product_cover)//商品图片
    }
}