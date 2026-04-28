package com.sisyphe.order.activity.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineOrderDetailTicketPreviewDiscountBinding
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineOrderDiscountDetailDialogBinding
import javax.inject.Inject

/**
 * 线下订单优惠明细弹窗优惠列表
 *
 * 父页面 @see [com.sisyphe.order.activity.view.dialog.OfflineOrderDiscountDetailDialog]
 */
class OfflineOrderDiscountDetailDialogAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<OfflineOrderDetailResponse.OfflineOrderDetailEntity.PreferentialDetailEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return Holder(LibOrderAdapterOfflineOrderDiscountDetailDialogBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]

            holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewDiscountName.text = String.format("%s", bean.name)
            holder.binding.libOrderAdapterOfflineOrderDetailTicketPreviewDiscountAmount.text = String.format("%.2f", bean.amount)
        }
    }

    fun insert(arrayList: ArrayList<OfflineOrderDetailResponse.OfflineOrderDetailEntity.PreferentialDetailEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    inner class Holder(val binding: LibOrderAdapterOfflineOrderDiscountDetailDialogBinding) : ViewHolder(binding.root)
}