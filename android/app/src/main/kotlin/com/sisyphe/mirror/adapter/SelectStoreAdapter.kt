package com.sisyphe.mirror.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mobile.databinding.LibMirrorAdapterSelectStoreBodyBinding
import com.sisyphe.mobile.databinding.LibMirrorAdapterSelectStoreFootBinding
import com.sisyphe.mobile.databinding.LibMirrorAdapterSelectStoreHeadBinding
import javax.inject.Inject

class SelectStoreAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<Any>()

    private var headItem: HeadBean? = null
    private val bodyItems = mutableListOf<StoreInfoEntity>()
    private var foodItem: FoodBean? = null

    private var clickBlock: (StoreInfoEntity) -> Unit = {}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ITEM_TYPE_HEAD -> {
                HeadViewHolder(LibMirrorAdapterSelectStoreHeadBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_TYPE_FOOT -> {
                FootViewHolder(LibMirrorAdapterSelectStoreFootBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                BodyViewHolder(LibMirrorAdapterSelectStoreBodyBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeadViewHolder -> {
                val item: HeadBean = items[position] as HeadBean
                holder.binding.libMirrorAdapterSelectStoreHeadContent.apply {
                    text = item.content
                }
            }

            is FootViewHolder -> {
                val item: FoodBean = items[position] as FoodBean
                holder.binding.libMirrorAdapterSelectStoreFootContent.apply {
                    text = item.content
                }
            }

            is BodyViewHolder -> {
                val item: StoreInfoEntity = items[position] as StoreInfoEntity
                holder.binding.libMirrorAdapterSelectStoreBodyContent.apply {
                    text = item.showName
                }
                holder.binding.libMirrorAdapterSelectStoreBodyLately.apply {
                    visibility = if (bodyItems.first().stationCode == item.stationCode && item.distance > 0 && headItem?.content != "推荐门店") {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
                holder.binding.libMirrorAdapterSelectStoreBodyDistance.apply {
                    text = if (0f < item.distance && 1.0f > item.distance) {
                        String.format("%.1fm", item.distance * 1000)
                    } else if (1.0f <= item.distance) {
                        String.format("%.1fkm", item.distance)
                    } else {
                        ""
                    }
//                    visibility = if (item.distance > 0 && headItem?.content != "推荐门店") {
//                        View.VISIBLE
//                    } else {
//                        View.GONE
//                    }
                }
                holder.binding.libMirrorAdapterSelectStoreBodyDiv.apply {
                    visibility = if (position == itemCount - 2) {
                        View.INVISIBLE
                    } else {
                        View.VISIBLE
                    }
                }
                holder.binding.root.setRepeatClickListener {
                    clickBlock.invoke(item)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        items.apply {
            clear()
            addAll(bodyItems)
            foodItem?.let { add(it) }
        }
        return items.size
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is HeadBean -> ITEM_TYPE_HEAD
            is FoodBean -> ITEM_TYPE_FOOT
            else -> ITEM_TYPE_BODY
        }
    }

    inner class HeadViewHolder(val binding: LibMirrorAdapterSelectStoreHeadBinding) : RecyclerView.ViewHolder(binding.root)

    inner class BodyViewHolder(val binding: LibMirrorAdapterSelectStoreBodyBinding) : RecyclerView.ViewHolder(binding.root)

    inner class FootViewHolder(val binding: LibMirrorAdapterSelectStoreFootBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setHeadData(data: HeadBean?) {
        headItem = data
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setFoodData(data: FoodBean?) {
        foodItem = data
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setBodyData(data: MutableList<StoreInfoEntity>) {
        bodyItems.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateBodyData(data: MutableList<StoreInfoEntity>) {
        bodyItems.apply {
            addAll(data)
        }
        notifyDataSetChanged()
    }

    fun setClickBlock(clickBlock: ((StoreInfoEntity) -> Unit)) {
        this.clickBlock = clickBlock
    }

    data class HeadBean(
        var content: String? = null
    )

    data class FoodBean(
        var content: String? = null
    )

    companion object {
        const val ITEM_TYPE_HEAD = 0
        const val ITEM_TYPE_BODY = 1
        const val ITEM_TYPE_FOOT = 2
    }
}