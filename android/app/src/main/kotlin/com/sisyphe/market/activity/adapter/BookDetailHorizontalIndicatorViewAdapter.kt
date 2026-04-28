package com.sisyphe.market.activity.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterBookDetailHorizontalIndicatorBinding
import javax.inject.Inject

/**
 * 榜单详情指示器
 */
class BookDetailHorizontalIndicatorViewAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = arrayListOf<BookDetailHorizontalIndicatorEntity>()

    private var onItemClick: (Int, BookDetailHorizontalIndicatorEntity) -> Unit = { _, _ -> }

    private var onRenderListener: (Int, BookDetailHorizontalIndicatorEntity) -> Unit = { _, _ -> }

    fun setOnItemClickListener(onItemClick: (Int, BookDetailHorizontalIndicatorEntity) -> Unit) {
        this.onItemClick = onItemClick
    }

    fun setOnRenderListener(onRenderListener: (Int, BookDetailHorizontalIndicatorEntity) -> Unit) {
        this.onRenderListener = onRenderListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMarketAdapterBookDetailHorizontalIndicatorBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]
            holder.binding.libMarketAdapterBookDetailHorizontalIndicatorTitle.text = String.format("%s", bean.name)

            if (bean.isSelect) {
                holder.binding.libMarketAdapterBookDetailHorizontalIndicatorTitle.apply {
                    setBackgroundResource(R.drawable.lib_market_adapter_book_detail_horizontal_indicator_ic_bg_select)
                    setTextColor(Color.parseColor("#046626"))
                    paint.isFakeBoldText = true
                }
            } else {
                holder.binding.libMarketAdapterBookDetailHorizontalIndicatorTitle.apply {
                    setBackgroundResource(R.drawable.lib_market_adapter_book_detail_horizontal_indicator_ic_bg_unselect)
                    setTextColor(Color.BLACK)
                    paint.isFakeBoldText = false
                }
            }

            holder.binding.root.setRepeatClickListener {
                if (!bean.isSelect) {
                    selectItem(position)
                    onItemClick(position, bean)
                }
            }
        }
    }

    inner class Holder(val binding: LibMarketAdapterBookDetailHorizontalIndicatorBinding) : RecyclerView.ViewHolder(binding.root)

    fun insert(arrayList: ArrayList<BookDetailHorizontalIndicatorEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)

        this.arrayList.forEachIndexed { index, bookDetailHorizontalIndicatorEntity ->
            if (bookDetailHorizontalIndicatorEntity.isSelect) {
                selectItem(index)
                onRenderListener(index, bookDetailHorizontalIndicatorEntity)
            }
        }
    }

    private fun selectItem(position: Int) {
        this.arrayList.filter { it.isSelect }.forEach { it.isSelect = false }

        if (position <= this.arrayList.size - 1) {
            /* 防止数组越界 */
            this.arrayList[position].isSelect = true
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    data class BookDetailHorizontalIndicatorEntity(
        val name: String = "",
        val code: String = "",
        var id: Int = 0,
        val rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType = BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL,
        @Transient
        var isSelect: Boolean = false
    )
}