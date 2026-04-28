package com.sisyphe.market.activity.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.response.ProductDetailGuaranteeDescResponse
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.roundPx

/**
 * 商品详情保障文案Adapter
 */
class AfterSalesGuaranteeAdapter() :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var arrayList: MutableList<ProductDetailGuaranteeDescResponse.Data> = mutableListOf()


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(
            LayoutInflater.from(parent.context)
                .inflate(
                    R.layout.lib_market_activity_product_detail_guarantee_desc_item,
                    parent,
                    false
                )
        )
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (arrayList.size <= position) {
            return
        }
        if (holder is Holder) {
            val bean = arrayList[position]
            val title = bean.title
            val content = bean.content


            holder.titleView?.apply {
                text = title
                if (position == 0) {
                    (layoutParams as LayoutParams).topMargin = 24.roundPx()
                } else {
                    (layoutParams as LayoutParams).topMargin = 8.roundPx()
                }
            }
            holder.descView?.text = content
        }
    }


    fun setData(list: MutableList<ProductDetailGuaranteeDescResponse.Data>) {
        this.arrayList = list
        notifyDataSetChanged()
    }

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleView: TextView? =
            itemView.findViewById(R.id.lib_market_dialog_after_sale_guarantee_title)
        val descView: TextView? =
            itemView.findViewById(R.id.lib_market_dialog_after_sale_guarantee_desc)
    }
}