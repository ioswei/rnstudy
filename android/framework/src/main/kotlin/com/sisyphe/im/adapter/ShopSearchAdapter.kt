package com.sisyphe.im.adapter

import android.content.Context
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibImAdapterShopListItemBinding
import com.sisyphe.gaea.entity.StoreInfoEntity
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class ShopSearchAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<ShopSearchAdapter.ViewHolder>() {

    private var datas = mutableListOf<StoreInfoEntity>()

    private var keyWord = ""

    private var isVisible = false

    var onItemClickListener: OnShopItemClick? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LibImAdapterShopListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = datas[position]
        if (!TextUtils.isEmpty(bean.showName)) {
            holder.binding.libImShopItemAddressTv.text = changeText(bean.showName)
        } else {
            holder.binding.libImShopItemAddressTv.text = ""
        }
        holder.binding.libImShopItemAddressDetail.text = String.format("%s%s%s", bean.cityAddressName, bean.areaAddressName, bean.addressDetail)
        if (bean.showPhone != "") {
            holder.binding.libImShopItemPhoneNumber.text = String.format("%s", bean.showPhone)
            holder.binding.libImShopItemPhoneNumber.visibility = View.VISIBLE
        } else {
            holder.binding.libImShopItemPhoneNumber.visibility = View.GONE
        }

        holder.binding.libImShopItemNavImg.setRepeatClickListener {
            onItemClickListener?.onItemClick(bean)
        }

        if (isVisible) {
            val distance = bean.distance
            if (0 != position && 0f < distance && 1.0f > distance) {
                holder.binding.libImAdapterShopListItemDistance.text = String.format("%.1fm", distance * 1000)
                holder.binding.libImAdapterShopListItemDistance.visibility = View.VISIBLE
            } else if (0 != position && 1.0f <= distance) {
                holder.binding.libImAdapterShopListItemDistance.text = String.format("%.1fkm", distance)
                holder.binding.libImAdapterShopListItemDistance.visibility = View.VISIBLE
            } else {
                holder.binding.libImAdapterShopListItemDistance.visibility = View.GONE
            }
        } else {
            holder.binding.libImAdapterShopListItemDistance.visibility = View.GONE
        }

        holder.binding.libImShopItemNavStr.visibility = if (position == 0) {
            if (isVisible) {
                View.VISIBLE
            } else {
                View.GONE
            }
        } else {
            View.GONE
        }

        holder.itemView.setRepeatClickListener {
            onItemClickListener?.onItemClick(bean)
        }
    }

    override fun getItemCount(): Int {
        return datas.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun setData(list: MutableList<StoreInfoEntity>?, isVisible: Boolean) {
        if (list == null) {
            datas.clear()
        } else {
            datas = list
        }
        this.isVisible = isVisible
        notifyDataSetChanged()
    }

    fun addData(list: MutableList<StoreInfoEntity>?) {
        if (list != null) {
            datas.addAll(list)
            notifyDataSetChanged()
        }
    }

    /**
     * 改变颜色
     */
    private fun changeText(text: String): SpannableString {
        val builder = SpannableString(text)
        val start = text.indexOf(keyWord)
        if (start != -1) {
            builder.setSpan(ForegroundColorSpan(Color.RED), start, start + keyWord.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return builder
    }

    class ViewHolder(val binding: LibImAdapterShopListItemBinding) : RecyclerView.ViewHolder(binding.root) {
        var titleView: TextView = itemView.findViewById(R.id.lib_im_shop_item_address_tv)
        var detailView: TextView = itemView.findViewById(R.id.lib_im_shop_item_address_detail)

        //        var rangeView: TextView = itemView.findViewById(R.id.lib_im_shop_item_range_tv)
        var navBtn: ImageView = itemView.findViewById(R.id.lib_im_shop_item_nav_img)
        var phoneNumber: TextView = itemView.findViewById(R.id.lib_im_shop_item_phone_number)
    }

    interface OnShopItemClick {
        fun onItemClick(shooBean: StoreInfoEntity)
    }
}