package com.sisyphe.share.view.poster

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.framework.append
import com.sisyphe.framework.getSpecialDayName
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.toChineseWeek
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.mobile.databinding.LibShareLayoutCalendarAnimExtractBinding
import com.sisyphe.share.entity.poster.CalendarAnimShareEntity
import java.util.Calendar

class CalendarAnimExtractView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibShareLayoutCalendarAnimExtractBinding.inflate(LayoutInflater.from(context), this, true)

    private var calendarEntity: CalendarListResponse.CalendarEntity? = null

    private var posterShareTracker: CalendarAnimShareEntity? = null

    /**
     * 年月周日
     */
    private val selectDate = mutableMapOf<CalendarType, String>()

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    fun getOverlayViewDeclaration(): Class<out View> {
        return when (selectDate[CalendarType.Festival]) {
            "除夕", "春节", "元宵" -> BgRedView::class.java
            "清明" -> BgQMView::class.java
            "端午" -> BgDWView::class.java
            "中秋" -> BgZQView::class.java
            "七夕" -> BgQXView::class.java
            "国庆" -> BgGQView::class.java
            "重阳" -> BgCYView::class.java
            else -> {
                if (posterShareTracker?.calendarType == 2) {
                    BgView::class.java
                } else {
                    BgViewTwo::class.java
                }
            }
        }
    }

    fun render(posterShareTracker: CalendarAnimShareEntity) {
        this.posterShareTracker = posterShareTracker
        calendarEntity = posterShareTracker.calendarEntity
        calendarEntity?.calendarDate?.let {
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = it
            val mYear = calendar.get(Calendar.YEAR)
            val mMonth = calendar.get(Calendar.MONTH) + 1
            val mWeek = calendar.get(Calendar.DAY_OF_WEEK)
            val mDay = calendar.get(Calendar.DAY_OF_MONTH)

            initSelectDate(
                festival = "${mYear}-${mMonth.append()}-${mDay.append()}".getSpecialDayName(), year = mYear.toString(),
                month = mMonth.toString(), week = mWeek.toChineseWeek(), day = mDay.toString()
            )
        }
        bindData()
    }

    private fun bindData() {
        calendarEntity?.apply {
            val festival = selectDate[CalendarType.Festival]
            val month = selectDate[CalendarType.Month]
            val week = selectDate[CalendarType.Week]
            val day = selectDate[CalendarType.Day]

            val lunar = specialDay.ifEmpty {
                lunarCalendar
            }
            val problemToday = ask
            val productCoverUrl = appImgUrl
            val productName = bookName
            val productDesc = excerpt
            val productPublish = press
            val productAuthorName = author
            //阅历部分
            binding.libSharePosterCalenderOneStyleWeek.text = "$month" + "月/$week"
            binding.libSharePosterCalenderOneStyleDay.text = day.toString()
            binding.libSharePosterCalenderOneStyleLunar.text = lunar

            binding.libSharePosterCalenderOneStyleBookCover.loadSrcImage(
                url = productCoverUrl,
                onResourceReady = { view, bitmap ->
                    val width = bitmap.width
                    val height = bitmap.height
                    if (width >= height) {
                        view.scaleType = ImageView.ScaleType.FIT_CENTER
                    } else {
                        view.scaleType = ImageView.ScaleType.CENTER_CROP
                    }
                    view.setImageBitmap(bitmap)
                },
                onLoadCleared = { view ->
                    view.apply {
                        setImageResource(R.mipmap.lib_framework_new_book_pld)
                        scaleType = ImageView.ScaleType.FIT_XY
                    }
                }
            )

            binding.libSharePosterCalenderOneStyleBookCover.loadSrcImage(
                url = productCoverUrl,
                onResourceReady = { view, bitmap ->
                    val width = bitmap.width
                    val height = bitmap.height
                    if (width >= height) {
                        view.scaleType = ImageView.ScaleType.FIT_CENTER
                    } else {
                        view.scaleType = ImageView.ScaleType.CENTER_CROP
                    }
                    view.setImageBitmap(bitmap)
                },
                onLoadCleared = { view ->
                    view.apply {
                        setImageResource(R.mipmap.lib_framework_new_book_pld)
                        scaleType = ImageView.ScaleType.FIT_XY
                    }
                }
            )

            binding.libSharePosterCalenderOneStyleTitle.text = problemToday
            binding.libSharePosterCalenderOneStyleBookTitle.text = String.format("《%s》", productName)
            binding.libSharePosterCalenderOneStyleDes.text = productDesc
            binding.libSharePosterCalenderOneStyleBookPress.text = productPublish
            binding.libSharePosterCalenderOneStyleBookAuthor.text = productAuthorName
            binding.libSharePosterBottomView.apply {
                setRqcode(qrUrl = posterShareTracker?.shareUrl ?: "", descrip = "发现线上惜福阅历")
//                setTheme(PosterFooterView.Theme.WHITE)
//                setUrl(posterShareTracker?.shareUrl ?: "")
//                setDescription("发现更多阅历书摘")
            }
            festival?.let {
                setBackground(it)
            }
        }
    }

    private fun initSelectDate(festival: String, year: String, month: String, week: String, day: String) {
        selectDate[CalendarType.Festival] = festival
        selectDate[CalendarType.Year] = year
        selectDate[CalendarType.Month] = month
        selectDate[CalendarType.Week] = week
        selectDate[CalendarType.Day] = day
    }

    private fun setBackground(holiday: String) {
        when (holiday) {
            "除夕", "春节" -> binding.libSharePosterCalenderOneStyleBg.setImageResource(R.mipmap.lib_share_ic_cover_bg_cz_official)
            "元宵" -> binding.libSharePosterCalenderOneStyleBg.setImageResource(R.mipmap.lib_share_ic_cover_bg_yx_official)
            "清明" -> binding.libSharePosterCalenderOneStyleBg.setImageResource(R.mipmap.lib_share_ic_cover_bg_qm_official)
            "端午" -> binding.libSharePosterCalenderOneStyleBg.setImageResource(R.mipmap.lib_share_ic_cover_bg_dw_official)
            "中秋" -> binding.libSharePosterCalenderOneStyleBg.setImageResource(R.mipmap.lib_share_ic_cover_bg_zq_official)
            "七夕" -> binding.libSharePosterCalenderOneStyleBg.setImageResource(R.mipmap.lib_share_ic_cover_bg_qx_official)
            "国庆" -> binding.libSharePosterCalenderOneStyleBg.setImageResource(R.mipmap.lib_share_ic_cover_bg_gq_official)
            "重阳" -> binding.libSharePosterCalenderOneStyleBg.setImageResource(R.mipmap.lib_share_ic_cover_bg_cy_official)
            else -> binding.libSharePosterCalenderOneStyleRoot.setBackgroundColor(
                if (posterShareTracker?.calendarType == 2) {
                    binding.libSharePosterCalenderOneStyleBgBottom.visibility = VISIBLE
                    Color.parseColor("#2C2F2D")
                } else {
                    Color.parseColor("#046626")
                }
            )
        }
    }


    open class CalendarType {
        object Festival : CalendarType()
        object Year : CalendarType()
        object Month : CalendarType()
        object Week : CalendarType()
        object Day : CalendarType()
    }

}

class BgRedView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    init {
        setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_red)
    }
}

class BgQMView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    init {
        setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_qm)
    }
}

class BgDWView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    init {
        setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_dw)
    }
}

class BgZQView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    init {
        setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_zq)
    }
}

class BgQXView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    init {
        setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_qx)
    }
}

class BgGQView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    init {
        setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_gq)
    }
}

class BgCYView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    init {
        setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_cy)
    }
}
