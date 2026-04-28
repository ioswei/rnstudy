package com.sisyphe.mirror.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillCategoryParentItemBinding

/**
 * 镜像店-一级分类
 */
@Deprecated("请勿使用，当前方案镜像店与问闻书店共用")
class WinWillCategoryToFirstAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    val entities = mutableListOf<GoodsClassifyEntity>()
    private var clickBlock: ((GoodsClassifyEntity, Int) -> Unit)? = null
    private var selectBlock: ((GoodsClassifyEntity, Int) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = LibMirrorActivityWinWillCategoryParentItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val dataBean = entities[position]
        if (holder is MyViewHolder) {
            holder.binding.libMirrorActivityWinWillCategoryParentItemNaviTitle.apply {
                var categoryName = dataBean.categoryName
                if (categoryName?.length ?: 0 > 5) {
                    val sb = StringBuilder(categoryName)
                    sb.insert(5, "\n")
                    categoryName = sb.toString()
                }
                text = categoryName
                if (dataBean.isSelected) {
                    setTextColor(Color.parseColor("#DFA450"))
                    holder.itemView.setBackgroundColor(Color.parseColor("#FAFAFA"))
                    holder.binding.libMirrorActivityWinWillCategoryParentItemNaviIndicator.visibility = View.VISIBLE
                } else {
                    setTextColor(Color.BLACK)
                    holder.itemView.setBackgroundColor(Color.WHITE)
                    holder.binding.libMirrorActivityWinWillCategoryParentItemNaviIndicator.visibility = View.GONE
                }
                isSelected = dataBean.isSelected
                if (dataBean.isSelected) {
                    selectBlock?.invoke(dataBean, position)
                }
            }

            holder.binding.root.apply {
                isSelected = dataBean.isSelected
                setRepeatClickListener {
                    clickBlock?.invoke(dataBean, position)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return entities.size
    }

    fun getDatas(): MutableList<GoodsClassifyEntity> {
        return entities
    }

    private class MyViewHolder(var binding: LibMirrorActivityWinWillCategoryParentItemBinding) : RecyclerView.ViewHolder(binding.root)

    fun setClickBlock(clickBlock: ((GoodsClassifyEntity, Int) -> Unit)) {
        this.clickBlock = clickBlock
    }

    fun setSelectBlock(selectBlock: ((GoodsClassifyEntity, Int) -> Unit)) {
        this.selectBlock = selectBlock
    }
}