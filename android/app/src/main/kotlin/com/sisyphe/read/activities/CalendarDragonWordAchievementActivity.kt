package com.sisyphe.read.activities

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ReadViewModel
import com.pocket.doraemon.screenWidth
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.event.LoginOutEvent
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.mobile.databinding.LibReadActivityCalendarDragonWordAchievementBinding
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.alphaColor
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import java.math.BigDecimal
import java.math.RoundingMode

@Deprecated(
    message = "龙字签到页面于2024年12月31日废弃，2025年将启用新签到页面",
    replaceWith = ReplaceWith(
        expression = "CalendarAchievementActivity",
        imports = arrayOf("com.sisyphe.read.activities")
    ),
    level = DeprecationLevel.WARNING
)
@Route(path = Router.ActivityScope.calendarDragonWordAchievementActivity, name = "阅历龙字成就页面")
@AndroidEntryPoint
class CalendarDragonWordAchievementActivity : AppCompatActivity() {

    private lateinit var binding: LibReadActivityCalendarDragonWordAchievementBinding

    private val readViewModel: ReadViewModel by viewModels()

    private companion object {
        val SCROLL_THRESHOLD = screenWidth * 303 / 375 - 64.roundPx() - 44.roundPx() - statusBarHeight()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibReadActivityCalendarDragonWordAchievementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        statusBarDarkModeFullScreen()
        setStatusBarColor(android.R.color.transparent)

        EventBus.getDefault().register(this)

        binding.libReadActivityCalendarDragonWordAchievementNavBack.apply {
            setOnClickListener { onBackPressed() }
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
        }

        binding.libReadActivityCalendarDragonWordAchievementActionBar.apply {
            setBackgroundColor(alphaColor(Color.WHITE, 0.0))
            layoutParams = ConstraintLayout.LayoutParams(0, statusBarHeight() + 44.roundPx()).apply {
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            }
        }

        with(binding.libReadActivityCalendarDragonWordAchievementScrollView) {
            setOnScrollChangeListener { _, _, scrollY, _, _ ->
                val scrollPercent = BigDecimal(scrollY).divide(BigDecimal(SCROLL_THRESHOLD), 2, RoundingMode.HALF_EVEN).toDouble()
                if (scrollY in 0 until SCROLL_THRESHOLD) {
                    binding.libReadActivityCalendarDragonWordAchievementActionBar.setBackgroundColor(alphaColor(Color.WHITE, scrollPercent))
                } else if (SCROLL_THRESHOLD == scrollY) {
                    binding.libReadActivityCalendarDragonWordAchievementActionBar.setBackgroundColor(alphaColor(Color.WHITE, 1.0))
                } else {
                    binding.libReadActivityCalendarDragonWordAchievementActionBar.setBackgroundColor(alphaColor(Color.WHITE, 1.0))
                }

                if (0.0 <= scrollPercent && scrollPercent < 0.5) {
                    binding.libReadActivityCalendarDragonWordAchievementNavBack.setColorFilter(alphaColor(Color.WHITE, 1.0 - scrollPercent))
                    binding.libReadActivityCalendarDragonWordAchievementRuleButton.setTextColor(alphaColor(Color.WHITE, 1.0 - scrollPercent))
                    this@CalendarDragonWordAchievementActivity.setStatusBarColor(android.R.color.transparent)
                    this@CalendarDragonWordAchievementActivity.statusBarDarkModeFullScreen()
                } else if (scrollPercent in 0.5..1.0) {
                    binding.libReadActivityCalendarDragonWordAchievementNavBack.setColorFilter(alphaColor(Color.BLACK, scrollPercent))
                    binding.libReadActivityCalendarDragonWordAchievementRuleButton.setTextColor(alphaColor(Color.BLACK, scrollPercent))
                    this@CalendarDragonWordAchievementActivity.setStatusBarColor(android.R.color.transparent)
                    this@CalendarDragonWordAchievementActivity.statusBarLightModeFullScreen()
                }
            }
        }

        binding.libReadActivityCalendarDragonWordContinuousCheckIn.apply {
            setOnVisibilityChangeListener {
                this.visibility = it

                if (View.VISIBLE == it || View.INVISIBLE == it) {
                    binding.libReadActivityCalendarDragonWordAccumulatedCheckIn.apply {
                        layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                            setMargins(12.roundPx(), 4.roundPx(), 12.roundPx(), 0)
                        }
                    }
                } else {
                    binding.libReadActivityCalendarDragonWordAccumulatedCheckIn.apply {
                        layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                            setMargins(12.roundPx(), (-36).roundPx(), 12.roundPx(), 0)
                        }
                    }
                }
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestCalendarAchievementMainPoster()
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe
    fun onEvent(any: Any) {
        when (any) {
            is LoginOutEvent -> {
                onBackPressed()
            }
        }
    }

    private fun requestCalendarAchievementMainPoster() {
        readViewModel.requestCalendarAchievementMainPoster().observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    if (ErrorType.LOGIN_EXPIRE.code == response.errorResponse?.errorType) {
                        EventBus.getDefault().post(LoginOutEvent())
                    }
                    toast(response.errorResponse?.errorMessage)
                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let { calendarDragonWordAchievementMainPosterEntity ->
                        binding.libReadActivityCalendarDragonWordAppBar.loadSrcImage(url = calendarDragonWordAchievementMainPosterEntity.topImageUrl)

                        binding.libReadActivityCalendarDragonWordAchievementRuleButton.apply {
                            setOnClickListener {
                                jumpNewAction(
                                    linkType = calendarDragonWordAchievementMainPosterEntity.linkType,
                                    skipName = calendarDragonWordAchievementMainPosterEntity.skipName,
                                    skipValue = calendarDragonWordAchievementMainPosterEntity.skipValue,
                                    subSkipType = calendarDragonWordAchievementMainPosterEntity.subSkipType,
                                    subSkipValue = calendarDragonWordAchievementMainPosterEntity.subSkipValue,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

}