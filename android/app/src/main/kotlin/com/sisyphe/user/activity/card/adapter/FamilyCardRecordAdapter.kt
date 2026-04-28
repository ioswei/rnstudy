package com.sisyphe.user.activity.card.adapter

import android.content.Context
import android.graphics.Color
import android.os.CountDownTimer
import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.QueryFamilyCardRecordListResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.mobile.databinding.LibUserAdapterFamilyCardRecordItemBinding


/**
 * 亲情卡-赠送记录
 */
class FamilyCardRecordAdapter(
    val context: Context,
    val block: (Int, QueryFamilyCardRecordListResponse.RecordBean, CountDownTimer?) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mItems = mutableListOf<QueryFamilyCardRecordListResponse.RecordBean>()
    private val countDownMap: SparseArray<CountDownTimer> = SparseArray()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val mainBinding = LibUserAdapterFamilyCardRecordItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(mainBinding)
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position >= mItems.size) {
            return
        }
        if (holder is ViewHolder) {
            holder.binding.libUserAdapterFamilyCardRecordItemBtn2.visibility = View.GONE
            holder.binding.libUserAdapterFamilyCardRecordItemBtn1.visibility = View.GONE
            holder.binding.libUserAdapterFamilyCardRecordItemLimitName.visibility = View.GONE
            holder.binding.libUserAdapterFamilyCardRecordItemLimitValue.visibility = View.GONE

            holder.binding.libUserAdapterFamilyCardRecordItemOff.visibility = View.GONE

            val item = mItems[position]
            holder.binding.libUserAdapterFamilyCardRecordItemTitlePhone.text = item.encryptPhone

            if (item.dailyLimitAmount > 0) {
                holder.binding.libUserAdapterFamilyCardRecordItemLimitName.visibility = View.VISIBLE
                holder.binding.libUserAdapterFamilyCardRecordItemLimitValue.apply {
                    visibility = View.VISIBLE
                    text = String.format("%.2f", item.dailyLimitAmount)
                }
            } else {
                holder.binding.libUserAdapterFamilyCardRecordItemLimitName.visibility = View.GONE
                holder.binding.libUserAdapterFamilyCardRecordItemLimitValue.visibility = View.GONE
            }

            when (item.status) {
                1 -> {
                    holder.binding.libUserAdapterFamilyCardRecordItemTitleStatus.apply {
                        text = "已领取"
                        setTextColor(Color.parseColor("#046626"))
                    }
                    holder.binding.libUserAdapterFamilyCardRecordItemBtn2.apply {
                        visibility = if (item.isWriteOff) {
                            holder.binding.libUserAdapterFamilyCardRecordItemOff.visibility = View.VISIBLE
                            View.GONE
                        } else {
                            holder.binding.libUserAdapterFamilyCardRecordItemOff.visibility = View.GONE
                            View.VISIBLE
                        }
                        text = "查看详情"
                    }

                    holder.binding.libUserAdapterFamilyCardRecordItemTimeName.text = "领取时间："
                    holder.binding.libUserAdapterFamilyCardRecordItemTimeValue.text = item.pickUpDateTime
                }

                2 -> {
                    holder.binding.libUserAdapterFamilyCardRecordItemTitleStatus.apply {
                        text = "待领取"
                        setTextColor(Color.parseColor("#D7A462"))
                    }

                    holder.binding.libUserAdapterFamilyCardRecordItemBtn1.apply {
                        visibility = View.VISIBLE
                        text = "取消赠送"
                    }

                    holder.binding.libUserAdapterFamilyCardRecordItemBtn2.apply {
                        visibility = View.VISIBLE
                        text = "再次分享"
                    }

                    holder.binding.libUserAdapterFamilyCardRecordItemTimeName.text = "领取有效期："
                    dealCountTime(holder, item.expirationTimeStamp)
                }

                3 -> {
                    holder.binding.libUserAdapterFamilyCardRecordItemTitleStatus.apply {
                        text = "过期未领取"
                        setTextColor(Color.parseColor("#999999"))
                    }

                    holder.binding.libUserAdapterFamilyCardRecordItemBtn2.apply {
                        visibility = View.VISIBLE
                        text = "重新赠送"
                    }

                    holder.binding.libUserAdapterFamilyCardRecordItemTimeName.text = "过期时间："
                    holder.binding.libUserAdapterFamilyCardRecordItemTimeValue.text = item.expireDateTime
                }
            }

            holder.binding.libUserAdapterFamilyCardRecordItemBtn1.setRepeatClickListener {
                //取消赠送（弹窗确认）
                block.invoke(1, item, holder.countDownTimer)
            }
            holder.binding.libUserAdapterFamilyCardRecordItemBtn2.setRepeatClickListener {
                when (item.status) {
                    1 -> {
                        // 查看详情，亲情卡详情
                        ARouter.getInstance().build(Router.ActivityScope.familyCardDetails)
                            .withString(CommonConstant.BundleKey.STORED_VALUE_CARD_ID, item.certificateCode)
                            .navigation()

                    }

                    2 -> {
                        //再次分享
                        block.invoke(2, item, null)

                    }

                    3 -> {
                        //重新赠送
                        block.invoke(3, item, null)
                    }
                }
            }

            holder.itemView.setOnLongClickListener { //删除（弹窗确认）
                if (item.status != 2) {
                    //可删除状态为已领取与过期的记录，待领取记录无法删除，删除该状态时，弹出无法删除的 toast。
                    block.invoke(0, item, null)
                }
                false
            }
        }

    }

    private fun dealCountTime(holder: ViewHolder, diffStamp: Long) {
        //将前一个缓存清除
        holder.countDownTimer?.cancel()
        if (diffStamp > 0) { //判断倒计时是否结束
            holder.countDownTimer = object : CountDownTimer(diffStamp, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    holder.binding.libUserAdapterFamilyCardRecordItemTimeName.visibility =
                        View.VISIBLE
                    holder.binding.libUserAdapterFamilyCardRecordItemTimeValue.visibility =
                        View.VISIBLE

                    holder.binding.libUserAdapterFamilyCardRecordItemTimeValue.text =
                        getDayHourMinuteSecond(millisUntilFinished)
                }

                override fun onFinish() {
                    //倒计时结束
                    holder.binding.libUserAdapterFamilyCardRecordItemTimeName.visibility =
                        View.INVISIBLE
                    holder.binding.libUserAdapterFamilyCardRecordItemTimeValue.visibility =
                        View.INVISIBLE
                }
            }.start()
            countDownMap.put(
                holder.binding.libUserAdapterFamilyCardRecordItemTimeValue.hashCode(),
                holder.countDownTimer
            )
        } else {
            holder.binding.libUserAdapterFamilyCardRecordItemTimeName.visibility =
                View.INVISIBLE
            holder.binding.libUserAdapterFamilyCardRecordItemTimeValue.visibility =
                View.INVISIBLE
        }
    }

    /**
     * 将毫秒数换算成 1天 00：00:00 形式
     */
    fun getDayHourMinuteSecond(time: Long): String {
        val ss = 1000
        val mi = ss * 60
        val hh = mi * 60
        val dd = hh * 24
        val day = time / dd
        val hour = (time - day * dd) / hh
        val minute = (time - day * dd - hour * hh) / mi
        val second = (time - day * dd - hour * hh - minute * mi) / ss

        val strHour = if (hour < 10) "0$hour" else "" + hour
        val strMinute = if (minute < 10) "0$minute" else "" + minute
        val strSecond = if (second < 10) "0$second" else "" + second

        return if (day > 0) {
            "${day}天 $strHour:$strMinute:$strSecond"
        } else {
            "$strHour:$strMinute:$strSecond"
        }
    }

    /**
     * 清空资源
     */
    fun cancelAllTimers() {
        if (countDownMap == null) {
            return
        }
        var i = 0
        val length = countDownMap.size()
        while (i < length) {
            val cdt = countDownMap[countDownMap.keyAt(i)]
            cdt?.cancel()
            i++
        }
    }

    /**
     * 普通手机号脱敏
     */
    private fun String.desensitization(): String {
        if (this.trim() == "") {
            return ""
        }
        val sb = StringBuilder()
        sb.append(this.subSequence(0, 3))
        for (i in 0 until this.length - 7) {
            sb.append("*")
        }
        sb.append(this.substring(this.length - 4))
        return sb.toString()
    }


    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(items: MutableList<QueryFamilyCardRecordListResponse.RecordBean>) {
        cancelAllTimers()
        mItems.clear()
        mItems.addAll(items)
        notifyDataSetChanged()
    }


    inner class ViewHolder(val binding: LibUserAdapterFamilyCardRecordItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var countDownTimer: CountDownTimer? = null
    }

}