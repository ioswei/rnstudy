package com.sisyphe.mirror.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.mirror.response.TravelResponse
import com.sisyphe.mobile.databinding.LibMirrorStoreTravelIndicatorItemBinding

class TravelIndicatorAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val arrayList: MutableList<TravelResponse.TravelBean> by lazy { mutableListOf() }
    private var clickBlock: ((Int, TravelResponse.TravelBean, View) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = LibMirrorStoreTravelIndicatorItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TravelIndicatorHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is TravelIndicatorHolder) {
            holder.binding.libMirrorShanghaiTravelIndicatorName.text = bean.topicName
            holder.binding.root.setRepeatClickListener {
                clickBlock?.invoke(position, bean, holder.binding.root)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun setNewData(arrayList: List<TravelResponse.TravelBean>) {
        this.arrayList.clear()
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    fun setClickBlock(clickBlock: (Int, TravelResponse.TravelBean, View) -> Unit) {
        this.clickBlock = clickBlock
    }

    private class TravelIndicatorHolder(var binding: LibMirrorStoreTravelIndicatorItemBinding) : RecyclerView.ViewHolder(binding.root)
}