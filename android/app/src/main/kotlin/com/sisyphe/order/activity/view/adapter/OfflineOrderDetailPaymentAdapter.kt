package com.sisyphe.order.activity.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineOrderDetailDiscountDetailBinding
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 线下订单支付方式列表
 *
 * 父页面 @see [com.sisyphe.order.activity.view.OfflineOrderDetailDailyAccountView]
 */
class OfflineOrderDetailPaymentAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = arrayListOf<OfflineOrderDetailResponse.PayInfoEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibOrderAdapterOfflineOrderDetailDiscountDetailBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]
            holder.binding.libOrderAdapterOfflineOrderDetailDiscountDetailName.text = String.format("%s", bean.name)
            holder.binding.libOrderAdapterOfflineOrderDetailDiscountDetailSubName.text = String.format("%s", bean.cardCode)
            holder.binding.libOrderAdapterOfflineOrderDetailDiscountDetailAmount.text = String.format("%.2f", bean.amount)
        }
    }

    fun insert(arrayList: ArrayList<OfflineOrderDetailResponse.PayInfoEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    inner class Holder(val binding: LibOrderAdapterOfflineOrderDetailDiscountDetailBinding) : RecyclerView.ViewHolder(binding.root)
}