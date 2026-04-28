package com.sisyphe.user.activity.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.CouponView
import com.sisyphe.gaea.pojo.response.CouponResponseX
import com.sisyphe.mobile.databinding.LibUserItemCouponGiveBinding
import javax.inject.Inject

class CouponGiveAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<CouponResponseX.ListBean>()
    private var mBlock: ((Int) -> Unit)? = null
    var selectItem = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibUserItemCouponGiveBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items.getOrNull(position)
        if (holder is MyViewHolder) {
            holder.binding.libUserItemCheck.isSelected = (selectItem == position)
            holder.binding.libUserItemCoupon.apply {
                setFromType(CouponView.FromType.TYPE_GIVE)
                item?.let { setData(it) }
            }
            holder.binding.libUserItemClickView.setRepeatClickListener {
                selectItem = position
                mBlock?.invoke(position)
                notifyDataSetChanged()
            }
        }
    }

    private inner class MyViewHolder(val binding: LibUserItemCouponGiveBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<CouponResponseX.ListBean>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addData(data: MutableList<CouponResponseX.ListBean>) {
        items.apply {
            addAll(data)
        }
        notifyDataSetChanged()
    }

    fun setClickBlock(block: ((Int) -> Unit)) {
        this.mBlock = block
    }

    fun getItemData(index: Int): CouponResponseX.ListBean? {
        return items.getOrNull(index)
    }
}