package com.sisyphe.order.activity.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.order.response.ExpressListResponse
import com.sisyphe.mobile.R

class ExpressListAdapter(
    private val arrayList: MutableList<ExpressListResponse.ExpressInfo>,
    private val block: (ExpressListResponse.ExpressInfo) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LayoutInflater.from(parent.context).inflate(R.layout.lib_order_adapter_express_list, parent, false))
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            holder.expressName?.text = bean.companyName

            holder.itemView.setOnClickListener {
                block(bean)
            }
        }
    }

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val expressName = itemView.findViewById<TextView?>(R.id.lib_order_adapter_express_list_name)
    }
}