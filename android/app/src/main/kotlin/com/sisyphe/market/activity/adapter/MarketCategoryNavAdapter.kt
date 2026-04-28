package com.sisyphe.market.activity.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.databinding.LibFrameworkCategoryParentItemBinding
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.mobile.R

class MarketCategoryNavAdapter(
    private val arrayList: MutableList<MarketCategoryBean> = mutableListOf(),
    private val block: (Int, MarketCategoryBean) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    var mContext: Context? = null
    private var onScrollByBlock: ((Int) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return MyViewHolder(
            LibFrameworkCategoryParentItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val dataBean = arrayList[position]
        if (holder is MyViewHolder) {
            holder.binding.libFrameworkCategoryParentNaviItemTitle.apply {
                text = dataBean.categoryName
                if (dataBean.isSelect) {
                    mContext?.resources?.getColor(R.color.lib_framework_tag_button_green)?.let {
                        setTextColor(
                            it
                        )
                    }
                } else {
                    setTextColor(Color.BLACK)
                }
            }

            if (dataBean.isSelect) {
                holder.itemView.viewTreeObserver.addOnGlobalLayoutListener {
                    val location = IntArray(2)
                    //holder.itemView.getLocationOnScreen(location)
                    holder.itemView.getLocationInWindow(location)
                    val y = location[1] // view距离 屏幕顶边的距离（即y轴方向）
                    if (y != 0) {
                        onScrollByBlock?.invoke(y)
                    }
                }
                holder.itemView.setBackgroundColor((Color.parseColor("#FAFAFA")))
                holder.binding.libFrameworkCategoryParentNaviItemIndicator.visibility = View.VISIBLE
            } else {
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
        val sourceEntity = arrayList.find { it.isSelect }
        val oldPosition = arrayList.indexOf(sourceEntity)
        sourceEntity?.isSelect = false
        arrayList[position].isSelect = true

        notifyItemChanged(oldPosition)
        notifyItemChanged(position)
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

    fun getDatas(): MutableList<MarketCategoryBean> {
        return arrayList
    }

    fun insertData(arrayList: MutableList<MarketCategoryBean>) {
        this.arrayList.also { it.clear() }.addAll(arrayList)
        notifyDataSetChanged()
    }

    fun setBlockToScrollBy(scrollByBlock: ((Int) -> Unit)) {
        this.onScrollByBlock = scrollByBlock
    }

    inner class MyViewHolder(val binding: LibFrameworkCategoryParentItemBinding) : RecyclerView.ViewHolder(binding.root)

}