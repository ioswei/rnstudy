package com.sisyphe.order.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderAdapterAfterSaleOrderDetailPicBinding

/**
 * 售后详情图片
 */
class AfterSaleOrderDetailPicAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<String>()
    private var mContext: Context? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return MyViewHolder(LibOrderAdapterAfterSaleOrderDetailPicBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            mContext?.resources?.let { ResourcesCompat.getDrawable(it, R.mipmap.lib_framework_pld_book_corner, null) }?.let {
                holder.binding.libOrderAdapterAfterSaleOrderDetailPicContent.loadSrcImage(
                    url = item,
                    placeDrawable = it,
                    errorDrawable = it,
                    radius = 2
                )
            }
        }
    }

    inner class MyViewHolder(val binding: LibOrderAdapterAfterSaleOrderDetailPicBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<String>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }
}