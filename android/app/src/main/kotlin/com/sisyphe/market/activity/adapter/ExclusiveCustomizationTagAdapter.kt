package com.sisyphe.market.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
//import com.sisyphe.gaea.pojo.response.FilterEntity
import com.sisyphe.gaea.pojo.response.FilterItemsInfos
import com.sisyphe.mobile.databinding.LibMarketAdapterItemExclusiveCustomizationTagBinding

/**
 * 独家定制-筛选标签-adapter
 */
class ExclusiveCustomizationTagAdapter(context: Context,private val blockFilter: (FilterItemsInfos) -> Unit) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val mDatas = arrayListOf<FilterItemsInfos>()

    /**
     * 选中的pos
     */
    private var selPos = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketAdapterItemExclusiveCustomizationTagBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val item = mDatas[position]
        if (holder is ViewHolder) {
            holder.binding.root.isSelected = selPos == position
            //标签显示
            item.run {
                holder.binding.libMarketAdapterExclusiveTagContent.text = tagName//desc
            }

            holder.binding.root.setRepeatClickListener {
                blockFilter.invoke(item)
                selPos = position
                notifyDataSetChanged()
            }
        }
    }

    override fun getItemCount() = mDatas.size


    inner class ViewHolder(val binding: LibMarketAdapterItemExclusiveCustomizationTagBinding) :
        RecyclerView.ViewHolder(binding.root)


    /**
     * 设置数据
     */
    fun setData(datas:MutableList<FilterItemsInfos>){
        mDatas.clear()
        mDatas.addAll(datas)
        notifyDataSetChanged()
    }

}