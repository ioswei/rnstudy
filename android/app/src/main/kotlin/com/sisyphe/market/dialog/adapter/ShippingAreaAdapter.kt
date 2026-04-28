package com.sisyphe.market.dialog.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.framework.utils.setDrawableRes
import com.sisyphe.gaea.entity.AreaEntity
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterShippingAreaBinding

class ShippingAreaAdapter: RecyclerView.Adapter<ViewHolder>() {

    private val items = mutableListOf<AreaEntity>()
    private var areaId = ""
    private var clickBlock: ((AreaEntity) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return MyViewHolder(LibMarketAdapterShippingAreaBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libMarketAdapterShippingAreaContent.apply {
                text = item.name
                setTextColor(
                    if (areaId == item.id) {
                        Color.parseColor("#046626")
                    } else {
                        Color.parseColor("#333333")
                    }
                )
                setDrawableRes(
                    rightDrawableRes = if (areaId == item.id) {
                        R.drawable.lib_framework_ic_check_green_selected
                    } else {
                        null
                    }
                )
            }
            holder.binding.root.setRepeatClickListener{
                clickBlock?.invoke(item)
            }
        }
    }

    inner class MyViewHolder(val binding: LibMarketAdapterShippingAreaBinding): ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<AreaEntity>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    fun setSelectAreaId(areaId: String) {
        this.areaId = areaId
    }

    fun setClickBlock(clickBlock: ((AreaEntity) -> Unit)) {
        this.clickBlock = clickBlock
    }
}