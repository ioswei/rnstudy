package com.sisyphe.read.activities.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadDialogCalendarTimeMachineBinding

/**
 * 阅历时光穿梭弹窗
 */
class CalendarTimeMachineDialog(private val calendarTime: CalendarTime, private val onDismissListener: () -> Unit = {}) : BaseDialogFragment() {

    private var binding: LibReadDialogCalendarTimeMachineBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibReadDialogCalendarTimeMachineBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        when (calendarTime) {
            CalendarTime.PAST -> {
                binding?.libReadDialogCalendarTimeMachineMainCover?.loadSrcImage(
                    url = "",
                    errorResource = R.mipmap.lib_read_ic_calendar_time_machine_main_pciture_past,
                    placeResource = R.mipmap.lib_read_ic_calendar_time_machine_main_pciture_past,
                    radius = 12
                )
            }

            CalendarTime.FUTURE -> {
                binding?.libReadDialogCalendarTimeMachineMainCover?.loadSrcImage(
                    url = "",
                    errorResource = R.mipmap.lib_read_ic_calendar_time_machine_main_pciture_future,
                    placeResource = R.mipmap.lib_read_ic_calendar_time_machine_main_pciture_future,
                    radius = 12,
                )
            }
        }

        binding?.libReadDialogCalendarTimeMachineCloseButton?.setOnClickListener {
            onDismissListener()
            dismiss()
        }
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

    fun open(fm: FragmentManager) {
        show(fm, CalendarTimeMachineDialog::class.simpleName)
    }

    enum class CalendarTime {
        PAST,
        FUTURE
    }
}