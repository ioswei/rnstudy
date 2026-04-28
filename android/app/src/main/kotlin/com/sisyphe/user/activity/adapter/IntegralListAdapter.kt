package com.sisyphe.user.activity.adapter

import android.graphics.Color
import android.view.View
import android.widget.TextView
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.BaseViewHolder
import com.sisyphe.framework.utils.NumericalCovertUtil
import com.sisyphe.gaea.pojo.response.IntegralListResponse
import com.sisyphe.mobile.R
import com.sobot.chat.utils.DateUtil
import kotlin.math.abs

class IntegralListAdapter(var datas: MutableList<IntegralListResponse.IntegralListBean>?) :
    BaseQuickAdapter<IntegralListResponse.IntegralListBean, BaseViewHolder>(R.layout.lib_user_item_integral_list_layout, datas) {

    override fun convert(helper: BaseViewHolder, item: IntegralListResponse.IntegralListBean) {
        helper.setText(R.id.lib_user_integral_title, item.title)
        val timeFormat = DateUtil.stringToFormatString(item.time, DateUtil.DATE_FORMAT2).replace("-", ".")
        val tradeTimeFormat = DateUtil.stringToFormatString(item.tradingHours, DateUtil.DATE_FORMAT2).replace("-", ".")
        var integralFormat = NumericalCovertUtil.dealDecimalAndIntegerString2Double(abs(item.integral), 2)
        if (item.integral < 0) {
            integralFormat = "-$integralFormat"
        }

        when (item.batchState) {
            1 -> {
                // 获取
                helper.setText(R.id.lib_user_integral_number, "+$integralFormat")
                helper.setTextColor(R.id.lib_user_integral_number, Color.parseColor("#046626"))
                dealConsume(helper, item, timeFormat, tradeTimeFormat)
            }

            2 -> {
                // 消耗
                helper.setText(R.id.lib_user_integral_number, integralFormat)
                helper.setTextColor(R.id.lib_user_integral_number, Color.parseColor("#CC000000"))

                //1.7.6产品要求新增
                val timeType = if (item.title.contains("积分商城兑换")) {
                    "兑换时间："
                } else {
                    "消耗时间："
                }
                if ("" == timeFormat) {
                    helper.setVisible(R.id.lib_user_integral_time, false)
                } else {
                    helper.setText(R.id.lib_user_integral_time, "${timeType}${timeFormat}")
                    helper.setVisible(R.id.lib_user_integral_time, true)
                }
                dealRemark(helper, item)
            }

            3 -> {
                // 过期
                helper.setText(R.id.lib_user_integral_number, integralFormat)
                helper.setTextColor(R.id.lib_user_integral_number, Color.parseColor("#CC000000"))

                if ("" == timeFormat) {
                    helper.setVisible(R.id.lib_user_integral_time, false)
                } else {
                    helper.setText(R.id.lib_user_integral_time, "过期时间：${timeFormat}")
                    helper.setVisible(R.id.lib_user_integral_time, true)
                }
                dealRemark(helper, item)
            }
        }


        data.let {
            val position = helper.adapterPosition // 获取当前位置
            if (position == it.size - 1) {
                helper.setVisible(R.id.lib_user_item_integral_list_layout_line, false)
            } else {
                helper.setVisible(R.id.lib_user_item_integral_list_layout_line, true)
            }
        }

    }

    /**
     * 原样复制代码，具体逻辑未知（与IOS比对放置item.batchState==1）
     */
    private fun dealConsume(helper: BaseViewHolder, item: IntegralListResponse.IntegralListBean, timeFormat: String, tradeTimeFormat: String) {
        helper.setGone(R.id.lib_user_integral_mark, 0 == item.integralDetailStatus)
        if (1 == item.integralDetailStatus) {
            if ("CONSUME_EVENT" == item.integralDetailType) {
                try {
                    helper.setText(R.id.lib_user_integral_create_time, "交易完成时间：${tradeTimeFormat}")
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                if ("" == timeFormat) {
                    helper.setVisible(R.id.lib_user_integral_time, false)
                } else {
                    helper.setText(R.id.lib_user_integral_time, "积分生效时间：${timeFormat}")
                    helper.setVisible(R.id.lib_user_integral_time, true)
                }

                helper.getView<TextView>(R.id.lib_user_integral_create_time).visibility = View.VISIBLE
                helper.getView<TextView>(R.id.lib_user_integral_time).visibility = View.VISIBLE

                helper.getView<TextView>(R.id.lib_user_integral_remark).visibility = View.GONE
            } else {
                if ("" == timeFormat) {
                    helper.setVisible(R.id.lib_user_integral_create_time, false)
                } else {
                    helper.setText(R.id.lib_user_integral_create_time, "获得时间：${timeFormat}")
                    helper.setVisible(R.id.lib_user_integral_create_time, true)
                }

                helper.getView<TextView>(R.id.lib_user_integral_create_time).visibility = View.VISIBLE
                helper.getView<TextView>(R.id.lib_user_integral_time).visibility = View.GONE

                if (item.remark.isNotEmpty()) {
                    helper.setText(R.id.lib_user_integral_remark, item.remark)
                    helper.getView<TextView>(R.id.lib_user_integral_remark).visibility = View.VISIBLE
                } else {
                    helper.getView<TextView>(R.id.lib_user_integral_remark).visibility = View.GONE
                }
            }
        } else if (0 == item.integralDetailStatus) {
            try {
                helper.setText(R.id.lib_user_integral_create_time, "交易完成时间：${tradeTimeFormat}")
            } catch (e: Exception) {
                e.printStackTrace()
            }
            if ("" == timeFormat) {
                helper.setVisible(R.id.lib_user_integral_time, false)
            } else {
                helper.setText(R.id.lib_user_integral_time, "预计生效时间：${timeFormat}")
                helper.setVisible(R.id.lib_user_integral_time, true)
            }

            helper.setText(R.id.lib_user_integral_remark, "如发生售后行为，积分将取消生效")
            helper.getView<TextView>(R.id.lib_user_integral_remark).visibility = View.VISIBLE
        }
    }

    /**
     * 处理积分原因
     */
    private fun dealRemark(helper: BaseViewHolder, item: IntegralListResponse.IntegralListBean) {
        helper.getView<TextView>(R.id.lib_user_integral_create_time).visibility = View.GONE
        if (item.remark.isNotEmpty()) {
            helper.setText(R.id.lib_user_integral_remark, item.remark)
            helper.getView<TextView>(R.id.lib_user_integral_remark).visibility = View.VISIBLE
        } else {
            helper.getView<TextView>(R.id.lib_user_integral_remark).visibility = View.GONE
        }
    }
}