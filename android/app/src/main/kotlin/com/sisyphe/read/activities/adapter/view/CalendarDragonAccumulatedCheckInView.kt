package com.sisyphe.read.activities.adapter.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.request.OpenCheckInEasterEggRequest
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementAccumulatedResponse
import com.sisyphe.gaea.pojo.response.CalendarEasterEggResponse
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.read.activities.dialog.BufferingDialog
import com.sisyphe.read.activities.dialog.CalendarEasterEggDialog
import com.sisyphe.mobile.databinding.LibReadLayoutDragonWordAccumulatedCheckInBinding
import com.sisyphe.toolkit.toast

@Deprecated(
    message = "龙字签到页面于2024年12月31日废弃，2025年将启用新签到页面",
    replaceWith = ReplaceWith(
        expression = "CalendarAccumulatedCheckInView",
        imports = arrayOf("com.sisyphe.read.activities.adapter.view")
    ),
    level = DeprecationLevel.WARNING
)
class CalendarDragonAccumulatedCheckInView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibReadLayoutDragonWordAccumulatedCheckInBinding.inflate(LayoutInflater.from(context), this, true)

    fun insert(id: Int, accumulatedLightingEntity: CalendarDragonWordAchievementAccumulatedResponse.CalendarDragonWordAchievementAccumulatedEntity.AccumulatedLightingEntity) {
        binding.libReadLayoutDragonWordAccumulatedCheckInNumber.text = String.format("%d龙字", accumulatedLightingEntity.accumulatedLightingTimes)

        when (accumulatedLightingEntity.isReceive) {
            0 -> {
                binding.libReadLayoutDragonWordAccumulatedCheckInIcon.loadSrcImage(
                    url = accumulatedLightingEntity.unclaimedImgUrl,
                    errorResource = R.mipmap.lib_read_ic_dragon_continuous_check_in_special_easter_egg_closed_shape
                )
                binding.libReadLayoutDragonWordAccumulatedCheckInNumber.setTextColor(Color.parseColor("#6A4B0B"))
                binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.visibility = View.INVISIBLE
                binding.root.setOnClickListener {
                    context.toast("请先点亮龙字再领取福利")
                }
            }

            1 -> {

                binding.libReadLayoutDragonWordAccumulatedCheckInIcon.loadSrcImage(
                    url = accumulatedLightingEntity.unclaimedImgUrl,
                    errorResource = R.mipmap.lib_read_ic_dragon_continuous_check_in_special_easter_egg_closed_shape
                )

                binding.libReadLayoutDragonWordAccumulatedCheckInNumber.setTextColor(Color.parseColor("#6A4B0B"))
                binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.visibility = View.VISIBLE
                binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.text = String.format("%s", "立即领取")
                binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.setTextColor(Color.WHITE)
                binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.setBackgroundResource(R.drawable.lib_read_ic_dragon_continuous_check_in_special_easter_egg_shape)
                binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.setRepeatClickListener {
                    if (2 != accumulatedLightingEntity.isReceive) {
                        BufferingDialog.open(activity.supportFragmentManager)
                        /* 领取操作 */
                        openBox(id = id, ruleId = accumulatedLightingEntity.ruleId) {
                            /* 领取成功后将本地状态改成已领取并刷新页面 */
                            accumulatedLightingEntity.isReceive = 2
                            binding.libReadLayoutDragonWordAccumulatedCheckInIcon.loadSrcImage(
                                url = accumulatedLightingEntity.receivedImgUrl,
                                errorResource = R.mipmap.lib_read_ic_dragon_continuous_check_in_special_easter_egg_opened_shape
                            )
                            binding.libReadLayoutDragonWordAccumulatedCheckInNumber.setTextColor(Color.parseColor("#7A7A7A"))

                            binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.visibility = View.VISIBLE
                            binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.text = String.format("%s", "已领取")
                            binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.setTextColor(Color.parseColor("#7A7A7A"))
                            binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.setBackgroundResource(R.drawable.lib_read_ic_dragon_continuous_check_in_special_easter_egg_received_shape)
                        }
                    }
                }
            }

            2 -> {
                binding.libReadLayoutDragonWordAccumulatedCheckInIcon.loadSrcImage(
                    url = accumulatedLightingEntity.receivedImgUrl,
                    errorResource = R.mipmap.lib_read_ic_dragon_continuous_check_in_special_easter_egg_opened_shape
                )
                binding.libReadLayoutDragonWordAccumulatedCheckInNumber.setTextColor(Color.parseColor("#7A7A7A"))

                binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.visibility = View.VISIBLE
                binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.text = String.format("%s", "已领取")
                binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.setTextColor(Color.parseColor("#7A7A7A"))
                binding.libReadLayoutDragonWordAccumulatedCheckInReceiveButton.setBackgroundResource(R.drawable.lib_read_ic_dragon_continuous_check_in_special_easter_egg_received_shape)
                binding.root.setOnClickListener {
                    context.toast("福利已领取，请在阅历主页领取记录进行查看")
                }
            }
        }
    }

    private fun openBox(id: Int, ruleId: Int, block: () -> Unit = {}) {
        readViewModel.openAccumulatedCheckInEasterEgg(OpenCheckInEasterEggRequest(id = id, ruleId = ruleId)).observe(activity) { response ->
            BufferingDialog.close()
            response?.response?.let {
                openEasterEggDialog(it.data)
                block()
            }
        }
    }

    private fun openEasterEggDialog(calendarEasterEggEntity: CalendarEasterEggResponse.CalendarEasterEggEntity) {
        CalendarEasterEggDialog(calendarEasterEggEntity = calendarEasterEggEntity).open(activity.supportFragmentManager)
    }
}