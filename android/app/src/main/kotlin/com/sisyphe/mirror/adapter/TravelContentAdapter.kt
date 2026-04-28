package com.sisyphe.mirror.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.mirror.response.TravelResponse
import com.sisyphe.mobile.databinding.LibMirrorStoreTravelContentItemBinding

class TravelContentAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val arrayList: MutableList<TravelResponse.TravelBean> by lazy { mutableListOf() }
    private var storeCurrentCode: String? = null
    private var clickBlock: ((Int, TravelResponse.TravelBean) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = LibMirrorStoreTravelContentItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        binding.root.layoutParams.width = (screenWidth * 0.952).toInt()
//        binding.root.layoutParams.height = (screenWidth * 0.672f).toInt()
        return TravelContentHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is TravelContentHolder) {
            holder.binding.libMirrorFragmentStoreDetailNewArriveMore.setRepeatClickListener {
                clickBlock?.invoke(position, bean)
            }
            holder.binding.libMirrorLayoutStoreDetailNewArriveItemBookAlpha.sourceName = "镜像店旅行店店铺页"
            holder.binding.libMirrorLayoutStoreDetailNewArriveItemBookBeta.sourceName = "镜像店旅行店店铺页"
            holder.binding.libMirrorLayoutStoreDetailNewArriveItemBookGamma.sourceName = "镜像店旅行店店铺页"

            when (bean.data.size) {
                0 -> {
                    holder.binding.libMirrorShanghaiTravelContent1.visibility = View.GONE
                    holder.binding.libMirrorShanghaiTravelContent2.visibility = View.GONE
                    holder.binding.libMirrorShanghaiTravelContent3.visibility = View.GONE
                }

                1 -> {
                    holder.binding.libMirrorLayoutStoreDetailNewArriveItemBookAlpha.setData(bean.data[0], storeCurrentCode, false)
                    holder.binding.libMirrorShanghaiTravelContent1.visibility = View.VISIBLE
                    holder.binding.libMirrorShanghaiTravelContent2.visibility = View.GONE
                    holder.binding.libMirrorShanghaiTravelContent3.visibility = View.GONE
                }

                2 -> {
                    holder.binding.libMirrorLayoutStoreDetailNewArriveItemBookAlpha.setData(bean.data[0], storeCurrentCode, false)
                    holder.binding.libMirrorLayoutStoreDetailNewArriveItemBookBeta.setData(bean.data[1], storeCurrentCode, false)
                    holder.binding.libMirrorShanghaiTravelContent1.visibility = View.VISIBLE
                    holder.binding.libMirrorShanghaiTravelContent2.visibility = View.VISIBLE
                    holder.binding.libMirrorShanghaiTravelContent3.visibility = View.GONE
                }

                else -> {
                    holder.binding.libMirrorLayoutStoreDetailNewArriveItemBookAlpha.setData(bean.data[0], storeCurrentCode, false)
                    holder.binding.libMirrorLayoutStoreDetailNewArriveItemBookBeta.setData(bean.data[1], storeCurrentCode, false)
                    holder.binding.libMirrorLayoutStoreDetailNewArriveItemBookGamma.setData(bean.data[2], storeCurrentCode, false)
                    holder.binding.libMirrorShanghaiTravelContent1.visibility = View.VISIBLE
                    holder.binding.libMirrorShanghaiTravelContent2.visibility = View.VISIBLE
                    holder.binding.libMirrorShanghaiTravelContent3.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun setNewData(arrayList: List<TravelResponse.TravelBean>, storeCurrentCode: String?) {
        this.arrayList.clear()
        this.storeCurrentCode = storeCurrentCode
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    fun setClickBlock(clickBlock: (Int, TravelResponse.TravelBean) -> Unit) {
        this.clickBlock = clickBlock
    }

    private class TravelContentHolder(var binding: LibMirrorStoreTravelContentItemBinding) : RecyclerView.ViewHolder(binding.root)
}