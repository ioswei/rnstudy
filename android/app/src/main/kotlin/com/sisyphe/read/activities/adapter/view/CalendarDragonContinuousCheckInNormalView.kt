package com.sisyphe.read.activities.adapter.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementContinuousResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadLayoutCalendarDragonContinuousCheckInNormalBinding
import com.sisyphe.toolkit.toast

@Deprecated(
    message = "龙字签到页面于2024年12月31日废弃，2025年将启用新签到页面",
    replaceWith = ReplaceWith(
        expression = "CalendarContinuousCheckInNormalView",
        imports = arrayOf("com.sisyphe.read.activities.adapter.view")
    ),
    level = DeprecationLevel.WARNING
)
class CalendarDragonContinuousCheckInNormalView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibReadLayoutCalendarDragonContinuousCheckInNormalBinding.inflate(LayoutInflater.from(context), this, true)

    fun insert(checkCycleJson: CalendarDragonWordAchievementContinuousResponse.CalendarDragonWordAchievementContinuousEntity.CheckCycleJson) {
        when (checkCycleJson.isLitUp) {
            1 -> {
                binding.libReadLayoutCalendarDragonContinuousCheckInNormalTopView.setBackgroundResource(R.drawable.lib_read_ic_dragon_continuous_check_in_unchecked_bg_shape)

                if (checkCycleJson.integral.isNotEmpty() && "0" != checkCycleJson.integral) {
                    binding.libReadLayoutCalendarDragonContinuousCheckInNormalIcon.text = String.format("+%s", checkCycleJson.integral)
                } else {
                    binding.libReadLayoutCalendarDragonContinuousCheckInNormalIcon.text = String.format("%s", "")
                }
                binding.libReadLayoutCalendarDragonContinuousCheckInNormalIcon.setBackgroundResource(R.mipmap.lib_read_ic_dragon_continuous_check_in_normal_unchecked_shape)

                binding.libReadLayoutCalendarDragonContinuousCheckInNormalDay.text = String.format("第%s天", checkCycleJson.ruleId)
                binding.libReadLayoutCalendarDragonContinuousCheckInNormalDay.setTextColor(Color.parseColor("#6A4B0B"))

                binding.libReadLayoutCalendarDragonContinuousCheckInNormalDate.text = String.format("%s", checkCycleJson.dateToBeIlluminated)

                binding.root.setOnClickListener {
                    context.toast("请先点亮龙字再领取福利")
                }
            }

            2 -> {
                binding.libReadLayoutCalendarDragonContinuousCheckInNormalTopView.setBackgroundResource(R.drawable.lib_read_ic_dragon_continuous_check_in_checked_bg_shape)

                binding.libReadLayoutCalendarDragonContinuousCheckInNormalIcon.text = String.format("%s", "")
                binding.libReadLayoutCalendarDragonContinuousCheckInNormalIcon.setBackgroundResource(R.mipmap.lib_read_ic_dragon_continuous_check_in_normal_checked_shape)

                binding.libReadLayoutCalendarDragonContinuousCheckInNormalDay.text = String.format("%s", "已点亮")
                binding.libReadLayoutCalendarDragonContinuousCheckInNormalDay.setTextColor(Color.parseColor("#999999"))

                binding.libReadLayoutCalendarDragonContinuousCheckInNormalDate.text = String.format("%s", checkCycleJson.dateToBeIlluminated)

                binding.root.setOnClickListener {
                    context.toast("福利已领取，请在阅历主页领取记录进行查看")
                }
            }

            3 -> {
                binding.libReadLayoutCalendarDragonContinuousCheckInNormalTopView.setBackgroundResource(R.drawable.lib_read_ic_dragon_continuous_check_in_checked_bg_shape)

                binding.libReadLayoutCalendarDragonContinuousCheckInNormalIcon.text = String.format("%s", "")
                binding.libReadLayoutCalendarDragonContinuousCheckInNormalIcon.setBackgroundResource(R.drawable.lib_read_ic_dragon_continuous_check_in_normal_failed_shape)

                binding.libReadLayoutCalendarDragonContinuousCheckInNormalDay.text = String.format("%s", "未点亮")
                binding.libReadLayoutCalendarDragonContinuousCheckInNormalDay.setTextColor(Color.parseColor("#999999"))

                binding.libReadLayoutCalendarDragonContinuousCheckInNormalDate.text = String.format("%s", checkCycleJson.dateToBeIlluminated)

                binding.root.setOnClickListener {
                    context.toast("点亮未成功，再接再厉")
                }
            }
        }

    }
}