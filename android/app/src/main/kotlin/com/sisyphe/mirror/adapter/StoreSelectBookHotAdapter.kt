package com.sisyphe.mirror.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.ShadingKeyResponse
import com.sisyphe.mobile.databinding.LibMirrorAdapterStoreSelectBookHotContentBinding
import com.sisyphe.mobile.databinding.LibMirrorAdapterStoreSelectBookHotTitleBinding
import com.sisyphe.toolkit.roundPx
import javax.inject.Inject

class StoreSelectBookHotAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items = mutableListOf<Any>()

    private var contentItem = mutableListOf<ShadingKeyResponse.SearchShading>()

    private var clickBlock: ((ShadingKeyResponse.SearchShading) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            0 -> {
                TitleViewHolder(LibMirrorAdapterStoreSelectBookHotTitleBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                ContentViewHolder(LibMirrorAdapterStoreSelectBookHotContentBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is TitleViewHolder -> {
                val item: HeadBean = items[position] as HeadBean
                holder.binding.libMirrorAdapterStoreSelectBookHotTitleContent.text = item.content
            }

            is ContentViewHolder -> {
                val item: ShadingKeyResponse.SearchShading = items[position] as ShadingKeyResponse.SearchShading
                holder.binding.libMirrorAdapterStoreSelectBookHotContentView.apply {
                    text = item.shadingKey
                    if (position == 0) {
                        setPadding(0, 0, 0, 0)
                    } else {
                        setPadding(0, 16f.roundPx(), 0, 0)
                    }
                }
                holder.binding.root.setRepeatClickListener {
                    clickBlock?.invoke(item)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        items.apply {
            clear()
            addAll(contentItem)
        }
        return items.size
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is HeadBean -> 0
            else -> 1
        }
    }

    inner class TitleViewHolder(val binding: LibMirrorAdapterStoreSelectBookHotTitleBinding) : RecyclerView.ViewHolder(binding.root)

    inner class ContentViewHolder(val binding: LibMirrorAdapterStoreSelectBookHotContentBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<ShadingKeyResponse.SearchShading>) {
        contentItem.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    fun setClickBlock(clickBlock: ((ShadingKeyResponse.SearchShading) -> Unit)) {
        this.clickBlock = clickBlock
    }

    data class HeadBean(
        var content: String = ""
    )
}