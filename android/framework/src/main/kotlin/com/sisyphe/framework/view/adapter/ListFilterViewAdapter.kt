package com.sisyphe.framework.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkAdapterListFilterViewBinding
import com.sisyphe.framework.view.ListFilterView

/**
 * 列表顶部筛选器
 */
class ListFilterViewAdapter(val clickBlock: ((Int, ListFilterView.FilterEntity) -> Unit)? = null) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private lateinit var mContext: Context
    private lateinit var mParent: ViewGroup
    private val items = mutableListOf<ListFilterView.FilterEntity>()

    // 主题文字样式 0：黑色问题 1：白色文字
    var themeStyle = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        mParent = parent
        val binding = LibFrameworkAdapterListFilterViewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.root.layoutParams.width = mParent.measuredWidth / itemCount
            holder.binding.libFrameworkAdapterListFilterViewContent.apply {
                isSelected = item.isSelect ?: false
                text = item.name
                if (themeStyle == 0) {
                    if (item.isSelect == true) {
                        setTextColor(ResourcesCompat.getColor(resources, R.color.lib_framework_orange, null))
                    } else {
                        setTextColor(ResourcesCompat.getColor(resources, R.color.lib_framework_gray, null))
                    }
                } else {
                    if (item.isSelect == true) {
                        setTextColor(ResourcesCompat.getColor(resources, R.color.lib_framework_orange, null))
                    } else {
                        setTextColor(ResourcesCompat.getColor(resources, R.color.lib_framework_white, null))
                    }
                }
            }
            val drawable = item.drawableRes?.let { ResourcesCompat.getDrawable(mContext.resources, it, null) }
            drawable?.let {
                it.setBounds(0, 0, it.minimumWidth, it.minimumHeight)
                holder.binding.libFrameworkAdapterListFilterViewContent.setCompoundDrawables(null, null, it, null)
            }
            holder.binding.root.setRepeatClickListener {
                clickPosition(position)
                clickBlock?.invoke(position, item)
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun setData(data: MutableList<ListFilterView.FilterEntity>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    private fun clickPosition(position: Int) {
        for (i in 0 until itemCount) {
            val item = items[i]
            if (item.isSelectChange == true) {
                if (position == i) {
                    if (item.isSelect == true) {
                        item.isAscend = item.isAscend != true
                    } else {
                        item.apply {
                            isSelect = true
                            isAscend = true
                        }
                    }
                } else {
                    item.apply {
                        isSelect = false
                        isAscend = true
                    }
                }
            }
        }
        notifyDataSetChanged()
    }

    inner class MyViewHolder(val binding: LibFrameworkAdapterListFilterViewBinding) : RecyclerView.ViewHolder(binding.root)
}