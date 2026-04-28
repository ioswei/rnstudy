package com.sisyphe.framework.adapter

import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.databinding.LibFrameworkHolderNoMoreDataViewBinding

/**
 * 列表到底了-无数据
 */
class NoMoreDataViewHolder(val binding: LibFrameworkHolderNoMoreDataViewBinding) : RecyclerView.ViewHolder(binding.root) {

    fun bindData(data: NoMoreDataBean) {
        binding.libFrameworkHolderNoMoreDataViewContent.apply {
            text = data.content
        }
    }

    data class NoMoreDataBean(
        val content: String = "- 到底了 -"
    )

}