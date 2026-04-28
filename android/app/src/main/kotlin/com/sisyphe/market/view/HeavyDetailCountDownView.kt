package com.sisyphe.market.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.poseidon.Poseidon
import com.sisyphe.gaea.pojo.response.HeavyDetailPageResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketLayoutCountDownBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.intervalHeavyAggregate
import com.sisyphe.toolkit.roundPx
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.Timer
import kotlin.concurrent.timerTask

/**
 * 倒计时
 * 已开售不展示：  releaseTimeStamp <= 当前时间戳
 * 未开售有开售时间（倒计时）： releaseTimeStamp > 当前时间戳
 * 未开售无开售时间： releaseTimeStamp 为空
 *
 */
internal class HeavyDetailCountDownView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private var timer: Timer? = null

    private val binding =
        LibMarketLayoutCountDownBinding.inflate(LayoutInflater.from(context), this, true)

    @SuppressLint("DiscouragedApi")
    fun insert(heavyProductEntity: HeavyDetailPageResponse.HeavyDetailPageEntity) {
        val systemTimestamp = System.currentTimeMillis() + Poseidon.getLong(
            CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME,
            0L
        )
        val saleTimestamp = heavyProductEntity.releaseTimeStamp
        val backDrawable = if (heavyProductEntity.textColor == 1) {
            //白色
            R.drawable.lib_market_layout_count_down_ic_square_corner_white
        } else {
            R.drawable.lib_market_layout_count_down_ic_square_corner_black
        }

        //未开售无开售时间
        if (saleTimestamp == 0L) {
            visibility = View.GONE
        } else {
            Log.d(
                "HeavyDetailCountDownView",
                "saleTimestamp=$saleTimestamp --systemTimestamp=$systemTimestamp"
            )
            //已开售不展示
            if (saleTimestamp < systemTimestamp) {
                binding.libMarketLayoutCountDownSpecialTextContainer.visibility = View.GONE

                //显示倒计时
            } else if (saleTimestamp > systemTimestamp) {

                binding.libMarketLayoutCountDownSpecialTextDay.setBackgroundResource(backDrawable)
                binding.libMarketLayoutCountDownSpecialTextHour.setBackgroundResource(
                    backDrawable
                )
                binding.libMarketLayoutCountDownSpecialTextMinute.setBackgroundResource(backDrawable)
                binding.layoutCountDownSpecialTextSecond.setBackgroundResource(backDrawable)

                binding.libMarketLayoutCountDownSpecialTextContainer.visibility = View.VISIBLE

                var differenceTime = saleTimestamp - systemTimestamp
                if (null == timer) {
                    timer = Timer()
                }
                timer?.scheduleAtFixedRate(timerTask {
                    differenceTime -= 1000L
                    launch {
                        withContext(Dispatchers.Main) {
                            val interval = differenceTime.intervalHeavyAggregate()

                            val day = interval.day
                            binding.libMarketLayoutCountDownSpecialTextDay.apply {
                                text = String.format(Locale.CHINA, "%d", day)
//
                            }
                            if (day >= 100) {
                                binding.libMarketLayoutCountDownSpecialTextDay.apply {
                                    layoutParams = (this.layoutParams as LayoutParams).apply {
                                        setPadding(3.roundPx(), 0, 3.roundPx(), 0)
                                    }
                                }
                            } else {
                                binding.libMarketLayoutCountDownSpecialTextDay.apply {
                                    layoutParams = (this.layoutParams as LayoutParams).apply {
                                        setPadding(0, 0, 0, 0)
                                    }
                                }
                            }

                            val hour = interval.hour
                            if (hour in 0..9) {
                                binding.libMarketLayoutCountDownSpecialTextHour.text =
                                    String.format(Locale.CHINA, "0%d", hour)
                            } else {
                                binding.libMarketLayoutCountDownSpecialTextHour.text =
                                    String.format(Locale.CHINA, "%d", hour)
                            }

                            val minute = interval.minute
                            if (minute in 0..9) {
                                binding.libMarketLayoutCountDownSpecialTextMinute.text =
                                    String.format(Locale.CHINA, "0%d", minute)
                            } else {
                                binding.libMarketLayoutCountDownSpecialTextMinute.text =
                                    String.format(Locale.CHINA, "%d", minute)
                            }

                            val second = interval.second
                            if (second in 0..9) {
                                binding.layoutCountDownSpecialTextSecond.text =
                                    String.format(Locale.CHINA, "0%d", second)
                            } else {
                                binding.layoutCountDownSpecialTextSecond.text =
                                    String.format(Locale.CHINA, "%d", second)
                            }

                            binding.libMarketLayoutCountDownNormalText.visibility = GONE
                            binding.libMarketLayoutCountDownSpecialTextContainer.visibility =
                                VISIBLE
                        }
                    }
                }, 1000L, 1000L)


                val color = if (heavyProductEntity.textColor == 1) {
                    Color.parseColor("#CCFFFFFF")
                } else {
                    Color.parseColor("#CC000000")
                }

                val textColor= if (heavyProductEntity.textColor == 1) {
                    Color.parseColor("#CC000000")
                } else {
                    Color.parseColor("#CCFFFFFF")
                }

                binding.libMarketLayoutCountDownSpecialText.setTextColor(color)
                binding.libMarketLayoutCountDownSpecialTextDayUnit.setTextColor(color)
                binding.libMarketLayoutCountDownSpecialTextHourUnit.setTextColor(color)
                binding.libMarketLayoutCountDownSpecialTextMinuteUnit.setTextColor(color)

                binding.libMarketLayoutCountDownSpecialTextDay.setTextColor(textColor)
                binding.libMarketLayoutCountDownSpecialTextHour.setTextColor(textColor)
                binding.libMarketLayoutCountDownSpecialTextMinute.setTextColor(textColor)
                binding.layoutCountDownSpecialTextSecond.setTextColor(textColor)


                visibility = if (0 >= differenceTime) {
                    stop()
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
        }
    }


    fun destroy() {
        stop()
    }


    private fun stop() {
        timer?.cancel()
        timer?.purge()
        timer = null
    }

}