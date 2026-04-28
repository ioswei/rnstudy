package com.sisyphe.market.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.widget.SongTypefaceTextView
import com.sisyphe.gaea.entity.childrens.ThemeCategory2ChildrenCategoryEntity
import com.sisyphe.gaea.entity.childrens.ThemeSubTag2ChildrenCategoryEntity
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.roundPx
import com.zhy.view.flowlayout.FlowLayout
import com.zhy.view.flowlayout.TagAdapter
import com.zhy.view.flowlayout.TagFlowLayout

/**
 * 少儿馆分类-少儿主题标签Adapter
 */
class MarketChildrenCategoryRightAdapter(
    private val context: Context,
    private var arrayList: MutableList<ThemeCategory2ChildrenCategoryEntity> = mutableListOf(),
    /**
     * @param subCategoryBean:主题
     * @param subCategoryTagBean:主题标签子标签
     * @param themeSubCategoryBeans:所有主题子分类及标签
     * @param index:上级分类选中的下标
     * @param position:选中的下标
     * @param _position：主题标签子标签选中下标
     * @param y：偏移量
     */
    private val block: (
        subCategoryBean: ThemeCategory2ChildrenCategoryEntity?,
        subCategoryTagBean: ThemeSubTag2ChildrenCategoryEntity?,
        themeSubCategoryBeans: MutableList<ThemeCategory2ChildrenCategoryEntity>,
        index: Int,
        position: Int,
        _position: Int,
        y: Int
    ) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var clickMillis = 0L
    var mContext: Context? = null
    private var onScrollByBlock: ((Int) -> Unit)? = null
    private var selectedParentThemePosition = -1
    private var selectedParentPosition = -1
    private var selectedTagPosition = -1
    private var isFirstBindView = true

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return Holder(
            LayoutInflater.from(mContext)
                .inflate(R.layout.lib_market_adapter_all_category_list, parent, false)
        )
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        if (arrayList.size <= position) {
            return
        }

        val categoryBean = arrayList[position]
        //标签二级标签（三级级分类）
        val categoryTagBeans = categoryBean.tags

        if (holder is Holder) {
            if (position == 0) {
                holder.titleLayout?.setPadding(12.roundPx(), 16.roundPx(), 20.roundPx(), 12.roundPx())

                holder.ivArrow?.visibility = View.VISIBLE
                holder.vLine?.visibility = View.VISIBLE

                holder.tvTitle?.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20f)

                holder.itemView.setOnClickListener {
                    // 少儿主题（一级分类），选中值返回
                    block.invoke(categoryBean, null, arrayList, selectedParentThemePosition, position, 0, 0)
                }
            } else {
                holder.titleLayout?.setPadding(12.roundPx(), 4.roundPx(), 20.roundPx(), 12.roundPx())

                holder.ivArrow?.visibility = View.GONE
                holder.vLine?.visibility = View.GONE

                holder.tvTitle?.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            }
            //公用控件，这里不展示描述（左侧一级过来的描述文案）
            holder.tvSubTitle?.visibility = View.GONE

            val tvTitleView = holder.tvTitle
            //val tvSubTitleView = holder.tvSubTitle
            val flowLayoutView = holder.flowLayout as TagFlowLayout

            if (null != tvTitleView) {
                val classifyName = categoryBean.categoryName
                tvTitleView.text = classifyName
            }

            val categoryAdapter = object :
                TagAdapter<ThemeSubTag2ChildrenCategoryEntity?>(categoryTagBeans as List<ThemeSubTag2ChildrenCategoryEntity>?) {
                override fun getView(
                    parent: FlowLayout?,
                    _position: Int,
                    subTag: ThemeSubTag2ChildrenCategoryEntity?
                ): View {
                    val tagView = LayoutInflater.from(context).inflate(
                        R.layout.lib_market_activity_category_flow_tag_item,
                        parent,
                        false
                    ) as ConstraintLayout
                    val tv = tagView.findViewById<TextView>(R.id.lib_market_flow_tag)

                    if (subTag != null) {
                        tv.text = subTag.tagName
                    }
                    if (subTag?.isSelect == true) {
                        tagView.viewTreeObserver.addOnGlobalLayoutListener {
                            val location = IntArray(2)
                            tagView.getLocationInWindow(location)
                            val y = location[1]// view距离 屏幕顶边的距离（即y轴方向）

                            if (isFirstBindView) {
                                onScrollByBlock?.invoke(y)
                            } else if (y != 0 && position == selectedParentPosition && _position == selectedTagPosition) {
                                //过滤干扰
                                onScrollByBlock?.invoke(y)
                            }
                            isFirstBindView = false
                        }
                        tv.setTextColor(
                            ResourcesCompat.getColor(tv.context.resources, R.color.lib_framework_tag_button_orange, null)
                        )
                        tv.setBackgroundResource(R.drawable.lib_market_item_selected_orange)
                    } else {
                        tv.setTextColor(Color.parseColor("#A3000000"))
                        tv.setBackgroundResource(R.drawable.lib_market_item_normal)
                    }
                    return tagView
                }

            }
            flowLayoutView.adapter = categoryAdapter
            flowLayoutView.setOnTagClickListener { _, _position, _ ->
                if (invalidToClick()) {
                    val location = IntArray(2)
                    flowLayoutView.getChildAt(_position).getLocationOnScreen(location)
                    val y = location[1] // view距离 屏幕顶边的距离（即y轴方向）
                    block.invoke(
                        categoryBean,
                        categoryTagBeans[_position],
                        arrayList,
                        selectedParentThemePosition,
                        position,
                        _position,
                        y
                    )
                    categoryTagBeans[_position].isSelect = true
                    resetAppointSubCategorySelected(subCategoryIndex = position, subCategoryTagPosition = _position)

                    notifyDataSetChanged()
                }
                true
            }
        }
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

    /**
     * 向每个主题标签的子标签中第一个下标处加入“全部”标签
     */
    private fun dealAllSubTag(mList: MutableList<ThemeCategory2ChildrenCategoryEntity>): MutableList<ThemeCategory2ChildrenCategoryEntity> {
        mList.forEachIndexed { index, themeTag ->
            themeTag.tags.add(0, ThemeSubTag2ChildrenCategoryEntity(tagCode = themeTag.categoryCode, tagName = "全部", isSelect = false))
        }
        return mList
    }

    /**
     * index：选中上级主题分类下标
     * echoThemeCategoryIndex:回显一级分类下标
     * echoThemeSubCategoryIndex:回显二级级分类下标
     * echoThemeSubCategoryTagIndex:回显三级分类标签下标
     */
    fun insertData(
        index: Int,
        echoThemeCategoryIndex: Int,
        echoThemeSubCategoryIndex: Int,
        echoThemeSubCategoryTagIndex: Int,
        themeCategory: ThemeCategory2ChildrenCategoryEntity?,
        mList: MutableList<ThemeCategory2ChildrenCategoryEntity>
    ) {
        this.arrayList.clear()
        themeCategory?.let { this.arrayList.add(it) }
        this.arrayList.addAll(dealAllSubTag(mList))
        this.selectedParentThemePosition = index

        //处理回显数据
        dealEchoData(echoThemeCategoryIndex = echoThemeCategoryIndex, echoThemeSubCategoryIndex = echoThemeSubCategoryIndex, echoThemeSubCategoryTagIndex = echoThemeSubCategoryTagIndex)

        notifyDataSetChanged()
    }

    /**
     * 回显分类数据处理
     */
    fun dealEchoData(
        echoThemeCategoryIndex: Int,
        echoThemeSubCategoryIndex: Int,
        echoThemeSubCategoryTagIndex: Int
    ) {
        if (this.selectedParentThemePosition == echoThemeCategoryIndex) {
            this.arrayList.forEachIndexed { index, themeCategoryEntity ->
                if (index == echoThemeSubCategoryIndex) {
                    themeCategoryEntity.tags.forEachIndexed { tagIndex, themeSubTagEntity ->
                        if (tagIndex == echoThemeSubCategoryTagIndex) {
                            themeSubTagEntity.isSelect = true
                        }
                    }
                }
            }
        }
    }

    fun getDatas(): MutableList<ThemeCategory2ChildrenCategoryEntity> {
        return arrayList.subList(fromIndex = 1, toIndex = arrayList.size - 1)
    }

    fun setSelectedPosition(parentPosition: Int, tagPosition: Int) {
        selectedParentPosition = parentPosition
        selectedTagPosition = tagPosition
    }

    fun setBlockToScrollBy(scrollByBlock: ((Int) -> Unit)) {
        this.onScrollByBlock = scrollByBlock
    }

    /**
     * 重置指定位置以外所有标签的选中状态
     */
    private fun resetAppointSubCategorySelected(subCategoryIndex: Int, subCategoryTagPosition: Int) {
        arrayList.forEachIndexed { _index, categoryBean ->
            if (subCategoryIndex != _index) {
                categoryBean.tags.forEach {
                    it.isSelect = false
                }
            } else {
                categoryBean.tags.forEachIndexed { index, themeSubTag ->
                    if (index != subCategoryTagPosition) {
                        themeSubTag.isSelect = false
                    }
                }
            }
        }
    }

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleLayout: ConstraintLayout? =
            itemView.findViewById(R.id.lib_market_activity_market_category_item_title_layout)
        val tvTitle: SongTypefaceTextView? =
            itemView.findViewById(R.id.lib_market_activity_market_category_item_title)
        val ivArrow: ImageView? =
            itemView.findViewById(R.id.lib_market_activity_market_category_item_arrow)
        val tvSubTitle: TextView? =
            itemView.findViewById(R.id.lib_market_activity_market_category_item_sub_title)
        val vLine: View? = itemView.findViewById(R.id.lib_market_activity_market_category_item_line)
        val flowLayout: TagFlowLayout? =
            itemView.findViewById(R.id.lib_market_activity_market_category_item_savg_flow_tag)
    }
}