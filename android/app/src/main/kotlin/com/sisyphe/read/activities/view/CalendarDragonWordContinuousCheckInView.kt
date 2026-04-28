package com.sisyphe.read.activities.view

import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.text.Spannable
import android.text.style.ForegroundColorSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementContinuousResponse
import com.sisyphe.mobile.R
import com.sisyphe.read.activities.adapter.CalendarDragonWordContinuousCheckInAdapter
import com.sisyphe.mobile.databinding.LibReadLayoutCalendarDragonWordContinuousCheckInBinding
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Deprecated(
    message = "龙字签到页面于2024年12月31日废弃，2025年将启用新签到页面",
    replaceWith = ReplaceWith(
        expression = "CalendarContinuousCheckInView",
        imports = arrayOf("com.sisyphe.read.activities.view")
    ),
    level = DeprecationLevel.WARNING
)
@AndroidEntryPoint
class CalendarDragonWordContinuousCheckInView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context), CoroutineScope by MainScope() {

    private val binding = LibReadLayoutCalendarDragonWordContinuousCheckInBinding.inflate(LayoutInflater.from(context), this, true)

    @Inject
    lateinit var calendarDragonWordContinuousCheckInAdapter: CalendarDragonWordContinuousCheckInAdapter

    private var onVisibilityChangeListener: (Int) -> Unit = {}

    fun setOnVisibilityChangeListener(onVisibilityChangeListener: (Int) -> Unit) {
        this.onVisibilityChangeListener = onVisibilityChangeListener
    }

