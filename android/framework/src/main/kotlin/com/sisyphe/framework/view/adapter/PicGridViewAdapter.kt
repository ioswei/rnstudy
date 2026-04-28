package com.sisyphe.framework.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.databinding.LibFrameworkAdapterPicGridViewBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.PicEntity

class PicGridViewAdapter(
    private val context: Context,
    val arrayList: MutableList<PicEntity> = mutableListOf(),
    private val block: () -> Unit = {}
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibFrameworkAdapterPicGridViewBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            holder.binding.libFrameworkAdapterPicGridViewImage.loadSrcImage(bean.picUrl)
            if (bean.isNotice) {
                holder.binding.libFrameworkAdapterPicGridViewHint.visibility = View.VISIBLE
                holder.binding.libFrameworkAdapterPicGridViewCancelButton.visibility = View.GONE

                holder.binding.libFrameworkAdapterPicGridViewImage.setOnClickListener {
                    block.invoke()
                }
                holder.binding.libFrameworkAdapterPicGridViewCancelButton.setOnClickListener(null)
            } else {
                holder.binding.libFrameworkAdapterPicGridViewHint.visibility = View.GONE
                holder.binding.libFrameworkAdapterPicGridViewCancelButton.visibility = View.VISIBLE

                holder.binding.libFrameworkAdapterPicGridViewImage.setOnClickListener(null)
                holder.binding.libFrameworkAdapterPicGridViewCancelButton.setOnClickListener {
                    removeData(position)
                }
            }
        }
    }

    private fun removeData(position: Int) {
        this.arrayList.removeAt(position)
        if (this.arrayList.none { it.isNotice }) {
            this.arrayList.add(PicEntity("", true))
        }
        notifyDataSetChanged()
    }

    fun insertData(picEntity: PicEntity) {
        if (this.arrayList.isNotEmpty()) {
            this.arrayList.add(this.arrayList.size - 1, picEntity)
            if (this.arrayList.size > 6) {
                this.arrayList.removeAt(6)
            }
        } else {
            this.arrayList.add(picEntity)
        }
        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibFrameworkAdapterPicGridViewBinding) : RecyclerView.ViewHolder(binding.root)

}