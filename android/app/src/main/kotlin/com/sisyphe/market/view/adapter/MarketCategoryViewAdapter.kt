package com.sisyphe.market.view.adapter

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.mobile.databinding.LibMarketItemMarketCategoryBinding

class MarketCategoryViewAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<MarketCategoryBean>()
    var clickBlock: ((position: Int, entity: MarketCategoryBean) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibMarketItemMarketCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val item = items[position]
            holder.binding.libMarketItemMarketCategoryContent.apply {
                text = item.categoryName
                isSelected = item.isSelect
                typeface = if (item.isSelect) {
                    Typeface.DEFAULT_BOLD
                } else {
                    Typeface.DEFAULT
                }
                setRepeatClickListener {
                    clickBlock?.let {
                        it.invoke(position, item)
                        refreshData(item)
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun insertData(data: MutableList<MarketCategoryBean>?) {
        items.clear()
        if (!data.isNullOrEmpty()) {
            items.addAll(data)
        }
        notifyDataSetChanged()
    }

    private fun refreshData(entity: MarketCategoryBean) {
        items.forEach {
            it.isSelect = entity.categoryCode == it.categoryCode
        }
        notifyDataSetChanged()
    }

    private class MyViewHolder(val binding: LibMarketItemMarketCategoryBinding) : RecyclerView.ViewHolder(binding.root)
}