    init {
        onVisibilityChangeListener(View.GONE)

        with(binding.libReadLayoutCalendarDragonWordContinuousCheckInSchedule) {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = calendarDragonWordContinuousCheckInAdapter.apply {
                addItemDecoration(object : ItemDecoration() {
                    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                        super.getItemOffsets(outRect, view, parent, state)
                        when (parent.getChildAdapterPosition(view)) {
                            0 -> {
                                outRect.left = 10.roundPx()
                                outRect.right = 2.roundPx()
                            }

                            this@apply.itemCount - 1 -> {
                                outRect.left = 2.roundPx()
                                outRect.right = 10.roundPx()
                            }

                            else -> {
                                outRect.left = 2.roundPx()
                                outRect.right = 2.roundPx()
                            }
                        }
                    }
                })
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        requestCalendarDragonWordAchievementContinuous()
    }

    private fun requestCalendarDragonWordAchievementContinuous() {
        readViewModel.requestCalendarDragonWordAchievementContinuous().observe(activity) { response ->
            response?.response?.let {
                if (true == it.data?.checkCycleJson?.isNotEmpty() || true == it.data?.checkCycleJsonSignOff?.isNotEmpty()) {
                    renderBaseInfo(it.data)
                } else {
                    onVisibilityChangeListener(View.GONE)
                }
            }
        }
    }

    private fun renderBaseInfo(calendarDragonWordAchievementContinuousEntity: CalendarDragonWordAchievementContinuousResponse.CalendarDragonWordAchievementContinuousEntity?) {
        if (null != calendarDragonWordAchievementContinuousEntity) {
            if (calendarDragonWordAchievementContinuousEntity.checkCycleJsonSignOff.isNotEmpty()) {
                /* 断签 */
                binding.libReadLayoutCalendarDragonWordContinuousCheckInProgress.text = buildSpannedString {
                    append("连续点亮龙字", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    append(
                        "\u0020${calendarDragonWordAchievementContinuousEntity.checkCycleJsonSignOff.filter { 2 == it.isLitUp }.size}\u0020",
                        ForegroundColorSpan(Color.parseColor("#FFAA3D")),
                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                    )
                    append("天", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                }
                binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.visibility = View.VISIBLE
                binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.text = String.format("%s", "未成功")
                binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.setBackgroundResource(R.drawable.lib_read_ic_calendar_dragon_word_check_in_status_shape_failure)

                binding.libReadLayoutCalendarDragonWordContinuousCheckInTipsIcon.setImageResource(R.drawable.lib_read_layout_calendar_dragon_word_continuous_check_in_tips_failed_icon)
                binding.libReadLayoutCalendarDragonWordContinuousCheckInTipsIcon.visibility = View.VISIBLE

                binding.libReadLayoutCalendarDragonWordContinuousCheckTips.visibility = View.VISIBLE
                binding.libReadLayoutCalendarDragonWordContinuousCheckTips.text = String.format("%s", "连续点亮任务未成功，即将重新开启任务")
                binding.libReadLayoutCalendarDragonWordContinuousCheckProgressBar.visibility = View.VISIBLE
                binding.libReadLayoutCalendarDragonWordContinuousCheckTips.setTextColor(Color.parseColor("#E79522"))

                calendarDragonWordContinuousCheckInAdapter.insert(calendarDragonWordAchievementContinuousEntity.id, calendarDragonWordAchievementContinuousEntity.checkCycleJsonSignOff)

                if (calendarDragonWordAchievementContinuousEntity.checkCycleJson.isNotEmpty()) {
                    /* 断签重开 */
                    launch(Dispatchers.IO) {
                        delay(3000)
                        withContext(Dispatchers.Main) {
                            binding.libReadLayoutCalendarDragonWordContinuousCheckInProgress.text = buildSpannedString {
                                append("连续点亮龙字", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                                append(
                                    "\u0020${calendarDragonWordAchievementContinuousEntity.checkCycleJson.filter { 2 == it.isLitUp }.size}\u0020",
                                    ForegroundColorSpan(Color.parseColor("#FFAA3D")),
                                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                                )
                                append("天", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                            }

                            binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.visibility = View.VISIBLE
                            binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.text = String.format("%s", "进行中")
                            binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.setBackgroundResource(R.drawable.lib_read_ic_calendar_dragon_word_check_in_status_shape_in_progress)

                            binding.libReadLayoutCalendarDragonWordContinuousCheckInTipsIcon.visibility = View.GONE
                            binding.libReadLayoutCalendarDragonWordContinuousCheckTips.visibility = View.GONE
                            binding.libReadLayoutCalendarDragonWordContinuousCheckProgressBar.visibility = View.GONE

                            binding.libReadLayoutCalendarDragonWordContinuousCheckInCloseButton.visibility = View.INVISIBLE
                            binding.libReadLayoutCalendarDragonWordContinuousCheckInCloseButton.setOnClickListener { /* empty implementation */ }

                            calendarDragonWordContinuousCheckInAdapter.update(calendarDragonWordAchievementContinuousEntity.checkCycleJson)

                            if (1 == calendarDragonWordAchievementContinuousEntity.isNeedAlert) {
                                val displayValue = calendarDragonWordAchievementContinuousEntity.popUpDisplayValue
                                if (displayValue.isNotEmpty()) {
                                    context.toast("连续点亮龙字${calendarDragonWordAchievementContinuousEntity.day}天，已成功获得${displayValue}积分")
                                } else {
                                    context.toast("连续点亮龙字${calendarDragonWordAchievementContinuousEntity.day}天，已成功获得奖励")
                                }
                            }
                        }
                    }

                    onVisibilityChangeListener(View.VISIBLE)
                } else {
                    /* 活动结束 */
                    binding.libReadLayoutCalendarDragonWordContinuousCheckTips.text = String.format("%s", "连续点亮任务未成功，敬请期待后续活动")
                    binding.libReadLayoutCalendarDragonWordContinuousCheckTips.setTextColor(Color.parseColor("#E79522"))
                    binding.libReadLayoutCalendarDragonWordContinuousCheckTips.visibility = View.VISIBLE
                    binding.libReadLayoutCalendarDragonWordContinuousCheckProgressBar.visibility = View.GONE

                    binding.libReadLayoutCalendarDragonWordContinuousCheckInTipsIcon.setImageResource(R.drawable.lib_read_layout_calendar_dragon_word_continuous_check_in_tips_failed_icon)
                    binding.libReadLayoutCalendarDragonWordContinuousCheckInTipsIcon.visibility = View.VISIBLE

                    //TODO: 临时隐藏
                    binding.libReadLayoutCalendarDragonWordContinuousCheckInCloseButton.visibility = View.INVISIBLE
                    binding.libReadLayoutCalendarDragonWordContinuousCheckInCloseButton.setOnClickListener {
                        Poseidon.putBoolean(CommonConstant.SpKey.CALENDAR_DRAGON_ACHIEVEMENT_CLOSE_BUTTON_IS_SHOWN, false)
                        onVisibilityChangeListener(View.GONE)
                    }

                    if (Poseidon.getBoolean(CommonConstant.SpKey.CALENDAR_DRAGON_ACHIEVEMENT_CLOSE_BUTTON_IS_SHOWN, true)) {
                        onVisibilityChangeListener(View.VISIBLE)
                    } else {
                        onVisibilityChangeListener(View.GONE)
                    }
                }
            } else {
                if (1 == calendarDragonWordAchievementContinuousEntity.isNeedAlert) {
                    val displayValue = calendarDragonWordAchievementContinuousEntity.popUpDisplayValue
                    if (displayValue.isNotEmpty()) {
                        context.toast("连续点亮龙字${calendarDragonWordAchievementContinuousEntity.day}天，已成功获得${displayValue}积分")
                    } else {
                        context.toast("连续点亮龙字${calendarDragonWordAchievementContinuousEntity.day}天，已成功获得奖励")
                    }
                }

                binding.libReadLayoutCalendarDragonWordContinuousCheckInProgress.text = buildSpannedString {
                    append("连续点亮龙字", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    append("\u0020${calendarDragonWordAchievementContinuousEntity.day}\u0020", ForegroundColorSpan(Color.parseColor("#FFAA3D")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    append("天", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                }
                calendarDragonWordContinuousCheckInAdapter.insert(calendarDragonWordAchievementContinuousEntity.id, calendarDragonWordAchievementContinuousEntity.checkCycleJson)

                when (calendarDragonWordAchievementContinuousEntity.checkCycleState) {
                    1 -> {
                        /* 待完成 */
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInProgress.text = buildSpannedString {
                            append("连续点亮龙字", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                            append("\u0020${calendarDragonWordAchievementContinuousEntity.day}\u0020", ForegroundColorSpan(Color.parseColor("#FFAA3D")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                            append("天", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                        }

                        binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.visibility = View.VISIBLE
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.text = String.format("%s", "进行中")
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.setBackgroundResource(R.drawable.lib_read_ic_calendar_dragon_word_check_in_status_shape_in_progress)

                        binding.libReadLayoutCalendarDragonWordContinuousCheckInTipsIcon.visibility = View.GONE
                        binding.libReadLayoutCalendarDragonWordContinuousCheckTips.visibility = View.GONE
                        binding.libReadLayoutCalendarDragonWordContinuousCheckProgressBar.visibility = View.GONE

                        binding.libReadLayoutCalendarDragonWordContinuousCheckInCloseButton.visibility = View.INVISIBLE
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInCloseButton.setOnClickListener { /* empty implementation */ }

                        calendarDragonWordContinuousCheckInAdapter.insert(calendarDragonWordAchievementContinuousEntity.id, calendarDragonWordAchievementContinuousEntity.checkCycleJson)

                        onVisibilityChangeListener(View.VISIBLE)
                    }

                    2 -> {
                        /* 已成功 */
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInProgress.text = buildSpannedString {
                            append("连续点亮龙字", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                            append("\u0020${calendarDragonWordAchievementContinuousEntity.day}\u0020", ForegroundColorSpan(Color.parseColor("#FFAA3D")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                            append("天", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                        }

                        binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.visibility = View.VISIBLE
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.text = String.format("%s", "连签成功")
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.setBackgroundResource(R.drawable.lib_read_ic_calendar_dragon_word_check_in_status_shape_success)

                        binding.libReadLayoutCalendarDragonWordContinuousCheckTips.text = String.format("%s", "连续点亮任务成功，敬请期待后续活动")
                        binding.libReadLayoutCalendarDragonWordContinuousCheckTips.setTextColor(Color.parseColor("#046626"))
                        binding.libReadLayoutCalendarDragonWordContinuousCheckTips.visibility = View.VISIBLE
                        binding.libReadLayoutCalendarDragonWordContinuousCheckProgressBar.visibility = View.GONE

                        binding.libReadLayoutCalendarDragonWordContinuousCheckInTipsIcon.setImageResource(R.drawable.lib_read_ic_dragon_continuous_check_in_normal_checked_shape)
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInTipsIcon.visibility = View.VISIBLE

                        binding.libReadLayoutCalendarDragonWordContinuousCheckInCloseButton.visibility = View.INVISIBLE
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInCloseButton.setOnClickListener { /* empty implementation */ }

                        calendarDragonWordContinuousCheckInAdapter.insert(calendarDragonWordAchievementContinuousEntity.id, calendarDragonWordAchievementContinuousEntity.checkCycleJson)

                        onVisibilityChangeListener(View.VISIBLE)
                    }

                    3 -> {
                        /* 未成功 */
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInProgress.visibility = View.VISIBLE
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.visibility = View.VISIBLE
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.text = String.format("%s", "未成功")
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInStatus.setBackgroundResource(R.drawable.lib_read_ic_calendar_dragon_word_check_in_status_shape_failure)

                        binding.libReadLayoutCalendarDragonWordContinuousCheckTips.text = String.format("%s", "连续点亮任务未成功，敬请期待后续活动")
                        binding.libReadLayoutCalendarDragonWordContinuousCheckTips.setTextColor(Color.parseColor("#E79522"))
                        binding.libReadLayoutCalendarDragonWordContinuousCheckTips.visibility = View.VISIBLE
                        binding.libReadLayoutCalendarDragonWordContinuousCheckProgressBar.visibility = View.GONE

                        binding.libReadLayoutCalendarDragonWordContinuousCheckInTipsIcon.setImageResource(R.drawable.lib_read_layout_calendar_dragon_word_continuous_check_in_tips_failed_icon)
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInTipsIcon.visibility = View.VISIBLE

                        //TODO: 临时隐藏
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInCloseButton.visibility = View.INVISIBLE
                        binding.libReadLayoutCalendarDragonWordContinuousCheckInCloseButton.setOnClickListener {
                            Poseidon.putBoolean(CommonConstant.SpKey.CALENDAR_DRAGON_ACHIEVEMENT_CLOSE_BUTTON_IS_SHOWN, false)
                            onVisibilityChangeListener(View.GONE)
                        }

                        calendarDragonWordContinuousCheckInAdapter.insert(calendarDragonWordAchievementContinuousEntity.id, calendarDragonWordAchievementContinuousEntity.checkCycleJson)

                        if (Poseidon.getBoolean(CommonConstant.SpKey.CALENDAR_DRAGON_ACHIEVEMENT_CLOSE_BUTTON_IS_SHOWN, true)) {
                            onVisibilityChangeListener(View.VISIBLE)
                        } else {
                            onVisibilityChangeListener(View.GONE)
                        }
                    }
                }

                findPositionOfFirstNode(calendarDragonWordAchievementContinuousEntity.checkCycleJson)
            }
        }
    }

    /**
     * 从列表中找出第一个未点亮的节点位置并滚动到该位置
     */
    private fun findPositionOfFirstNode(accumulatedIlluminationInfoList: List<CalendarDragonWordAchievementContinuousResponse.CalendarDragonWordAchievementContinuousEntity.CheckCycleJson>) {
        Handler(Looper.getMainLooper()).postDelayed({
            val index = accumulatedIlluminationInfoList.indexOfFirst { 1 == it.isLitUp }
            if (0 <= index) {
                if (index + 6 <= accumulatedIlluminationInfoList.size - 1) {
                    binding.libReadLayoutCalendarDragonWordContinuousCheckInSchedule.smoothScrollToPosition(index + 6)
                } else {
                    binding.libReadLayoutCalendarDragonWordContinuousCheckInSchedule.smoothScrollToPosition(accumulatedIlluminationInfoList.size - 1)
                }
            }
        }, 500)
    }
}