package com.sisyphe.share.view.poster

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibShareLayoutCalendarAnimDayBinding
import com.sisyphe.share.entity.poster.CalendarAnimShareEntity
import com.sisyphe.share.view.bus.PosterFooterView

class CalendarAnimDayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibShareLayoutCalendarAnimDayBinding.inflate(LayoutInflater.from(context), this, true)

    private var calendarEntity: CalendarListResponse.CalendarEntity? = null
    private var posterShareTracker: CalendarAnimShareEntity? = null

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }


    fun getOverlayViewDeclaration(): Class<out View> {
        return if (posterShareTracker?.calendarType == 2) {
            BgView::class.java
        } else {
            BgViewTwo::class.java
        }
    }

    fun render(posterShareTracker: CalendarAnimShareEntity) {
        this.posterShareTracker = posterShareTracker
        calendarEntity = posterShareTracker.calendarEntity
        bindData()
    }

    private fun bindData() {
        binding.libSharePosterCalenderOneStyleRoot.setBackgroundColor(
            if (posterShareTracker?.calendarType == 2) {
                Color.parseColor("#2C2F2D")
            } else {
                Color.parseColor("#046626")
            }
        )
        binding.libShareLayoutCalendarAnimDayNormal.apply {
            visibility = if (posterShareTracker?.calendarType == 2) GONE else VISIBLE
            if (posterShareTracker?.calendarType != 2) {
                update(calendarEntity)
            }
        }
        binding.libShareLayoutCalendarAnimDayZodiac.apply {
            visibility = if (posterShareTracker?.calendarType == 2) VISIBLE else GONE
            if (posterShareTracker?.calendarType == 2) {
                update(calendarEntity)
            }
        }
        binding.libShareLayoutCalendarAnimDayBottomView.apply {
            setRqcode(qrUrl = posterShareTracker?.shareUrl ?: "", descrip = "发现线上惜福阅历")
//            setTheme(PosterFooterView.Theme.WHITE)
//            setUrl(posterShareTracker?.shareUrl ?: "")
//            setDescription("发现更多阅历书摘")
        }
        binding.libShareLayoutCalendarAnimDayTop.apply {
            visibility = if (posterShareTracker?.calendarType == 2) VISIBLE else GONE
        }
        binding.libShareLayoutCalendarAnimDayTitle.apply {
            setImageResource(
                if (posterShareTracker?.calendarType == 2) {
                    R.mipmap.lib_share_ic_calendar_top_zodiac
                } else {
                    R.mipmap.lib_share_ic_calendar_top_normal
                }
            )
        }
    }

}
