package com.sisyphe.read.activities.dialog

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Parcelable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.poseidon.Poseidon
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadDialogCalendarEasterEggTipsBinding
import com.sisyphe.toolkit.CommonConstant
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * 阅历彩蛋通知弹窗
 */
class CalendarEasterEggTipsDialog(private val calendarSeries: CalendarSeries, private val onDismissListener: () -> Unit = {}) : BaseDialogFragment() {

    private var binding: LibReadDialogCalendarEasterEggTipsBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /* 进入该弹窗后就将当天相对应的阅历版本标记为已显示 */
    }

    private fun getTodayCalendarDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(System.currentTimeMillis() - Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L))
    }

    @Serializable
    @Parcelize
    data class CalendarEasterEggOpenFlag(
        var calendarSeries: CalendarSeries,
        var calendarDate: String
    ) : Parcelable

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibReadDialogCalendarEasterEggTipsBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        when (calendarSeries) {
            CalendarSeries.NORMAL -> {
                binding?.libReadDialogCalendarEasterEggTipsMainCover?.loadSrcImage(
                    url = "",
                    placeResource = R.mipmap.lib_read_ic_calendar_easter_egg_tips_main_pciture_normal,
                    errorResource = R.mipmap.lib_read_ic_calendar_easter_egg_tips_main_pciture_normal,
                    radius = 12
                )
            }

            CalendarSeries.DRAGON -> {
                binding?.libReadDialogCalendarEasterEggTipsMainCover?.loadSrcImage(
                    url = "",
                    errorResource = R.mipmap.lib_read_ic_calendar_easter_egg_tips_main_pciture_dragon,
                    placeResource = R.mipmap.lib_read_ic_calendar_easter_egg_tips_main_pciture_dragon,
                    radius = 12
                )
            }
        }

        Handler(Looper.getMainLooper()).postDelayed({
            onDismissListener()
            dismiss()
        }, 1500)
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }

    override fun getCancelable(): Boolean {
        return false
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getDimAmount(): Float {
        return .8f
    }

    fun open(fm: FragmentManager) {
        show(fm, CalendarEasterEggTipsDialog::class.simpleName)
    }
}