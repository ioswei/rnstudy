package com.sisyphe.user.activity.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX
import com.sisyphe.mobile.databinding.LibUserItemReportUserReasonBinding

class ReportUserReasonAdapter(private val clickBlock: ((position: Int, entity: RefundReasonListResponseX.DataBean) -> Unit)? = null) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<RefundReasonListResponseX.DataBean>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibUserItemReportUserReasonBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libUserItemReportUserReasonContent.apply {
                text = item.content
                isSelected = item.isSelect
                setRepeatClickListener {
                    clickBlock?.invoke(position, item)
                    items.forEach {
                        it.isSelect = it.id == item.id
                    }
                    notifyDataSetChanged()
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun insertData(data: MutableList<RefundReasonListResponseX.DataBean>?) {
        items.clear()
        data?.let {
            items.addAll(data)
        }
        notifyDataSetChanged()
    }

    fun addData(data: MutableList<RefundReasonListResponseX.DataBean>?) {
        data?.let {
            items.addAll(data)
        }
        notifyDataSetChanged()
    }

    private class MyViewHolder(val binding: LibUserItemReportUserReasonBinding) : RecyclerView.ViewHolder(binding.root)

}