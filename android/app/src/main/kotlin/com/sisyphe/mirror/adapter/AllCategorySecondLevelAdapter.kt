package com.sisyphe.mirror.adapter

import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.sisyphe.mobile.R
import com.sisyphe.mirror.event.SynCategoryEvent
import com.sisyphe.mobile.databinding.LibMirrorActivityCategoryNormalItemBinding
import com.sisyphe.mobile.databinding.LibMirrorActivityCategoryNormalItemTagItemBinding
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.zhy.view.flowlayout.FlowLayout
import com.zhy.view.flowlayout.TagAdapter
import org.greenrobot.eventbus.EventBus

/**
 * 镜像店(普通标准店)-二级分类
 * 注意：锚点分两步执行，1、需要先将选择Item滚到列表可见位置；2、计算出item实际应该显示的位置，进行滚动
 */
class AllCategorySecondLevelAdapter(val sourceFrom: String? = Router.ActivityScope.mirrorStoreHome) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var clickMillis = 0L

    val entities = mutableListOf<GoodsClassifyEntity>()
    private var mContext: Context? = null
    private var clickBlock: ((GoodsClassifyEntity, Int, Int) -> Unit)? = null
    private var onScrollByBlock: ((Int) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        val binding = LibMirrorActivityCategoryNormalItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            if (position in 0..entities.lastIndex) {
                val entity = entities[position]
                if (position == 0) {
                    holder.binding.libMirrorActivityCategoryNormalItemTitleLayout.setPadding(
                        12.roundPx(),
                        16.roundPx(),
                        20.roundPx(),
                        12.roundPx()
                    )

                    if (sourceFrom == Router.ActivityScope.winWillStoreHome) {
                        holder.binding.libMirrorActivityCategoryNormalItemSubTitle.setTextColor(Color.parseColor("#DFA450"))

                    } else {
                        holder.binding.libMirrorActivityCategoryNormalItemSubTitle.setTextColor(Color.parseColor("#7A7A7A"))
                    }

                    holder.binding.libMirrorActivityCategoryNormalItemSubTitle.text = entity.categoryDescription
                    holder.binding.libMirrorActivityCategoryNormalItemSubTitle.visibility = View.VISIBLE
                    holder.binding.libMirrorActivityCategoryNormalItemArrow.visibility = View.VISIBLE
                    holder.binding.libMirrorActivityCategoryNormalItemLine.visibility = View.VISIBLE
                    holder.binding.libMirrorActivityCategoryNormalItemTitleLayout.setRepeatClickListener {
                        clickBlock?.invoke(
                            entity,
                            position,
                            0
                        )
                        EventBus.getDefault().post(SynCategoryEvent(entity.parentCategoryCode.toString()))
                    }

                    holder.binding.libMirrorActivityCategoryNormalItemTitle.setTextSize(
                        TypedValue.COMPLEX_UNIT_DIP,
                        20f
                    )
                } else {
                    holder.binding.libMirrorActivityCategoryNormalItemTitleLayout.setPadding(
                        12.roundPx(),
                        4.roundPx(),
                        20.roundPx(),
                        12.roundPx()
                    )

                    holder.binding.libMirrorActivityCategoryNormalItemSubTitle.visibility = View.GONE
                    holder.binding.libMirrorActivityCategoryNormalItemArrow.visibility = View.GONE
                    holder.binding.libMirrorActivityCategoryNormalItemLine.visibility = View.GONE

                    holder.binding.libMirrorActivityCategoryNormalItemTitle.setTextSize(
                        TypedValue.COMPLEX_UNIT_DIP,
                        14f
                    )
                }
                holder.binding.libMirrorActivityCategoryNormalItemTitle.text = entity.categoryName

                holder.binding.libMirrorActivityCategoryNormalItemSavgFlowTag.adapter = object : TagAdapter<GoodsClassifyEntity>(entity.childList) {
                    override fun getView(
                        parent: FlowLayout?,
                        index: Int,
                        dataBean: GoodsClassifyEntity?
                    ): View {
                        val thirdBinding =
                            LibMirrorActivityCategoryNormalItemTagItemBinding.inflate(
                                LayoutInflater.from(mContext), parent, false
                            )
                        val tagView = thirdBinding.root
                        if (dataBean != null) {
                            thirdBinding.libMirrorActivityCategoryNormalItemTag.apply {
                                if (sourceFrom == Router.ActivityScope.winWillStoreHome) {
                                    setBackgroundResource(R.drawable.lib_mirror_select_item_all_category_third_level_orange_bg)
                                    setTextColor(resources.getColor(R.color.lib_mirror_select_item_all_category_third_level_orange_str, null))
                                } else {
                                    setBackgroundResource(R.drawable.lib_mirror_select_item_all_category_third_level_green_bg)
                                    setTextColor(resources.getColor(R.color.lib_mirror_select_item_all_category_third_level_red_str, null))
                                }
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

                holder.binding.libMirrorActivityCategoryNormalItemSavgFlowTag.setOnTagClickListener { _, childPosition, _ ->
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

    private class MyViewHolder(var binding: LibMirrorActivityCategoryNormalItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun setClickBlock(clickBlock: ((GoodsClassifyEntity, Int, Int) -> Unit)) {
        this.clickBlock = clickBlock
    }

    fun setBlockToScrollBy(scrollByBlock: ((Int) -> Unit)) {
        this.onScrollByBlock = scrollByBlock
    }
}