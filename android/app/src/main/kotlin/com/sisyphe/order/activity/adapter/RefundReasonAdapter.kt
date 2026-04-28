package com.sisyphe.order.activity.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.BaseAdapter
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX
import com.sisyphe.mobile.R

/**
 * 退货申请原因
 */
class RefundReasonAdapter(private val items: MutableList<RefundReasonListResponseX.DataBean>?, context: Context) :
    BaseAdapter<RefundReasonListResponseX.DataBean, RefundReasonAdapter.MViewHolder>(items, context) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MViewHolder {
        return MViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.lib_order_item_refund_reason, parent, false))
    }

    override fun getItemCount(): Int {
        return items?.size ?: 0
    }

    override fun onBindViewHolder(holder: MViewHolder, position: Int) {
        if (items != null) {
            holder.tvContent.text = items[position].content
            holder.tvContent.isSelected = items[position].isSelect
            holder.tvContent.setOnClickListener { mViewClickListener?.onClick(position, items[position], holder.tvContent) }
        }
    }

    inner class MViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvContent: TextView = itemView.findViewById(R.id.lib_order_tv_content)
    }
}