package com.sisyphe.market.fragment.view.adapter

import android.content.Context
import android.graphics.Color
import android.os.CountDownTimer
import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.drawable.toDrawable
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.market.entity.MarketHomeSellEntity
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibMarketHomeSellItemBinding
import dagger.hilt.android.qualifiers.ActivityContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject


/**
 * 商城首页-营销（促销）活动楼层适配器
 */
class MarketHomeSellAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val mItems = mutableListOf<MarketHomeSellEntity>()

    private val countDownMap: SparseArray<CountDownTimer> = SparseArray()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketHomeSellItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ViewHolder) {
            val item = mItems[position]
            if (item.floorTitle.isNotEmpty()) {
                holder.binding.libMarketHomeSellItemTitle.text = item.floorTitle
                holder.binding.libMarketHomeSellItemTitle.visibility = View.VISIBLE
                holder.binding.libMarketHomeSellItemTitle.apply {
                    text = item.floorTitle
                    //字体颜色：WHITE：白色，BLACK：黑色，GREEN：绿色,可用值:WHITE,BLACK,GREEN
                    val textColor = when (item.fontColor) {
                        "BLACK" -> {
                            "#000000"
                        }

                        "WHITE" -> {
                            "#FFFFFF"
                        }

                        else -> {
                            "#046626"
                        }
                    }
                    setTextColor(Color.parseColor(textColor))
                    visibility = View.VISIBLE
                }
            } else {
                holder.binding.libMarketHomeSellItemTitle.visibility = View.INVISIBLE
            }

            //处理倒计时
            dealCountTime(holder, item.phaseDifferenceTimeStamp, position)

            val mAdapter = MarketHomeSellChildAdapter()
            holder.binding.libMarketHomeSellItemRecyclerView.apply {
                layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
                adapter = mAdapter
            }


            if (item.floorBackgroundStyle == "BACKGROUND_IMAGE") {
                holder.binding.libMarketHomeSellItemImageView.loadSrcImage(
                    url = item.floorBackgroundImage
                )
            } else {
                try {
                    holder.binding.libMarketHomeSellItemImageView.setImageDrawable(
                        Color.parseColor(item.floorColorValue).toDrawable()
                    )
                } catch (e: Exception) {
                    //后台有可能传空，会导致崩溃
                }
            }

            mAdapter.setData(item.goodsInfoList, item.floorTitle)

            holder.binding.libMarketHomeSellItemMoreLayout.setRepeatClickListener {
                //埋点处理
                trackLambda("OnlineStorePagePromoteAreaFloorAllButtonClick") {
                    buildJsonObject {
                        put("FloorName", item.floorTitle)
                    }
                }
                jumpPage(item)
            }
        }
    }

    private fun dealCountTime(holder: ViewHolder, diffStamp: Long, position: Int) {
        //将前一个缓存清除
        holder.countDownTimer?.cancel()
        if (diffStamp > 0) { //判断倒计时是否结束
            holder.countDownTimer = object : CountDownTimer(diffStamp, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    holder.binding.libMarketHomeSellItemTitleCountContainer.visibility = View.VISIBLE

                    holder.binding.libMarketHomeSellItemTitleCountDown.text =
                        getDayHourMinuteSecond(millisUntilFinished)
                }

                override fun onFinish() {
                    //倒计时结束
                    holder.binding.libMarketHomeSellItemTitleCountContainer.visibility = View.INVISIBLE
                    removeItem(position)
                }
            }.start()
            countDownMap.put(
                holder.binding.libMarketHomeSellItemTitleCountDown.hashCode(),
                holder.countDownTimer
            )
        } else {
            holder.binding.libMarketHomeSellItemTitleCountContainer.visibility =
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

        return if (day == 0L) {
            "$strHour:$strMinute:$strSecond"
        } else {
            "${day}天 $strHour:$strMinute:$strSecond"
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
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(items: MutableList<MarketHomeSellEntity>) {
        mItems.clear()
        if (items != null) {
            mItems.addAll(items)

            notifyDataSetChanged()
        }
    }

    private fun removeItem(position: Int) {
        mItems.removeAt(position)
        notifyItemRemoved(position)
    }

    private fun jumpPage(item: MarketHomeSellEntity) {
        // 页面跳转
        jumpNewAction(
            linkType = item.linkType,
            skipValue = item.skipValue,
            subSkipValue = item.subSkipValue,
            subSkipType = item.subSkipType,
            skipName = item.skipName,
            sourceName = "商城页",
        )
    }

    inner class ViewHolder(val binding: LibMarketHomeSellItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var countDownTimer: CountDownTimer? = null
    }
}