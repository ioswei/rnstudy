package com.sisyphe.mirror.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityCategoryParentItemBinding
import com.sisyphe.toolkit.Router

/**
 * 镜像店-一级分类
 */
class AllCategoryFirstLevelAdapter(val sourceFrom: String? = Router.ActivityScope.mirrorStoreHome) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var mContext: Context? = null
    val entities = mutableListOf<GoodsClassifyEntity>()
    private var clickBlock: ((GoodsClassifyEntity, Int) -> Unit)? = null
    private var selectBlock: ((GoodsClassifyEntity, Int) -> Unit)? = null
    private var onScrollByBlock: ((Int) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        val binding = LibMirrorActivityCategoryParentItemBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val dataBean = entities[position]
            if (dataBean.isSelected) {
                holder.itemView.viewTreeObserver.addOnGlobalLayoutListener {
                    val location = IntArray(2)
                    holder.itemView.getLocationInWindow(location)
                    val y = location[1] // view距离 屏幕顶边的距离（即y轴方向）
                    if (y != 0) {
                        onScrollByBlock?.invoke(y)
                    }
                }
            }

            holder.binding.libMirrorActivityCategoryParentItemNaviTitle.apply {
                var categoryName = dataBean.categoryName
                if (categoryName?.length ?: 0 > 5) {
                    val sb = StringBuilder(categoryName)
                    sb.insert(5, "\n")
                    categoryName = sb.toString()
                }
                text = categoryName
                if (dataBean.isSelected) {
                    if (sourceFrom == Router.ActivityScope.winWillStoreHome) {
                        setTextColor(Color.parseColor("#DFA450"))
                        holder.binding.libMirrorActivityCategoryParentItemNaviIndicator.setImageResource(
                            R.drawable.lib_mirror_ic_orange_indicator_circle
                        )
                    } else {
                        setTextColor(Color.parseColor("#046626"))
                        holder.binding.libMirrorActivityCategoryParentItemNaviIndicator.setImageResource(
                            R.drawable.lib_mirror_ic_green_indicator_circle
                        )
                    }
                    holder.itemView.setBackgroundColor(Color.parseColor("#FAFAFA"))

                    holder.binding.libMirrorActivityCategoryParentItemNaviIndicator.visibility = View.VISIBLE
                } else {
                    setTextColor(Color.BLACK)
                    if (sourceFrom == Router.ActivityScope.winWillStoreHome) {
                        holder.itemView.setBackgroundColor(Color.parseColor("#FFFFFF"))
                    } else {
                        holder.itemView.setBackgroundColor(Color.WHITE)
                    }
                    holder.binding.libMirrorActivityCategoryParentItemNaviIndicator.visibility = View.GONE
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

    private class MyViewHolder(var binding: LibMirrorActivityCategoryParentItemBinding) : RecyclerView.ViewHolder(binding.root)

    fun setClickBlock(clickBlock: ((GoodsClassifyEntity, Int) -> Unit)) {
        this.clickBlock = clickBlock
    }

    fun setSelectBlock(selectBlock: ((GoodsClassifyEntity, Int) -> Unit)) {
        this.selectBlock = selectBlock
    }

    fun setBlockToScrollBy(scrollByBlock: ((Int) -> Unit)) {
        this.onScrollByBlock = scrollByBlock
    }
}