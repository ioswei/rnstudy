package com.sisyphe.read.activities.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadDialogCalendarBadEasterEggBinding
import com.sisyphe.toolkit.Router

/**
 * 阅历坏彩蛋弹窗
 */
class CalendarBadEasterEggDialog(private val badType: BadType, private val onDismissListener: () -> Unit = {}) : BaseDialogFragment() {

    private var binding: LibReadDialogCalendarBadEasterEggBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibReadDialogCalendarBadEasterEggBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        when (badType) {
            BadType.EMPTY -> {
                binding?.libReadDialogCalendarBadEasterEggMainCover?.loadSrcImage(
                    url = "",
                    errorResource = R.mipmap.lib_read_ic_calendar_bad_easter_egg_main_picture_empty,
                    placeResource = R.mipmap.lib_read_ic_calendar_bad_easter_egg_main_picture_empty,
                    radius = 12
                )
                binding?.libReadDialogCalendarBadEasterEggToRecord?.visibility = View.GONE
                binding?.libReadDialogCalendarBadEasterEggToRecord?.setOnClickListener { /* empty implementation */ }
            }

            BadType.REPEAT -> {
                binding?.libReadDialogCalendarBadEasterEggMainCover?.loadSrcImage(
                    url = "",
                    placeResource = R.mipmap.lib_read_ic_calendar_bad_easter_egg_main_picture_repeat,
                    errorResource = R.mipmap.lib_read_ic_calendar_bad_easter_egg_main_picture_repeat,
                    radius = 12
                )
                binding?.libReadDialogCalendarBadEasterEggToRecord?.visibility = View.VISIBLE
                binding?.libReadDialogCalendarBadEasterEggToRecord?.setOnClickListener {
                    LoginJumpUtils.isLoginJump(requireContext()) {
                        ARouter.getInstance().build(Router.ActivityScope.calendarEasterEggRecordListActivity)
                            .navigation()
                    }
                }
            }
        }

        binding?.libReadDialogCalendarBadEasterEggCloseButton?.setOnClickListener {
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

    override fun getDimAmount(): Float {
        return .8f
    }

    fun open(fm: FragmentManager) {
        show(fm, CalendarEasterEggTipsDialog::class.simpleName)
    }

    enum class BadType {
        EMPTY,
        REPEAT
    }
}