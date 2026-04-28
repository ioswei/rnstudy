package com.sisyphe.user.activity.integral.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.IntegralCategoryResponse
import com.sisyphe.toolkit.*
import com.sisyphe.user.activity.integral.bean.*
import com.sisyphe.mobile.databinding.*
import java.util.*
import javax.inject.Inject

/**
 * 我的积分分类列表
 */
class PersonalIntegralCategoryAdapter @Inject constructor() :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    var clickBlock: ((entity: IntegralCategoryResponse.DataBean, position: Int) -> Unit)? = null

    //列表对象
    private var arrayList: MutableList<IntegralCategoryResponse.DataBean> = mutableListOf()
    private var context: Context? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        context = parent.context
//        arrayList.add(ItemCategoryEntity(name = "全部", isSelected = true))

        val itemBinding = LibUserAdapterPersonalIntegralCategoryItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(itemBinding)
    }

    @SuppressLint("Range")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is ViewHolder) {
            holder.binding.libUserAdapterPersonalIntegralCategoryItemTitle.text = bean.categoryName

            if (bean.isSelected) {
                holder.binding.libUserAdapterPersonalIntegralCategoryItemTitle.setTextColor(
                    Color.parseColor(
                        "#000000"
                    )
                )
                holder.binding.libUserAdapterPersonalIntegralCategoryItemTitle.setTypeface(
                    null,
                    Typeface.BOLD
                )
                holder.binding.libUserAdapterPersonalIntegralCategoryItemIndicator.visibility =
                    View.VISIBLE
            } else {
                holder.binding.libUserAdapterPersonalIntegralCategoryItemTitle.setTextColor(
                    Color.parseColor(
                        "#7A7A7A"
                    )
                )
                holder.binding.libUserAdapterPersonalIntegralCategoryItemTitle.setTypeface(
                    null,
                    Typeface.NORMAL
                )
                holder.binding.libUserAdapterPersonalIntegralCategoryItemIndicator.visibility =
                    View.GONE
            }

            holder.itemView.setRepeatClickListener {
                updateSelect(position)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    /**
     * 添加数据
     */
    fun addAllData(beans: MutableList<IntegralCategoryResponse.DataBean>) {
        arrayList.apply {
            clear()
            addAll(beans)
        }

        arrayList.add(0, IntegralCategoryResponse.DataBean(categoryName = "全部", isSelected = true))
        notifyDataSetChanged()
    }

    /**
     * 更新选中
     */
    private fun updateSelect(position: Int) {
        arrayList.forEachIndexed { index, itemCategoryEntity ->
            itemCategoryEntity.isSelected = index == position
            if (index == position) {
                clickBlock?.invoke(itemCategoryEntity, position)
            }
        }
        notifyDataSetChanged()
    }

    inner class ViewHolder(var binding: LibUserAdapterPersonalIntegralCategoryItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}