package com.sisyphe.mirror.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.CustomGridLayoutManager
import com.sisyphe.framework.widget.GridSpacingItemDecoration
import com.sisyphe.gaea.pojo.mirror.response.MirrorStoreNewResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorAdapterStoreDynamicBinding
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx

class StoreDynamicAdapter(
    private val storeType: String?,
    private val block: (Int, MirrorStoreNewResponse.ListBean) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    var mContext: Context? = null
    private val params: HashMap<Int, StoreDynamicProductAdapter> = HashMap<Int, StoreDynamicProductAdapter>()
    private var arrayList = mutableListOf<MirrorStoreNewResponse.ListBean>()

    var storeCurrentCode: String? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return Holder(LibMirrorAdapterStoreDynamicBinding.inflate(LayoutInflater.from(mContext), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = arrayList[position]
        if (holder is Holder) {
            holder.binding.libMirrorStoreDynamicInnerRecycler.apply {
                if (layoutManager !is CustomGridLayoutManager) {
                    val manager = CustomGridLayoutManager(context, 3)
                    manager.initialPrefetchItemCount = 3
                    manager.setScrollEnabled(false)
                    layoutManager = manager
                }
                if (this.itemDecorationCount < 1) {
                    this.addItemDecoration(
                        GridSpacingItemDecoration(
                            3,
                            8f.roundPx(),
                            8f.roundPx(),
                            false
                        )
                    )
                }
                adapter = getAdapterCache(position, item)
            }
            item.arrivalTime?.let {
                val month = it.split("-")[1]
                val day = it.split("-")[2]
                holder.binding.libMirrorStoreDynamicDay.text = day
                holder.binding.libMirrorStoreDynamicMonth.textSize = 10f
                val lp = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.WRAP_CONTENT, ConstraintLayout.LayoutParams.WRAP_CONTENT).apply {
                    topToTop = R.id.lib_mirror_store_dynamic_tag
                    bottomToBottom = R.id.lib_mirror_store_dynamic_tag
                    leftToLeft = R.id.lib_mirror_store_dynamic_tag
                    rightToRight = R.id.lib_mirror_store_dynamic_tag
                    verticalBias = .0f
                    horizontalBias = .1613f
                    setMargins(0, 4.roundPx(), 0, 0.roundPx())
                }
                holder.binding.libMirrorStoreDynamicMonth.text = when (month) {
                    "01" -> {
                        "一\n月"
                    }

                    "02" -> {
                        "二\n月"
                    }

                    "03" -> {
                        "三\n月"
                    }

                    "04" -> {
                        "四\n月"
                    }

                    "05" -> {
                        "五\n月"
                    }

                    "06" -> {
                        "六\n月"
                    }

                    "07" -> {
                        "七\n月"
                    }

                    "08" -> {
                        "八\n月"
                    }

                    "09" -> {
                        "九\n月"
                    }

                    "10" -> {
                        "十\n月"
                    }

                    "11" -> {
                        with(holder.binding.libMirrorStoreDynamicMonth) {
                            textSize = 7f
                            layoutParams = lp
                        }
                        "十\n一\n月"
                    }

                    "12" -> {
                        with(holder.binding.libMirrorStoreDynamicMonth) {
                            textSize = 7f
                            layoutParams = lp
                        }
                        "十\n二\n月"
                    }

                    else -> ""
                }
            }
            holder.itemView.setRepeatClickListener {
                block(position, item)
            }
            holder.binding.libMirrorFragmentStoreDetailBestSellingMore.setRepeatClickListener {
                block(position, item)
            }
            val resourceNew = if (storeType == Router.ActivityScope.travelStoreHome) {
                R.mipmap.lib_mirror_ic_travel_dynamic_new
            } else {
                R.mipmap.lib_mirror_ic_store_dynamic_new
            }
            val resourceOld = if (storeType == Router.ActivityScope.travelStoreHome) {
                R.mipmap.lib_mirror_ic_travel_dynamic_new2
            } else {
                R.mipmap.lib_mirror_ic_store_dynamic_new2
            }
            if (position == 0) {
                holder.binding.libMirrorStoreDynamicTag.setImageResource(resourceNew)
            } else {
                holder.binding.libMirrorStoreDynamicTag.setImageResource(resourceOld)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun insert(arrayList: MutableList<MirrorStoreNewResponse.ListBean>) {
        this.arrayList.clear()
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    fun addData(arrayList: MutableList<MirrorStoreNewResponse.ListBean>) {
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    private fun getAdapterCache(position: Int, item: MirrorStoreNewResponse.ListBean): StoreDynamicProductAdapter? {
        return if (params[position] != null) {
            params[position]?.notifyData(item.goodsList)
            params[position]
        } else {
            mContext?.let {
                val adapter = StoreDynamicProductAdapter(it, item.goodsList, storeCurrentCode = storeCurrentCode, position)
                params[position] = adapter
                adapter
            }
        }
    }

    inner class Holder(val binding: LibMirrorAdapterStoreDynamicBinding) : RecyclerView.ViewHolder(binding.root)
}