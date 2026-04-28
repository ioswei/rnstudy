package com.sisyphe.read.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.databinding.LibFrameworkCategoryParentItemBinding
import com.sisyphe.gaea.entity.read.ArticleBooksCategoryInfo
import javax.inject.Inject

/**
 * 文章分类-父分类
 */
class ArticleCategoryTabAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    val arrayList: MutableList<ArticleBooksCategoryInfo> = mutableListOf()

    private var block: (Int, ArticleBooksCategoryInfo) -> Unit = { _, _ -> }

    fun setOnItemClickListener(block: (Int, ArticleBooksCategoryInfo) -> Unit) {
        this.block = block
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibFrameworkCategoryParentItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val dataBean = arrayList[position]
        if (holder is Holder) {
            holder.binding.libFrameworkCategoryParentNaviItemTitle.text = dataBean.categoryName

            val quantity = if (999 < dataBean.updateQuantity) {
                "+999"
            } else {
                "+${dataBean.updateQuantity}"
            }
            if ("+0" == quantity) {
                holder.binding.libFrameworkCategoryParentItemQuantity.visibility = View.GONE
            } else {
                holder.binding.libFrameworkCategoryParentItemQuantity.visibility = View.VISIBLE
            }
            holder.binding.libFrameworkCategoryParentItemQuantity.text = String.format("%s", quantity)


            if (dataBean.isSelected) {
                holder.binding.libFrameworkCategoryParentNaviItemTitle.setTextColor(Color.parseColor("#046626"))
                holder.itemView.setBackgroundColor((Color.parseColor("#FAFAFA")))
                holder.binding.libFrameworkCategoryParentNaviItemIndicator.visibility = View.VISIBLE
            } else {
                holder.binding.libFrameworkCategoryParentNaviItemTitle.setTextColor(Color.BLACK)
                holder.itemView.setBackgroundColor((Color.WHITE))
                holder.binding.libFrameworkCategoryParentNaviItemIndicator.visibility = View.INVISIBLE
            }

            holder.itemView.setOnClickListener {
                changeStatus(position)
                block(position, dataBean)
            }
        }
    }

    private fun changeStatus(position: Int) {
        //获取选中的index
        var lastPosition = 0
        for (i in 0 until arrayList.size) {
            if (arrayList[i].isSelected) {
                lastPosition = i
                arrayList[i].isSelected = false
            }
        }
        arrayList[position].isSelected = true

        notifyItemChanged(lastPosition)
        notifyItemChanged(position)
    }

    fun updateCategorySelected(categoryCode: String) {
        for (i in 0..arrayList.size) {
            val category = arrayList[i]
            if (category.categoryId.toString() == categoryCode) {
                changeStatus(i)
                break
            }
        }
    }

    fun restSelectToChildCategory() {
        arrayList.forEach { parentCategory ->
            val categoryBeans = parentCategory.childNodes
            categoryBeans.forEach { category ->
                val childCategoryBeans = category.childNodes
                childCategoryBeans.forEach { childCategory ->
                    childCategory.isSelected = false
                }
            }
        }
    }

    fun addAllDatas(arrayList: MutableList<ArticleBooksCategoryInfo>) {
        this.arrayList.also { it.clear() }.addAll(arrayList)
        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibFrameworkCategoryParentItemBinding) : RecyclerView.ViewHolder(binding.root)

}