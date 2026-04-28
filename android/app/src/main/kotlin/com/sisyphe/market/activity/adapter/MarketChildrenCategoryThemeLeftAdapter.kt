package com.sisyphe.market.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.childrens.ThemeCategory2ChildrenCategoryEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityChildrenCategoryLeftItemBinding
import okhttp3.internal.filterList

/**
 * 少儿馆（主题）分类
 */
class MarketChildrenCategoryThemeLeftAdapter(
    private val arrayList: MutableList<ThemeCategory2ChildrenCategoryEntity> = mutableListOf(),
    private val block: (Int, ThemeCategory2ChildrenCategoryEntity) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    var mContext: Context? = null
    private var onScrollByBlock: ((Int) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return MyViewHolder(
            LibMarketActivityChildrenCategoryLeftItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val dataBean = arrayList[position]
        val isTopRightRadius = if (position > 0) {
            arrayList[position - 1].isSelect
        } else {
            false
        }
        val isBottomRightRadius = if (position < arrayList.size - 1) {
            arrayList[position + 1].isSelect
        } else {
            false
        }
        if (holder is MyViewHolder) {
            holder.binding.libMarketActivityChildrenCategoryLeftItemTitle.apply {
                text = dataBean.categoryName
                setTextColor(Color.BLACK)
            }

            if (dataBean.isSelect && !dataBean.isVirtually) {
                //选中item
                holder.itemView.viewTreeObserver.addOnGlobalLayoutListener {
                    val location = IntArray(2)
                    holder.itemView.getLocationInWindow(location)
                    val y = location[1] // view距离 屏幕顶边的距离（即y轴方向）
                    if (y != 0) {
                        onScrollByBlock?.invoke(y)
                    }
                }
                holder.itemView.setBackgroundColor((Color.parseColor("#FAFAFA")))
                holder.binding.libMarketActivityChildrenCategoryLeftItemIndicator.visibility =
                    View.VISIBLE
            } else if (isBottomRightRadius) {
                //选中的上一项item
                holder.itemView.setBackgroundResource(R.drawable.lib_market_shape_children_category_left_orange_bottom_right_radius)
                holder.binding.libMarketActivityChildrenCategoryLeftItemIndicator.visibility =
                    View.INVISIBLE
            } else if (isTopRightRadius) {
                //选中的下一项item
                holder.itemView.setBackgroundResource(R.drawable.lib_market_shape_children_category_left_orange_top_right_radius)
                holder.binding.libMarketActivityChildrenCategoryLeftItemIndicator.visibility =
                    View.INVISIBLE
            } else {
                //默认item
                holder.itemView.setBackgroundColor((Color.parseColor("#FFE8C4")))
                holder.binding.libMarketActivityChildrenCategoryLeftItemIndicator.visibility =
                    View.INVISIBLE
            }

            //虚拟商品只做UI展示（最后一条圆角）处理，其他逻辑请排除
            if (!dataBean.isVirtually) {
                holder.itemView.setOnClickListener {
                    changeStatus(position)

                    block(position, dataBean)
                }
            }
        }
    }

    /**
     * 状态修改
     */
    @SuppressLint("NotifyDataSetChanged")
    private fun changeStatus(position: Int) {
        val sourceEntity = arrayList.find { it.isSelect }
        sourceEntity?.isSelect = false
        arrayList[position].isSelect = true

        notifyDataSetChanged()
    }

    fun updateCategorySelected(categoryCode: String) {
        for (i in 0..arrayList.size) {
            val category = arrayList[i]
            if (category.categoryCode == categoryCode) {
                changeStatus(i)
                break
            }
        }
    }

    fun getDatas(): MutableList<ThemeCategory2ChildrenCategoryEntity> {
        return arrayList.filterList { !this.isVirtually }.toMutableList()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun insertData(arrayList: MutableList<ThemeCategory2ChildrenCategoryEntity>) {
        this.arrayList.also { it.clear() }.addAll(arrayList)
        if (this.arrayList.size > 0) {
            this.arrayList[0].isSelect = true
        }
        this.arrayList.add(ThemeCategory2ChildrenCategoryEntity(isVirtually = true))
        notifyDataSetChanged()
    }

    /**
     * 重置数据
     */
    fun resetData(): ThemeCategory2ChildrenCategoryEntity? {
        if (this.arrayList.size <= 0) {
            return null
        }
        this.arrayList.forEachIndexed { index, themeCategoryEntity ->
            themeCategoryEntity.isSelect = index == 0
        }
        notifyDataSetChanged()
        return this.arrayList[0]
    }

    fun setBlockToScrollBy(scrollByBlock: ((Int) -> Unit)) {
        this.onScrollByBlock = scrollByBlock
    }

    inner class MyViewHolder(val binding: LibMarketActivityChildrenCategoryLeftItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}