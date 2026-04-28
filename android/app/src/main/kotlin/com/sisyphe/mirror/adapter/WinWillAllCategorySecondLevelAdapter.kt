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
 * 镜像店(普通标准店)-二级分类
 * 注意：锚点分两步执行，1、需要先将选择Item滚到列表可见位置；2、计算出item实际应该显示的位置，进行滚动
 */
class WinWillAllCategorySecondLevelAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    var clickMillis = 0L

    val entities = mutableListOf<GoodsClassifyEntity>()
    private var mContext: Context? = null
    private var clickBlock: ((GoodsClassifyEntity, Int, Int) -> Unit)? = null
    private var onScrollByBlock: ((Int) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        val binding = LibMirrorActivityWinWillCategoryNormalItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val entity = entities[position]
            if (position == 0) {
                holder.binding.libMirrorActivityWinWillCategoryNormalItemTitleLayout.setPadding(
                    12.roundPx(),
                    16.roundPx(),
                    20.roundPx(),
                    12.roundPx()
                )

                holder.binding.libMirrorActivityWinWillCategoryNormalItemSubTitle.text =
                    entity.categoryDescription
                holder.binding.libMirrorActivityWinWillCategoryNormalItemSubTitle.visibility = View.VISIBLE
                holder.binding.libMirrorActivityWinWillCategoryNormalItemArrow.visibility = View.VISIBLE
                holder.binding.libMirrorActivityWinWillCategoryNormalItemLine.visibility = View.VISIBLE
                holder.binding.libMirrorActivityWinWillCategoryNormalItemTitleLayout.setRepeatClickListener {
                    clickBlock?.invoke(
                        entity,
                        position,
                        0
                    )
                    EventBus.getDefault()
                        .post(SynCategoryEvent(entity.parentCategoryCode.toString()))
                }

                holder.binding.libMirrorActivityWinWillCategoryNormalItemTitle.setTextSize(
                    TypedValue.COMPLEX_UNIT_DIP,
                    20f
                )
            } else {
                holder.binding.libMirrorActivityWinWillCategoryNormalItemTitleLayout.setPadding(
                    12.roundPx(),
                    4.roundPx(),
                    20.roundPx(),
                    12.roundPx()
                )

                holder.binding.libMirrorActivityWinWillCategoryNormalItemSubTitle.visibility = View.GONE
                holder.binding.libMirrorActivityWinWillCategoryNormalItemArrow.visibility = View.GONE
                holder.binding.libMirrorActivityWinWillCategoryNormalItemLine.visibility = View.GONE

                holder.binding.libMirrorActivityWinWillCategoryNormalItemTitle.setTextSize(
                    TypedValue.COMPLEX_UNIT_DIP,
                    14f
                )
            }
            holder.binding.libMirrorActivityWinWillCategoryNormalItemTitle.text = entity.categoryName

            holder.binding.libMirrorActivityWinWillCategoryNormalItemSavgFlowTag.adapter =
                object : TagAdapter<GoodsClassifyEntity>(entity.childList) {
                    override fun getView(
                        parent: FlowLayout?,
                        index: Int,
                        dataBean: GoodsClassifyEntity?
                    ): View {
                        val thirdBinding =
                            LibMirrorActivityWinWillCategoryNormalItemTagItemBinding.inflate(
                                LayoutInflater.from(mContext), parent, false
                            )
                        val tagView = thirdBinding.root
                        if (dataBean != null) {
                            thirdBinding.libMirrorActivityWinWillCategoryNormalItemTag.apply {
                                text = if (dataBean.categoryCode == "-1") {
                                    "全部"
                                } else {
                                    dataBean.categoryName
                                }
                                isSelected = dataBean.isSelected
                            }
                            if (dataBean.isSelected) {
                                tagView.viewTreeObserver.addOnGlobalLayoutListener {
                                    val location = IntArray(2)
                                    tagView.getLocationInWindow(location)
                                    val y = location[1] // view距离 屏幕顶边的距离（即y轴方向）
                                    if (y != 0) {
                                        onScrollByBlock?.invoke(y)
                                    }
                                }
                            }
                        }
                        return thirdBinding.root
                    }
                }

            holder.binding.libMirrorActivityWinWillCategoryNormalItemSavgFlowTag.setOnTagClickListener { _, childPosition, _ ->
                if (invalidToClick()) {
                    val dataBean = entity.childList[childPosition]
                    dataBean.let {
                        it.isSelected = true
                        notifyDataSetChanged()
                        clickBlock?.invoke(it, position, childPosition)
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

    private class MyViewHolder(var binding: LibMirrorActivityWinWillCategoryNormalItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun setClickBlock(clickBlock: ((GoodsClassifyEntity, Int, Int) -> Unit)) {
        this.clickBlock = clickBlock
    }

    fun setBlockToScrollBy(scrollByBlock: ((Int) -> Unit)) {
        this.onScrollByBlock = scrollByBlock
    }
}