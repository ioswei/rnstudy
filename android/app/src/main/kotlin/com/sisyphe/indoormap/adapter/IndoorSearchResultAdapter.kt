package com.sisyphe.indoormap.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibIndoorAdapterSearchResultBinding
import com.sisyphe.mobile.databinding.LibIndoorAdapterSearchResultFooterBinding
import com.sisyphe.toolkit.pickTo
import javax.inject.Inject

/**
 * 门店地图页搜索结果列表
 */
class IndoorSearchResultAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<GoodsEntity>()

    private var onItemClickListener: (GoodsEntity) -> Unit = {}

    fun setOnItemClickListener(onItemClick: (GoodsEntity) -> Unit) {
        this.onItemClickListener = onItemClick
    }

    private companion object {
        const val ITEM_NORMAL = 0
        const val ITEM_FOOTER = 1
        const val ITEM_EMPTY = 2
    }

    override fun getItemViewType(position: Int): Int {
        return when (arrayList[position].dataType) {
            GoodsEntity.DataType.TYPE_NORMAL -> {
                ITEM_NORMAL
            }

            GoodsEntity.DataType.TYPE_FOOT -> {
                ITEM_FOOTER
            }

            else -> {
                ITEM_EMPTY
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return when (viewType) {
            ITEM_NORMAL -> {
                Holder(LibIndoorAdapterSearchResultBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_FOOTER -> {
                FooterHolder(LibIndoorAdapterSearchResultFooterBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_EMPTY -> {
                EmptyHolder(View(parent.context))
            }

            else -> {
                EmptyHolder(View(parent.context))
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (holder) {
            is Holder -> {
                val bean = arrayList[position] as GoodsEntity
                holder.binding.libIndoorAdapterSearchResultCoverImage.apply {
                    setShowStyleTwo(spuType = bean.spuType)
                    setImageUrl(url = bean.appImgUrl, spuType = null)
                }

                val bookName = if (bean.appShowName == null || bean.appShowName == "") {
                    bean.spuName
                } else {
                    bean.appShowName
                }
                holder.binding.libIndoorAdapterSearchResultBookName.text = String.format("%s", bookName)

                val author = bean.authorAdapter.appendAuthorName()
                val press = bean.pressName

                val splitChar = if (author.isNotEmpty() && press.isNotEmpty()) {
                    "\u0020|\u0020"
                } else {
                    ""
                }
                holder.binding.libIndoorAdapterSearchResultAuthorAndPress.text = String.format("%s%s%s", author, splitChar, press)

                val stationsDTO = bean.stationsDTO
                if (null != stationsDTO) {
                    val zoneName = stationsDTO.zoneName
                    val displayPropsList = bean.stationsDTO?.displayProps
                    val locationSplitChar = if (zoneName.isNotEmpty() && true == displayPropsList?.isNotEmpty()) {
                        "."
                    } else if (("" == zoneName || "null" == zoneName.lowercase()) && true == displayPropsList?.isEmpty()) {
                        "暂无落位信息，请咨询店内工作人员"
                    } else {
                        ""
                    }
                    holder.binding.libIndoorAdapterSearchResultLocation.text = String.format("%s%s%s", zoneName, locationSplitChar, displayPropsList?.pickTo(connectorSymbol = '.') { it } ?: "")
                } else {
                    holder.binding.libIndoorAdapterSearchResultLocation.text = "暂无落位信息，请咨询店内工作人员"
                }

                holder.binding.root.setRepeatClickListener {
                    onItemClickListener(bean)
                }
            }

            is FooterHolder -> {

            }

            else -> {

            }
        }
    }

    inner class Holder(val binding: LibIndoorAdapterSearchResultBinding) : ViewHolder(binding.root)

    inner class FooterHolder(val binding: LibIndoorAdapterSearchResultFooterBinding) : ViewHolder(binding.root)

    inner class EmptyHolder(view: View) : ViewHolder(view)

    fun insert(arrayList: List<GoodsEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    fun append(arrayList: ArrayList<GoodsEntity>, hasNextPage: Boolean) {
        this.arrayList.apply {
            removeIf { GoodsEntity.DataType.TYPE_FOOT == it.dataType }
            addAll(arrayList)
            if (hasNextPage) {
                add(GoodsEntity(dataType = GoodsEntity.DataType.TYPE_FOOT))
            }

            distinctBy { it }
        }
        notifyDataSetChanged()
    }

    fun clear() {
        this.arrayList.clear()
        notifyDataSetChanged()
    }
}