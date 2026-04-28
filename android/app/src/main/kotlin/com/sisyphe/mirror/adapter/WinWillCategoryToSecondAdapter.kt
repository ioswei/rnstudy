package com.sisyphe.mirror.adapter

import android.content.Context
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.sisyphe.mirror.event.SynCategoryEvent
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillCategoryNormalItemBinding
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillCategoryNormalItemTagItemBinding
import com.sisyphe.toolkit.roundPx
import com.zhy.view.flowlayout.FlowLayout
import com.zhy.view.flowlayout.TagAdapter
import org.greenrobot.eventbus.EventBus

/**
 * 镜像店（概念问闻店）-二级分类
 */
@Deprecated("请勿使用，当前方案镜像店与问闻书店共用")
class WinWillCategoryToSecondAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    var clickMillis = 0L

    val entities = mutableListOf<GoodsClassifyEntity>()
    private var mContext: Context? = null
    private var clickBlock: ((GoodsClassifyEntity, Int, Int) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        val binding = LibMirrorActivityWinWillCategoryNormalItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val entity = entities[position]
            if (position == 0) {
                holder.binding.libMirrorActivityWinWillCategoryNormalItemTitleLayout.setPadding(12.roundPx(), 16.roundPx(), 20.roundPx(), 12.roundPx())

                holder.binding.libMirrorActivityWinWillCategoryNormalItemSubTitle.text = entity.categoryDescription
                holder.binding.libMirrorActivityWinWillCategoryNormalItemSubTitle.visibility = View.VISIBLE
                holder.binding.libMirrorActivityWinWillCategoryNormalItemArrow.visibility = View.VISIBLE
                holder.binding.libMirrorActivityWinWillCategoryNormalItemLine.visibility = View.VISIBLE
                holder.binding.libMirrorActivityWinWillCategoryNormalItemTitleLayout.setRepeatClickListener {
                    clickBlock?.invoke(entity, position, 0)
                    EventBus.getDefault().post(SynCategoryEvent(entity.parentCategoryCode.toString()))
                }

                holder.binding.libMirrorActivityWinWillCategoryNormalItemTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20f)
            } else {
                holder.binding.libMirrorActivityWinWillCategoryNormalItemTitleLayout.setPadding(12.roundPx(), 4.roundPx(), 20.roundPx(), 12.roundPx())

                holder.binding.libMirrorActivityWinWillCategoryNormalItemSubTitle.visibility = View.GONE
                holder.binding.libMirrorActivityWinWillCategoryNormalItemArrow.visibility = View.GONE
                holder.binding.libMirrorActivityWinWillCategoryNormalItemLine.visibility = View.GONE

                holder.binding.libMirrorActivityWinWillCategoryNormalItemTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            }
            holder.binding.libMirrorActivityWinWillCategoryNormalItemTitle.text = entity.categoryName

            holder.binding.libMirrorActivityWinWillCategoryNormalItemSavgFlowTag.adapter = object : TagAdapter<GoodsClassifyEntity>(entity.childList) {
                override fun getView(parent: FlowLayout?, position: Int, dataBean: GoodsClassifyEntity?): View {
                    val thirdBinding = LibMirrorActivityWinWillCategoryNormalItemTagItemBinding.inflate(LayoutInflater.from(mContext), parent, false)
                    if (dataBean != null) {
                        thirdBinding.libMirrorActivityWinWillCategoryNormalItemTag.apply {
                            text = if (dataBean.categoryCode == "-1") {
                                "全部"
                            } else {
                                dataBean.categoryName
                            }
                            isSelected = dataBean.isSelected
                        }
                    }
                    return thirdBinding.root
                }
            }

            holder.binding.libMirrorActivityWinWillCategoryNormalItemSavgFlowTag.setOnTagClickListener { _, thirdPosition, _ ->
                if (invalidToClick()) {
                    val dataBean = entity.childList[thirdPosition]
                    dataBean.let {
                        it.isSelected = true
                        notifyDataSetChanged()
                        clickBlock?.invoke(it, position, thirdPosition)
                    }
                }
                true
            }
        }
    }

    override fun getItemCount(): Int {
        return entities.size
    }

    fun getDatas(): MutableList<GoodsClassifyEntity> {
        return entities
    }

    /**
     * 处理重复点击，返回点击事件是否有效
     */
    private fun invalidToClick(): Boolean {
        val currentClickMillis = System.currentTimeMillis()
        if (currentClickMillis - clickMillis < 500) {
            return false
        }
        clickMillis = currentClickMillis
        return true
    }

    private class MyViewHolder(var binding: LibMirrorActivityWinWillCategoryNormalItemBinding) : RecyclerView.ViewHolder(binding.root)

    fun setClickBlock(clickBlock: ((GoodsClassifyEntity, Int, Int) -> Unit)) {
        this.clickBlock = clickBlock
    }
}