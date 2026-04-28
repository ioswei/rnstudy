package com.sisyphe.market.dialog.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibMarketAdapterShippingAddressBinding

class ShippingAddressAdapter: RecyclerView.Adapter<ViewHolder>() {

    private val items = mutableListOf<UserAddressListResponseX.DataBean>()
    private var addressId = ""
    private var clickBlock: ((UserAddressListResponseX.DataBean) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return MyViewHolder(LibMarketAdapterShippingAddressBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libMarketAdapterShippingAddressContent.apply {
                text = "${item.provinceName}${item.cityName}${item.areaName}${item.address}"
            }
            holder.binding.libMarketAdapterShippingAddressCheck.apply {
                isSelected = (item.addressId == addressId)
            }
            holder.binding.root.setRepeatClickListener{
                clickBlock?.invoke(item)
            }
        }
    }

    inner class MyViewHolder(val binding: LibMarketAdapterShippingAddressBinding): ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<UserAddressListResponseX.DataBean>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    fun setSelectAddressId(addressId: String) {
        this.addressId = addressId
    }

    fun setClickBlock(clickBlock: ((UserAddressListResponseX.DataBean) -> Unit)) {
        this.clickBlock = clickBlock
    }
}