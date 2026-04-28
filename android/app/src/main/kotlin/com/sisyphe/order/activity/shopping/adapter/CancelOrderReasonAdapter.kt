package com.sisyphe.order.activity.shopping.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderDialogAdapterCancelOrderReasonItemBinding

/**
 * 取消订单原因
 */
class CancelOrderReasonAdapter(
    var arrayList: MutableList<RefundReasonListResponseX.DataBean>,
    private val itemClick: ItemOnClickListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibOrderDialogAdapterCancelOrderReasonItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ViewHolder) {
            val item = arrayList[position]
            holder.binding.libOrderDialogAdapterCancelOrderReasonItemName.text = item.content

            if (item.isSelect) {
                holder.binding.libOrderDialogAdapterCancelOrderReasonItemCheck.setBackgroundResource(
                    R.drawable.lib_order_ic_selected_s
                )
            } else {
                holder.binding.libOrderDialogAdapterCancelOrderReasonItemCheck.setBackgroundResource(
                    R.drawable.lib_order_ic_selected_n
                )
            }

            holder.binding.libOrderDialogAdapterCancelOrderReasonItemCheck.setRepeatClickListener {
                arrayList.forEachIndexed { index, dataBean ->
                    dataBean.isSelect = index == position
                }
                itemClick.itemOnClick(item, position)
                notifyDataSetChanged()
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    inner class ViewHolder(val binding: LibOrderDialogAdapterCancelOrderReasonItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface ItemOnClickListener {
        fun itemOnClick(bean: RefundReasonListResponseX.DataBean, position: Int)
    }
}