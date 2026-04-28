package com.sisyphe.read.activities.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.text.Spannable
import android.text.style.ForegroundColorSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.widget.card.CardView
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementAccumulatedResponse
import com.sisyphe.read.activities.adapter.CalendarDragonWordAccumulatedCheckInAdapter
import com.sisyphe.mobile.databinding.LibReadLayoutCalendarDragonWordAccumulatedCheckInBinding
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@Deprecated(
    message = "龙字签到页面于2024年12月31日废弃，2025年将启用新签到页面",
    replaceWith = ReplaceWith(
        expression = "CalendarAccumulatedCheckInView",
        imports = arrayOf("com.sisyphe.read.activities.view")
    ),
    level = DeprecationLevel.WARNING
)
@AndroidEntryPoint
class CalendarDragonWordAccumulatedCheckInView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : CardView(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibReadLayoutCalendarDragonWordAccumulatedCheckInBinding.inflate(LayoutInflater.from(context), this)

    @Inject
    lateinit var calendarDragonWordAccumulatedCheckInAdapter: CalendarDragonWordAccumulatedCheckInAdapter

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {

        }

        cardElevation = 8.px()
        radius = 8.px()
        useCompatPadding = true
        setCardBackgroundColor(Color.WHITE)

        val paint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.FILL
        }

        with(binding.libReadLayoutCalendarDragonWordAccumulatedCheckInSchedule) {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = calendarDragonWordAccumulatedCheckInAdapter.apply {
                addItemDecoration(object : RecyclerView.ItemDecoration() {
                    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                        super.getItemOffsets(outRect, view, parent, state)
                        when (parent.getChildAdapterPosition(view)) {
                            0 -> {
                                outRect.left = 15.roundPx()
                                outRect.right = 12.roundPx()
                            }

                            this@apply.itemCount - 1 -> {
                                outRect.left = 12.roundPx()
                                outRect.right = 15.roundPx()
                            }

                            else -> {
                                outRect.left = 12.roundPx()
                                outRect.right = 12.roundPx()
                            }
                        }
                    }

                    override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
                        super.onDraw(c, parent, state)
                        val adapter = parent.adapter as CalendarDragonWordAccumulatedCheckInAdapter
                        val top = parent.paddingTop

                        for (i in 1 until parent.childCount) {
                            val child = parent.getChildAt(i)
                            val params = child.layoutParams as RecyclerView.LayoutParams
                            val left = child.left + params.leftMargin

                            val realPosition = parent.getChildAdapterPosition(child)

                            val rect = RectF(left - 24.px() - 6.px(), top + 18.px(), left + 6.px(), top + 20.px())
                            if (0 == adapter.arrayList[realPosition].isReceive) {
                                c.drawRoundRect(rect, 1f.px(), 1f.px(), paint.apply { color = Color.parseColor("#E6E6E6") })
                            } else {
                                c.drawRoundRect(rect, 1f.px(), 1f.px(), paint.apply { color = Color.parseColor("#FF573F") })
                            }
                        }
                    }
                })
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        requestCalendarDragonWordAchievementAccumulated()
    }

    private fun requestCalendarDragonWordAchievementAccumulated() {
        readViewModel.requestCalendarDragonWordAchievementAccumulated().observe(activity) { response ->
            response?.response?.let {
                visibility = if (true == it.data?.accumulatedIlluminationInfoList?.isEmpty()) {
                    View.GONE
                } else {
                    render(it.data)
                    View.VISIBLE
                }
            }
        }
    }

    private fun render(calendarDragonWordAchievementAccumulatedEntity: CalendarDragonWordAchievementAccumulatedResponse.CalendarDragonWordAchievementAccumulatedEntity?) {
        if (null != calendarDragonWordAchievementAccumulatedEntity) {
            binding.libReadLayoutCalendarDragonWordAccumulatedCheckInProgress.text = buildSpannedString {
                append("累计点亮", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                append(
                    "\u0020${calendarDragonWordAchievementAccumulatedEntity.number}\u0020",
                    ForegroundColorSpan(Color.parseColor("#FFAA3D")),
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                )
                append("个龙字", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            }

            val targetNode = calendarDragonWordAchievementAccumulatedEntity.accumulatedIlluminationInfoList.find { 0 == it.isReceive }
            if (null != targetNode && 0 < targetNode.accumulatedLightingTimes) {
                val escapeCount = targetNode.accumulatedLightingTimes - calendarDragonWordAchievementAccumulatedEntity.number
                binding.libReadLayoutCalendarDragonWordAccumulatedCheckInRemaining.text = String.format("再点亮%d个龙字，开启下一个神秘福利", escapeCount)

                binding.libReadLayoutCalendarDragonWordAccumulatedCheckInRemaining.visibility = View.VISIBLE
            } else {
                binding.libReadLayoutCalendarDragonWordAccumulatedCheckInRemaining.visibility = View.INVISIBLE
            }

            calendarDragonWordAccumulatedCheckInAdapter.insert(calendarDragonWordAchievementAccumulatedEntity.id, calendarDragonWordAchievementAccumulatedEntity.accumulatedIlluminationInfoList)

            findPositionOfFirstNode(calendarDragonWordAchievementAccumulatedEntity.accumulatedIlluminationInfoList)
        }
    }

    /**
     * 从列表中找出第一个未点亮的节点位置并滚动到该位置
     */
    private fun findPositionOfFirstNode(accumulatedIlluminationInfoList: List<CalendarDragonWordAchievementAccumulatedResponse.CalendarDragonWordAchievementAccumulatedEntity.AccumulatedLightingEntity>) {
        Handler(Looper.getMainLooper()).postDelayed({
            val index = accumulatedIlluminationInfoList.indexOfFirst { 0 == it.isReceive }
            if (0 <= index) {
                if (index + 3 <= accumulatedIlluminationInfoList.size - 1) {
                    binding.libReadLayoutCalendarDragonWordAccumulatedCheckInSchedule.smoothScrollToPosition(index + 3)
                } else {
                    binding.libReadLayoutCalendarDragonWordAccumulatedCheckInSchedule.smoothScrollToPosition(accumulatedIlluminationInfoList.size - 1)
                }
            }
        }, 500)
    }
}