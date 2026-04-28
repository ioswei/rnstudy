package com.sisyphe.user.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.icu.text.SimpleDateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.user.response.GiftRecord
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.toolkit.TimeUtil
import com.sisyphe.mobile.databinding.LibUserActivityGiftRecordItemBinding
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 赠送记录列表
 */
class GiftRecordAdapter(val block: (Int, GiftRecord) -> Unit) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var fragmentManager: FragmentManager? = null

    private var mRecordBeans: MutableList<GiftRecord> = mutableListOf()
    private var context: Context? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        context = parent.context
        val itemBinding = LibUserActivityGiftRecordItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(itemBinding)
    }

    @SuppressLint("Range")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (mRecordBeans.size <= 0) return
        if (holder is ViewHolder) {
            val bean = mRecordBeans[position]
            //显示记录名称
            val visibleName = bean.memberCouponInfoDTO?.visibleName
            //赠送时间
            val giftTime = bean.sendTime
            //领取时间
            val receiveTime = bean.receiveTime
            //领取人
            val receiveUserName = bean.receiveUserName
            //状态
            val donateStatus = bean.donateStatus


            holder.binding.libUserActivityGiftRecordItemName.text = visibleName
            holder.binding.libUserActivityGiftRecordItemGiftTimeValue.text = "$giftTime"
            holder.binding.libUserActivityGiftRecordItemGiftPersonalContainer.visibility = View.GONE
            holder.binding.libUserActivityGiftRecordItemGiftBtn.visibility = View.GONE
            holder.binding.libUserActivityGiftRecordItemGiftShare.apply {
                setRepeatClickListener {
                    // 再次分享
                    block.invoke(0, bean)
                }
            }
            holder.binding.libUserActivityGiftRecordItemGiftCancel.apply {
                setRepeatClickListener {
                    // 取消赠送
                    block.invoke(1, bean)
                }
            }

            when (donateStatus) {
                "DONATE_RECEIVE" -> {
                    //待领取
                    holder.binding.libUserActivityGiftRecordItemStatus.apply {
                        setTextColor(Color.parseColor("#D7A462"))
                        text = "未领取"
                    }
                    holder.binding.libUserActivityGiftRecordItemGiftBtn.visibility = View.VISIBLE
                }

                "DONATE_CANCEL" -> {
                    //已取消
                    holder.binding.libUserActivityGiftRecordItemStatus.apply {
                        setTextColor(Color.parseColor("#999999"))
                        text = "已取消赠送"
                    }
                }

                "DONATE_SUCCESS" -> {
                    //已赠送(已领取)
                    holder.binding.libUserActivityGiftRecordItemGiftPersonalContainer.visibility = View.VISIBLE
                    holder.binding.libUserActivityGiftRecordItemGiftPersonalValue.text = "$receiveUserName"

                    val receiveDate = TimeUtil.getDateFromDate2(receiveTime, TimeUtil.MYYYY_MM_DD_FORMAT)

                    holder.binding.libUserActivityGiftRecordItemGiftPersonalTime.text = "$receiveDate 领取"

                    holder.binding.libUserActivityGiftRecordItemStatus.apply {
                        setTextColor(Color.parseColor("#999999"))
                        text = "已领取"
                    }
                }

                "EXPIRED" -> {
                    //已过期(超时未领取)
                    holder.binding.libUserActivityGiftRecordItemStatus.apply {
                        setTextColor(Color.parseColor("#999999"))
                        text = "超时未领取，已取消"
                    }
                }
            }

        }
    }

    override fun getItemCount(): Int {
        return mRecordBeans.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }


    fun refresh(
        recordBeans: MutableList<GiftRecord>,
        supportFragmentManager: FragmentManager
    ) {
        fragmentManager = supportFragmentManager
        mRecordBeans.clear()
        mRecordBeans.addAll(recordBeans)
        notifyDataSetChanged()
    }

    fun add(recordBeans: MutableList<GiftRecord>) {
        mRecordBeans.addAll(recordBeans)
        notifyDataSetChanged()
    }

    inner class ViewHolder(var binding: LibUserActivityGiftRecordItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}