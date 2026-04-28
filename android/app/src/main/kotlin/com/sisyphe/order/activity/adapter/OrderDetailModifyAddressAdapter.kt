package com.sisyphe.order.activity.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.text.Spanned
import android.text.style.LeadingMarginSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.TitleEntity
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.mobile.tool.PhoneNumUtils
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderAdapterOrderDetailModifyAddressBinding
import com.sisyphe.mobile.databinding.LibOrderAdapterOrderDetailTitleBinding
import com.sisyphe.toolkit.roundPx

class OrderDetailModifyAddressAdapter: RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<Any>()
    private var clickBlock: ((UserAddressListResponseX.DataBean?, ClickType) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == 1) {
            TitleViewHolder(LibOrderAdapterOrderDetailTitleBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        } else {
            MyViewHolder(LibOrderAdapterOrderDetailModifyAddressBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when(holder) {
            is TitleViewHolder -> {
                val item = items[position] as TitleEntity
                holder.binding.root.apply {
                    if (item.hasBackground) {
                        setPadding(12f.roundPx(), 12f.roundPx(), 12f.roundPx(), 0)
                        setBackgroundResource(R.drawable.lib_framework_shape_white_radius_top_4)
                    } else {
                        setBackgroundColor(Color.parseColor("#00FFFFFF"))
                        setPadding(0, 12f.roundPx(), 0, 0)
                    }
                }
                holder.binding.libOrderAdapterOrderDetailTitleContent.apply {
                    text = item.titleStr
                }
            }
            is MyViewHolder -> {
                val item = items[position] as (UserAddressListResponseX.DataBean)
                holder.binding.root.apply {
                    if (item.isEnabled) {
                        setPadding(0, 0, 12f.roundPx(), 0)
                        if ((items.size == position + 1) || ((items.size > position + 1) && getItemViewType(position + 1) == 1)) {
                            setBackgroundResource(R.drawable.lib_framework_shape_white_radius_bottom_4)
                        } else {
                            setBackgroundColor(Color.parseColor("#FFFFFFFF"))
                        }
                    } else {
                        setPadding(0, 0, 0, 0)
                    }
                }
                holder.binding.libOrderAdapterOrderDetailModifyAddressCheck.apply { 
                    isEnabled = item.isEnabled
                    isSelected = item.isSelected
                    visibility = if (item.isEnabled) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                    setRepeatClickListener {
                        if (!isSelected) {
                            setItemSelect(item)
                        }
                    }
                }
                holder.binding.libOrderAdapterOrderDetailModifyAddressEdit.apply {
                    visibility = if (item.isEnabled) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                    setRepeatClickListener {
                        clickBlock?.invoke(item, ClickType.EDIT)
                    }
                }
                holder.binding.libOrderAdapterOrderDetailModifyAddressMask.apply { 
                    visibility = if (item.isEnabled) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                }
                holder.binding.libOrderAdapterOrderDetailModifyAddressName.apply {
                    val areaCodeVal = PhoneNumUtils.switchAreaCode(item.areaCode)
                    val phone = String.format("%s %s****%s", areaCodeVal, item.telephone.substring(0, 3), item.telephone.substring(7, item.telephone.length))
                    text = buildSpannedString {
                        append(item.addressee)
                        append("    ")
                        append(phone)
                    }
                    setTextColor(
                        if (item.isEnabled) {
                            Color.parseColor("#000000")
                        } else {
                            Color.parseColor("#999999")
                        }
                    )
                }
                holder.binding.libOrderAdapterOrderDetailModifyAddressDefault.apply {
                    visibility = if (item.isDefault == 1) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
                holder.binding.libOrderAdapterOrderDetailModifyAddressContent.apply {
                    text = buildSpannedString {
                        if (item.isDefault == 1) {
                            append("", LeadingMarginSpan.Standard(44f.roundPx(), 0), Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
                        }
                        val str = item.provinceName + item.cityName + item.areaName + item.address
                        append(str)
                    }
                }
                holder.binding.libOrderAdapterOrderDetailModifyAddressDivide.apply {
                    visibility = if (position == (itemCount - 1)) {
                        View.INVISIBLE
                    } else {
                        View.VISIBLE
                    }
                }
                holder.binding.root.apply {
                    setRepeatClickListener {
                        holder.binding.libOrderAdapterOrderDetailModifyAddressCheck.performClick()
                    }
                }
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is TitleEntity -> 1
            else -> 2
        }
    }

    inner class MyViewHolder(val binding: LibOrderAdapterOrderDetailModifyAddressBinding): RecyclerView.ViewHolder(binding.root)
    
    inner class TitleViewHolder(val binding: LibOrderAdapterOrderDetailTitleBinding): RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<Any>?) {
        items.apply {
            clear()
            data?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }

    fun setClickBlock(clickBlock: ((UserAddressListResponseX.DataBean?, ClickType) -> Unit)) {
        this.clickBlock = clickBlock
    }

    fun updateAddress(data: UserAddressListResponseX.DataBean) {
        var dataIndex: Int? = null
        items.forEachIndexed { index, any ->
            if (any is UserAddressListResponseX.DataBean && any.addressId == data.addressId) {
                dataIndex = index
            }
        }
        dataIndex?.let {
            items[it] = data
            notifyItemChanged(it)
        }
    }

    /**
     * 设置地址选中状态
     */
    @SuppressLint("NotifyDataSetChanged")
    private fun setItemSelect(data: UserAddressListResponseX.DataBean) {
        var selectItem: UserAddressListResponseX.DataBean? = null
        items.forEach { item ->
            if (item is UserAddressListResponseX.DataBean) {
                if (item.addressId == data.addressId) {
                    item.isSelected = !item.isSelected
                    if (item.isSelected) {
                        selectItem = item
                    }
                } else {
                    item.isSelected = false
                }
            }
        }
        clickBlock?.invoke(selectItem, ClickType.SELECT)
        notifyDataSetChanged()
    }

    enum class ClickType(val describe: String) {
        EDIT("修改地址"),
        SELECT("选中地址"),
    }
}