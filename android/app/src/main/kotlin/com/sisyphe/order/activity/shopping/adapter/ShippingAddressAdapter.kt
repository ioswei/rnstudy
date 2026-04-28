package com.sisyphe.order.activity.shopping.adapter

import android.annotation.SuppressLint
import android.text.Spanned
import android.text.style.LeadingMarginSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.mobile.tool.PhoneNumUtils
import com.sisyphe.mobile.databinding.LibOrderAdapterShippingAddressBinding
import com.sisyphe.toolkit.roundPx

class ShippingAddressAdapter: RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<UserAddressListResponseX.DataBean>()

    private var selAddressId = ""

    private var clickBlock: ((Int, UserAddressListResponseX.DataBean) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibOrderAdapterShippingAddressBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if(holder is MyViewHolder) {
            holder.binding.libOrderAdapterShippingAddressCheck.apply {
                isSelected = (selAddressId == item.addressId)
            }
            holder.binding.libOrderAdapterShippingAddressName.apply {
                val areaCodeVal = PhoneNumUtils.switchAreaCode(item.areaCode)
                val phone = String.format("%s %s****%s", areaCodeVal, item.telephone.substring(0, 3), item.telephone.substring(7, item.telephone.length))
                text = buildSpannedString {
                    append(item.addressee)
                    append("    ")
                    append(phone)
                }
            }
            holder.binding.libOrderAdapterShippingAddressDefault.apply {
                visibility = if (item.isDefault == 1) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
            holder.binding.libOrderAdapterShippingAddressContent.apply {
                text = buildSpannedString {
                    if (item.isDefault == 1) {
                        append("", LeadingMarginSpan.Standard(44f.roundPx(), 0), Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
                    }
                    val str = item.provinceName + item.cityName + item.areaName + item.address
                    append(str)
                }
            }
            holder.binding.libOrderAdapterShippingAddressDivide.apply {
                visibility = if (position == (itemCount - 1)) {
                    View.INVISIBLE
                } else {
                    View.VISIBLE
                }
            }
            holder.binding.libOrderAdapterShippingAddressGo.apply {
                setRepeatClickListener {
                    clickBlock?.invoke(0, item)
                }
            }
            holder.binding.root.apply {
                setRepeatClickListener {
                    clickBlock?.invoke(1, item)
                }
            }
        }
    }

    inner class MyViewHolder(val binding: LibOrderAdapterShippingAddressBinding): RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<UserAddressListResponseX.DataBean>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    fun setSelAddressId(addressId: String) {
        this.selAddressId = addressId
    }

    fun setClickBlock(clickBlock: (Int, UserAddressListResponseX.DataBean) -> Unit) {
        this.clickBlock = clickBlock
    }
}