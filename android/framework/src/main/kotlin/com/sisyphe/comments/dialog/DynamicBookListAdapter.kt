package com.sisyphe.comments.dialog

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.databinding.LibCommentsItemDynamicBookListBinding
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.toolkit.toast

class DynamicBookListAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<GoodsEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibCommentsItemDynamicBookListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libCommentsItemDynamicBookListContent.apply {
                setBookData(item)
                setClickBlock { goodsEntity ->
                    if (goodsEntity.spuCode.isNotEmpty()) {
                        jumpGoodsDetails(spuCode = goodsEntity.spuCode)
                    } else {
                        context.toast("我们还没有收录这本书")
                    }
                }
            }
        }
    }

    inner class MyViewHolder(val binding: LibCommentsItemDynamicBookListBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<GoodsEntity>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

}