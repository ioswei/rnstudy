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
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.widget.SongTypefaceTextView
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.roundPx
import com.zhy.view.flowlayout.FlowLayout
import com.zhy.view.flowlayout.TagAdapter
import com.zhy.view.flowlayout.TagFlowLayout

class MarketCategoryChildAdapter(
    private val context: Context,
    private var arrayList: MutableList<MarketCategoryBean> = mutableListOf(),
    private val block: (MarketCategoryBean?, MutableList<MarketCategoryBean>, Int, Int, Int) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var clickMillis = 0L
    var mContext: Context? = null
    private var onScrollByBlock: ((Int) -> Unit)? = null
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
        val categoryTagBeans = categoryBean.childList

        if (holder is Holder) {
            if (position == 0) {
                holder.titleLayout?.setPadding(12.roundPx(), 16.roundPx(), 20.roundPx(), 12.roundPx())

                holder.ivArrow?.visibility = View.VISIBLE
                holder.tvSubTitle?.visibility = View.VISIBLE
                holder.vLine?.visibility = View.VISIBLE

                holder.tvTitle?.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20f)

                holder.itemView.setOnClickListener {
                    block.invoke(categoryBean, arrayList, position, 0, 0)
                }
            } else {
                holder.titleLayout?.setPadding(12.roundPx(), 4.roundPx(), 20.roundPx(), 12.roundPx())

                holder.ivArrow?.visibility = View.GONE
                holder.tvSubTitle?.visibility = View.GONE
                holder.vLine?.visibility = View.GONE

                holder.tvTitle?.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            }
            val tvTitleView = holder.tvTitle
            val tvSubTitleView = holder.tvSubTitle
            val flowLayoutView = holder.flowLayout as TagFlowLayout

            if (null != tvTitleView) {
                val classifyName = categoryBean.categoryName
                tvTitleView.text = classifyName
            }
            if (null != tvSubTitleView) {
                val displayName = categoryBean.categoryDescription
                tvSubTitleView.text = displayName
            }

            val categoryAdapter = object :
                TagAdapter<MarketCategoryBean?>(categoryTagBeans as List<MarketCategoryBean>?) {
                override fun getView(
                    parent: FlowLayout?,
                    _position: Int,
                    category: MarketCategoryBean?
                ): View {
                    val tagView = LayoutInflater.from(context).inflate(
                        R.layout.lib_market_activity_category_flow_tag_item,
                        parent,
                        false
                    ) as ConstraintLayout
                    val tv = tagView.findViewById<TextView>(R.id.lib_market_flow_tag)

                    if (category != null) {
                        if (category.categoryCode == "-1") {
                            tv.text = "全部"
                        } else {
                            tv.text = category.categoryName
                        }
                    }
                    if (category?.isSelect == true) {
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
                        mContext?.resources?.getColor(R.color.lib_framework_tag_button_green)?.let {
                            tv.setTextColor(
                                it
                            )
                        }
                        tv.setBackgroundResource(R.drawable.lib_market_item_selected_green)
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
                    block.invoke(categoryTagBeans[_position], categoryTagBeans, position, _position, y)
                }
                true
            }
        }
    }

    fun updateCategorySelected(categoryCode: String) {
        var oldPosition = 0
        var currentPosition = 0
        for (i in 0 until arrayList.size) {
            val category = arrayList[i]
            category.childList.forEach {
                if (it.isSelect) {
                    oldPosition = i
                    it.isSelect = false
                }
                if (categoryCode == it.parentCode && it.categoryCode == "-1") {
                    it.isSelect = true
                    currentPosition = i
                } else if (it.categoryCode == categoryCode) {
                    it.isSelect = true
                    currentPosition = i
                }
            }
        }
        notifyItemChanged(oldPosition)
        notifyItemChanged(currentPosition)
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

    fun insertData(mList: MutableList<MarketCategoryBean>) {
        this.arrayList.also { it.clear() }.addAll(mList)
        notifyDataSetChanged()
    }

    fun getDatas(): MutableList<MarketCategoryBean> {
        return arrayList
    }

    fun setSelectedPosition(parentPosition: Int, tagPosition: Int) {
        selectedParentPosition = parentPosition
        selectedTagPosition = tagPosition
    }

    fun setBlockToScrollBy(scrollByBlock: ((Int) -> Unit)) {
        this.onScrollByBlock = scrollByBlock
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