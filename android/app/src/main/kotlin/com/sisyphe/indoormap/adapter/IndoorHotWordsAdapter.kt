package com.sisyphe.indoormap.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibIndoorAdapterHotWordsBinding
import javax.inject.Inject

/**
 * 门店地图页热词列表
 */
class IndoorHotWordsAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<String>()

    private var onClickListener: (String) -> Unit = {}

    private var isWinWillStore: Boolean = false

    fun setOnClickListener(onClick: (String) -> Unit) {
        this.onClickListener = onClick
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return Holder(LibIndoorAdapterHotWordsBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]
            holder.binding.libIndoorAdapterHotWordsItem.text = bean

            holder.binding.root.setRepeatClickListener {
                onClickListener(bean)
            }

            if (isWinWillStore) {
                holder.binding.libIndoorAdapterHotWordsItem.setTextColor(Color.WHITE)
                holder.binding.libIndoorAdapterHotWordsItem.setBackgroundResource(R.drawable.lib_indoor_adapter_hot_words_ic_shape_win_will)
            } else {
                holder.binding.libIndoorAdapterHotWordsItem.setTextColor(Color.parseColor("#7A7A7A"))
                holder.binding.libIndoorAdapterHotWordsItem.setBackgroundResource(R.drawable.lib_indoor_adapter_hot_words_ic_shape)
            }
        }
    }

    inner class Holder(val binding: LibIndoorAdapterHotWordsBinding) : ViewHolder(binding.root)

    fun insert(arrayList: List<String>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemChanged(0, this.arrayList.size)
    }

    fun notifyThemeUpdate(isWinWillStore: Boolean) {
        this.isWinWillStore = isWinWillStore
//        notifyItemChanged(0, this.arrayList.size)

        notifyDataSetChanged()
    }
}