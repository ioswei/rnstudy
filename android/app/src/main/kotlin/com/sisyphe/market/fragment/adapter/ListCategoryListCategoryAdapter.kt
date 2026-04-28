package com.sisyphe.market.fragment.adapter

import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkCategoryParentItemBinding
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.mobile.R
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 榜单分类列表-分类列表
 */
class ListCategoryListCategoryAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val categoryList = mutableListOf<MarketCategoryBean>()

    private var block: (position: Int, entity: MarketCategoryBean) -> Unit = { _, _ -> }

    fun setOnItemClickListener(block: (position: Int, entity: MarketCategoryBean) -> Unit) {
        this.block = block
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibFrameworkCategoryParentItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val item = categoryList[position]

            holder.binding.libFrameworkCategoryParentNaviItemTitle.apply {
                var categoryName = "${item.categoryName}榜"
                if (categoryName.length > 8) {
                    categoryName = categoryName.substring(0, 8)
                }
                if (categoryName.length > 4) {
                    categoryName = "${categoryName.substring(0, 4)}\n${categoryName.substring(4)}"
                }
                text = categoryName
                isSelected = item.isSelect
                setRepeatClickListener {
                    upCategoryView(position)
                }
                if (item.isSelect) {
                    setTextColor(ResourcesCompat.getColor(context.resources, R.color.lib_framework_tag_button_green, null))
                } else {
                    setTextColor(Color.BLACK)
                }
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            }

            if (item.isSelect) {
                holder.binding.libFrameworkCategoryParentNaviItemIndicator.visibility = View.VISIBLE
                holder.itemView.setBackgroundColor((Color.parseColor("#FAFAFA")))
            } else {
                holder.binding.libFrameworkCategoryParentNaviItemIndicator.visibility = View.INVISIBLE
                holder.itemView.setBackgroundColor((Color.WHITE))
            }
            holder.binding.root.isSelected = item.isSelect
        }
    }

    override fun getItemCount(): Int {
        return categoryList.size
    }

    fun insertData(arrayList: MutableList<MarketCategoryBean>?) {
        if (null != arrayList) {
            this.categoryList.also { it.clear() }.addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    fun upCategoryView(position: Int) {
        categoryList.forEach {
            if (position == categoryList.lastIndexOf(it)) {
                block.invoke(position, it)
                it.isSelect = true
            } else {
                it.isSelect = false
            }
        }

        notifyDataSetChanged()
    }

    private class MyViewHolder(val binding: LibFrameworkCategoryParentItemBinding) : RecyclerView.ViewHolder(binding.root)
}