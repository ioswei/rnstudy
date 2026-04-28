package com.sisyphe.framework.view.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkAdapterListClassifyViewBinding
import com.sisyphe.gaea.entity.ClassifyEntity

/**
 * 列表顶部分类器
 */
class ListClassifyViewAdapter(val block: ((Int, ClassifyEntity) -> Unit)? = null) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items = mutableListOf<ClassifyEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibFrameworkAdapterListClassifyViewBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val item = items[position]
            holder.binding.libFrameworkAdapterListClassifyViewContent.apply {
                isSelected = item.isClassifySelected ?: false
                text = item.getClassifyName()
                setRepeatClickListener {
                    refreshData(position)
                    block?.invoke(position, item)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun refreshData(position: Int) {
        items.forEach {
            it.isClassifySelected = items.indexOf(it) == position
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<ClassifyEntity>?) {
        items.clear()
        data?.let {
            items.addAll(data)
        }
        notifyDataSetChanged()
    }

    private inner class MyViewHolder(val binding: LibFrameworkAdapterListClassifyViewBinding) : RecyclerView.ViewHolder(binding.root)

}