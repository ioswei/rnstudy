package com.sisyphe.market.activity.view.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.widget.flow.SingleAvgFlowLayout
import com.sisyphe.framework.widget.flow.adapter.SingleAvgFlowAdapter
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.mobile.R
import com.sisyphe.market.viewModel.CategoryViewModel
import com.sisyphe.toolkit.roundDp

class CategoryScreenAdapter(
    private val context: Context,
    var mSelectCategoryCode: String = "",
    val categoryViewModel: CategoryViewModel
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var arrayList: MutableList<MarketCategoryBean> = mutableListOf()

    private var mOnTagItemClickListener: OnTagItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.lib_market_activity_product_category_screen_item, parent, false)
        )
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (arrayList.size <= position) {
            return
        }
        if (holder is Holder) {
            val tvTitleView = holder.tvTitle
            val tvSubTitleView = holder.tvSubTitle
            val flowLayoutView = holder.flowLayout as SingleAvgFlowLayout
            flowLayoutView.setMaxSelectCount(1)
            flowLayoutView.setLineOfCount(3)
            flowLayoutView.setWidthAsHeight(false)
            flowLayoutView.setNotEnoughAvg(false)
            flowLayoutView.setSpace(12f.roundDp(), 12f.roundDp())

            val categoryCode = arrayList[position].categoryCode
            categoryViewModel.queryMarketCategoryListWithParent(categoryCode)
                .observeForever { categoryBeans ->
                    categoryBeans.forEach {
                        it.isSelect = mSelectCategoryCode == it.categoryCode
                    }
                    if (null != tvTitleView) {
                        val classifyName = arrayList[position].categoryName
                        tvTitleView.text = classifyName
                    }
                    if (null != tvSubTitleView) {
                        val displayName = arrayList[position].categoryFullName
                        tvSubTitleView.text = displayName
                    }
                    val categoryAdapter = object :
                        SingleAvgFlowAdapter<MarketCategoryBean?>(categoryBeans as List<MarketCategoryBean>?) {
                        override fun getView(
                            parent: SingleAvgFlowLayout?,
                            position: Int,
                            category: MarketCategoryBean?
                        ): View {
                            val tv = LayoutInflater.from(context).inflate(
                                R.layout.lib_market_activity_product_category_screen_item_float_item,
                                flowLayoutView, false
                            ) as TextView
                            if (category != null) {
                                if (category.isSelect) {
                                    tv.setTextColor(Color.parseColor("#FFE91331"))
                                    tv.setBackgroundResource(R.drawable.lib_market_shape_corner_bonus)
                                } else {
                                    tv.setTextColor(Color.parseColor("#7A7A7A"))
                                    tv.setBackgroundResource(R.drawable.lib_market_shape_corner_gray)
                                }
                                tv.text = category.categoryName
                            }

                            return tv
                        }

                    }
                    flowLayoutView.adapter = categoryAdapter
                    flowLayoutView.setOnTagClickListener { _, position, _ ->//view, position, parent
                        val category = categoryBeans?.get(position)
                        if (category != null) {
                            val categoryName = category.categoryName
                            val categoryId = category.categoryCode
                            category.isSelect = !category.isSelect
                            if (mOnTagItemClickListener != null) {
                                mOnTagItemClickListener?.onTagItemClick(
                                    categoryId, categoryName, category.isSelect
                                )
                            }
                            if (category.isSelect) {
                                mSelectCategoryCode = categoryId
                            }
                        }
                        true
                    }
                }

        }
    }

    fun setOnTagItemClickListener(listener: OnTagItemClickListener) {
        mOnTagItemClickListener = listener
    }

    fun setData(list: MutableList<MarketCategoryBean>, selectCategoryCode: String?) {
        if (selectCategoryCode != null) {
            mSelectCategoryCode = selectCategoryCode
        }
        this.arrayList = list
        notifyDataSetChanged()
    }

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView? = itemView.findViewById(R.id.tv_category_title)
        val tvSubTitle: TextView? = itemView.findViewById(R.id.tv_category_sub_title)
        val flowLayout: SingleAvgFlowLayout? = itemView.findViewById(R.id.tag_flow_layout)
    }

    interface OnTagItemClickListener {
        fun onTagItemClick(categoryCode: String, categoryName: String, isSelected: Boolean)
    }
}