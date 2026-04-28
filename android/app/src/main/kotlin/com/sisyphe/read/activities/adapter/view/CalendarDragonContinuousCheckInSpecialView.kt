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
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementContinuousResponse
import com.sisyphe.gaea.pojo.response.CalendarEasterEggResponse
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.read.activities.dialog.BufferingDialog
import com.sisyphe.read.activities.dialog.CalendarEasterEggDialog
import com.sisyphe.mobile.databinding.LibReadLayoutCalendarDragonContinuousCheckInSpecialBinding
import com.sisyphe.toolkit.toast

@Deprecated(
    message = "龙字签到页面于2024年12月31日废弃，2025年将启用新签到页面",
    replaceWith = ReplaceWith(
        expression = "CalendarContinuousCheckInSpecialView",
        imports = arrayOf("com.sisyphe.read.activities.adapter.view")
    ),
    level = DeprecationLevel.WARNING
)
class CalendarDragonContinuousCheckInSpecialView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibReadLayoutCalendarDragonContinuousCheckInSpecialBinding.inflate(LayoutInflater.from(context), this, true)

    fun insert(id: Int, checkCycleJson: CalendarDragonWordAchievementContinuousResponse.CalendarDragonWordAchievementContinuousEntity.CheckCycleJson) {
        when (checkCycleJson.isLitUp) {
            1 -> {
                /* 待点亮 */
                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialTopView.setBackgroundResource(R.drawable.lib_read_ic_dragon_continuous_check_in_unchecked_bg_shape)

                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialEasterEgg.visibility = View.VISIBLE

                val specialNodeText = checkCycleJson.specialNodesText
                if (specialNodeText.isNotEmpty()) {
                    binding.libReadLayoutCalendarDragonContinuousCheckInSpecialEasterEgg.visibility = View.VISIBLE
                } else {
                    binding.libReadLayoutCalendarDragonContinuousCheckInSpecialEasterEgg.visibility = View.INVISIBLE
                }
                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialEasterEgg.text = String.format("%s", specialNodeText)

                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialIcon.loadSrcImage(
                    url = checkCycleJson.unclaimedImgUrl,
                    errorResource = R.mipmap.lib_read_ic_dragon_continuous_check_in_special_easter_egg_closed_shape
                )

                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialDay.text = String.format("第%s天", checkCycleJson.ruleId)
                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialDay.setTextColor(Color.parseColor("#6A4B0B"))

                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialDate.text = String.format("%s", checkCycleJson.dateToBeIlluminated)

                binding.root.setOnClickListener {
                    context.toast("请先点亮龙字再领取福利")
                }
            }

            2 -> {
                /* 已点亮 */
                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialTopView.setBackgroundResource(R.drawable.lib_read_ic_dragon_continuous_check_in_checked_bg_shape)

                if (1 == checkCycleJson.isRewardReceived) {
                    /* 已领取 */
                    binding.libReadLayoutCalendarDragonContinuousCheckInSpecialEasterEgg.visibility = View.INVISIBLE
                    binding.libReadLayoutCalendarDragonContinuousCheckInSpecialIcon.loadSrcImage(
                        url = checkCycleJson.receivedImgUrl,
                        errorResource = R.mipmap.lib_read_ic_dragon_continuous_check_in_special_easter_egg_opened_shape
                    )
                    binding.root.setOnClickListener {
                        context.toast("福利已领取，请在阅历主页领取记录进行查看")
                    }
                } else if (2 == checkCycleJson.isRewardReceived) {
                    /* 未领取 */
                    binding.libReadLayoutCalendarDragonContinuousCheckInSpecialEasterEgg.visibility = View.VISIBLE
                    binding.libReadLayoutCalendarDragonContinuousCheckInSpecialEasterEgg.text = String.format("%s", "立即领取")

                    binding.libReadLayoutCalendarDragonContinuousCheckInSpecialIcon.loadSrcImage(
                        url = checkCycleJson.unclaimedImgUrl,
                        errorResource = R.mipmap.lib_read_ic_dragon_continuous_check_in_special_easter_egg_closed_shape
                    )

                    binding.root.setRepeatClickListener {
                        if (1 != checkCycleJson.isRewardReceived) {
                            BufferingDialog.open(activity.supportFragmentManager)
                            /* 领取操作 */
                            openBox(id = id, ruleId = checkCycleJson.ruleId) {
                                /* 领取后将状态改成已领取并刷新样式 */
                                checkCycleJson.isRewardReceived = 1
                                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialEasterEgg.visibility = View.INVISIBLE

                                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialIcon.loadSrcImage(
                                    url = checkCycleJson.receivedImgUrl,
                                    errorResource = R.mipmap.lib_read_ic_dragon_continuous_check_in_special_easter_egg_opened_shape
                                )

                            }
                        }
                    }
                }

                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialDay.text = String.format("%s", "已点亮")
                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialDay.setTextColor(Color.parseColor("#999999"))

                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialDate.text = String.format("%s", checkCycleJson.dateToBeIlluminated)
            }

            3 -> {
                /* 未点亮 */
                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialTopView.setBackgroundResource(R.drawable.lib_read_ic_dragon_continuous_check_in_checked_bg_shape)

                val specialNodeText = checkCycleJson.specialNodesText
                if (specialNodeText.isNotEmpty()) {
                    binding.libReadLayoutCalendarDragonContinuousCheckInSpecialEasterEgg.visibility = View.VISIBLE
                } else {
                    binding.libReadLayoutCalendarDragonContinuousCheckInSpecialEasterEgg.visibility = View.INVISIBLE
                }
                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialEasterEgg.text = String.format("%s", specialNodeText)

                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialIcon.loadSrcImage(
                    url = checkCycleJson.notIlluminatedImgUrl,
                    errorResource = R.mipmap.lib_read_ic_dragon_continuous_check_in_special_easter_egg_expired_shape
                )

                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialDay.text = String.format("%s", "未点亮")
                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialDay.setTextColor(Color.parseColor("#999999"))

                binding.libReadLayoutCalendarDragonContinuousCheckInSpecialDate.text = String.format("%s", checkCycleJson.dateToBeIlluminated)

                binding.root.setOnClickListener {
                    context.toast("点亮未成功，再接再厉")
                }
            }
        }
    }

    private fun openBox(id: Int, ruleId: Int, block: () -> Unit = {}) {
        readViewModel.openContinuousCheckInEasterEgg(OpenCheckInEasterEggRequest(id = id, ruleId = ruleId)).observe(activity) { response ->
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