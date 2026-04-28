package com.sisyphe.framework.utils

import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import com.sisyphe.framework.R
import com.sisyphe.framework.view.FlowLayout
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.toolkit.computeTextLen
import com.sisyphe.toolkit.roundPx

/**
 * 营销活动操作
 */
object ProductActivityUtil {

    /**
     * 设置营销活动标签
     *
     * @param flowLayout 展示营销标签控件
     * @param activities 营销标签列表
     * @param isLimitVisibility 是否限制展示（==false时，>0展示<0隐藏）
     */
    fun setProductActivities(flowLayout: FlowLayout, activities: MutableList<GoodsActivityEntity>, isLimitVisibility:Boolean? = false) {
        getGoodsActivityList(activities)
        if(isLimitVisibility==false && activities.size == 0){
            flowLayout.visibility = View.GONE
        }else{
            flowLayout.visibility = View.VISIBLE
        }
            flowLayout.apply {
                val layoutPadding = 4f.roundPx()
                setHorizontalSpacing(layoutPadding)
                setVerticalSpacing(layoutPadding)
                setAdapter(activities,
                    R.layout.lib_framework_activity_tag_list_style,
                    object : FlowLayout.ItemView<GoodsActivityEntity?>() {
                        override fun getCover(
                            item: GoodsActivityEntity?,
                            holder: FlowLayout.ViewHolder?,
                            inflate: View?,
                            position: Int
                        ) {
                            holder?.setText(R.id.lib_framework_activity_tag_textview, getTagStr(item))
                        }
                    })
            }
    }

    /**
     * 获取营销标签宽度
     */
    fun getProductActivityWidth(flowLayout: FlowLayout, activities: MutableList<GoodsActivityEntity>): Float {
        val inflate = LayoutInflater.from(flowLayout.context).inflate(R.layout.lib_framework_activity_tag_list_style, null)
        val tvTag = inflate.findViewById<TextView>(R.id.lib_framework_activity_tag_textview)
        var flowLayoutWidth = 0f
        for (entity in activities) {
            var itemWidth = if (tvTag.computeTextLen(getTagStr(entity)) > 92f.roundPx()) {
                92f.roundPx().toFloat()
            } else {
                tvTag.computeTextLen(getTagStr(entity))
            }
            if (itemWidth != 0f) {
                itemWidth += 12f.roundPx().toFloat()
            }
            flowLayoutWidth += itemWidth
        }
        return flowLayoutWidth
    }

    /**
     * 获取活动展示名称
     */
    private fun getTagStr(entity: GoodsActivityEntity?): String? {
        return if (entity?.activityType == "COUPON") {
            "领券${entity.visibleName?.replace("\n", "")}"
        } else {
            when (entity?.conditionActivityType) {
                "REACH_GIFT", "EACH_REACH_GIFT", "EXCHANGE_PURCHASE" -> {
                    entity.activityCategoryName
                }
                else -> {
                    entity?.description
                }
            }
        }
    }

    fun getGoodsActivityList(activities: MutableList<GoodsActivityEntity>?) {
//        var goodsActivityDTOS: MutableList<GoodsActivityEntity> = mutableListOf()
//        for (i in 0..2) {
//            goodsActivityDTOS.add(
//                GoodsActivityEntity(
//                    conditionActivityType = "EACH_REACH",
//                    visibleName = "每满2000元减${5 + i}00元"
//                )
//            )
//        }
//        activities?.apply {
//            clear()
//            addAll(goodsActivityDTOS)
//        }
    }

}