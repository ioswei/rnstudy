package com.sisyphe.read.activities

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ReadViewModel
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.button.LegoTextButton
import com.lego.button.LegoTextButtonSize
import com.lego.design.Lego
import com.lego.design.lego_design_body_03_400
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_black_5
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_03_500
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_04_500
import com.pocket.doraemon.screenWidth
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.event.LoginOutEvent
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.framework.view.BookFlippingFooterView
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.request.CalendarEasterEggRecordRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadActivityCalendarAchievementBinding
import com.sisyphe.read.activities.dialog.LitUpDialog
import com.sisyphe.read.viewModel.CalendarAchievementViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.alphaColor
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * 签到送积分页面
 */
@Route(path = Router.ActivityScope.CALENDAR_ACHIEVEMENT_ACTIVITY, name = "签到送积分页面")
@AndroidEntryPoint
class CalendarAchievementActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.IS_LIT_UP)
    @JvmField
    var isLitUp: Boolean = false

    private lateinit var binding: LibReadActivityCalendarAchievementBinding

    private val readViewModel: ReadViewModel by viewModels()

    private val calendarAchievementViewModel: CalendarAchievementViewModel by viewModels()

    private companion object {
        val SCROLL_THRESHOLD = screenWidth * 303 / 375 - 64.roundPx() - 44.roundPx() - statusBarHeight()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibReadActivityCalendarAchievementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        statusBarDarkModeFullScreen()
        setStatusBarColor(android.R.color.transparent)

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        binding.libReadActivityCalendarAchievementNavBack.apply {
            setOnClickListener { finish() }
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
        }

        binding.libReadActivityCalendarAchievementActionBar.apply {
            setBackgroundColor(alphaColor(Color.WHITE, 0.0))
            layoutParams = ConstraintLayout.LayoutParams(0, statusBarHeight() + 44.roundPx()).apply {
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            }
        }

        with(binding.libReadActivityCalendarAchievementRefreshView) {
            setEnableRefresh(false)
            setEnableLoadMore(true)
            setRefreshFooter(BookFlippingFooterView(context = context))

            setOnLoadMoreListener {
                calendarAchievementViewModel.setInLoadMore()
                calendarAchievementViewModel.calendarEasterEggRecordListForCompose(CalendarEasterEggRecordRequest(calendarAchievementViewModel.pageNum.intValue))
            }
        }

        with(binding.libReadActivityCalendarAchievementScrollView) {
            setOnScrollChangeListener { _, _, scrollY, _, _ ->
                val scrollPercent = BigDecimal(scrollY).divide(BigDecimal(SCROLL_THRESHOLD), 2, RoundingMode.HALF_EVEN).toDouble()
                if (scrollY in 0 until SCROLL_THRESHOLD) {
                    binding.libReadActivityCalendarAchievementActionBar.setBackgroundColor(alphaColor(Color.WHITE, scrollPercent))
                } else if (SCROLL_THRESHOLD == scrollY) {
                    binding.libReadActivityCalendarAchievementActionBar.setBackgroundColor(alphaColor(Color.WHITE, 1.0))
                } else {
                    binding.libReadActivityCalendarAchievementActionBar.setBackgroundColor(alphaColor(Color.WHITE, 1.0))
                }

                if (0.0 <= scrollPercent && scrollPercent < 0.5) {
                    binding.libReadActivityCalendarAchievementNavBack.setColorFilter(alphaColor(Color.WHITE, 1.0 - scrollPercent))
                    binding.libReadActivityCalendarAchievementTitle.setTextColor(Color.TRANSPARENT)
                    binding.libReadActivityCalendarAchievementRuleButton.setTextColor(alphaColor(Color.WHITE, 1.0 - scrollPercent))
                    this@CalendarAchievementActivity.setStatusBarColor(android.R.color.transparent)
                    this@CalendarAchievementActivity.statusBarDarkModeFullScreen()
                } else if (scrollPercent in 0.5..1.0) {
                    binding.libReadActivityCalendarAchievementNavBack.setColorFilter(alphaColor(Color.BLACK, scrollPercent))
                    binding.libReadActivityCalendarAchievementTitle.setTextColor(alphaColor(Color.BLACK, scrollPercent))
                    binding.libReadActivityCalendarAchievementRuleButton.setTextColor(alphaColor(Color.BLACK, scrollPercent))
                    this@CalendarAchievementActivity.setStatusBarColor(android.R.color.transparent)
                    this@CalendarAchievementActivity.statusBarLightModeFullScreen()
                }
            }
        }

        binding.libReadActivityCalendarContinuousCheckIn.apply {
            setOnVisibilityChangeListener {
                this.visibility = it

                if (View.VISIBLE == it || View.INVISIBLE == it) {
                    binding.libReadActivityCalendarAccumulatedCheckIn.apply {
                        layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                            setMargins(12.roundPx(), 0.roundPx(), 12.roundPx(), 0)
                        }
                    }
                } else {
                    binding.libReadActivityCalendarAccumulatedCheckIn.apply {
                        layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                            setMargins(12.roundPx(), (-40).roundPx(), 12.roundPx(), 0)
                        }
                    }
                }
            }
        }

        binding.libReadActivityCalendarAchievement.apply {
            setContent {
                val canLoadMore by remember { calendarAchievementViewModel.canLoadMore }
                val isInLoadMore by remember { calendarAchievementViewModel.isInLoadMore }

                calendarAchievementViewModel.calendarEasterEggRecordListTag.observeAsState()

                val calendarEasterEggRecordMapList = remember { calendarAchievementViewModel.calendarEasterEggRecordMapList }

                Column(
                    modifier = Modifier
                        .padding(bottom = lego_design_spacing_m)
                        .fillMaxWidth()
                        .background(color = androidx.compose.ui.graphics.Color.White, shape = RoundedCornerShape(8.dp))
                        .clip(shape = RoundedCornerShape(8.dp))
                        .padding(lego_design_spacing_s)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        LegoText(
                            text = "领取记录",
                            attribute = lego_design_title_04_500.copy(fontWeight = FontWeight.Bold),
                            color = lego_design_color_text_icon_black_2
                        )

                        LegoTextButton(
                            size = LegoTextButtonSize.SIZE_S,
                            contentStr = "龙字点亮记录",
                            color = lego_design_color_text_icon_black_3,
                            iconToContentMargin = 0.dp,
                            iconRight = {
                                Icon(
                                    imageVector = Lego.Default.ChevronRight(),
                                    contentDescription = null,
                                    tint = it
                                )
                            },
                        ) {
                            ARouter.getInstance()
                                .build(Router.ActivityScope.CALENDAR_DRAGON_WORD_ACHIEVEMENT_HISTORY_ACTIVITY)
                                .navigation()
                        }
                    }

                    calendarEasterEggRecordMapList.forEach { (title, calendarEasterEggRecordList) ->
                        LegoText(
                            text = title,
                            attribute = lego_design_label_03_500,
                            color = lego_design_color_text_icon_black_2,
                            modifier = Modifier
                                .padding(top = lego_design_spacing_s)
                                .fillMaxWidth()
                        )

                        calendarEasterEggRecordList.forEachIndexed { index, calendarEasterEggRecordEntity ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(
                                        top = if (0 == index) lego_design_spacing_xs else lego_design_spacing_s,
                                        bottom = if (calendarEasterEggRecordList.lastIndex == index) (lego_design_spacing_l - lego_design_spacing_s) else 0.dp
                                    )
                                    .fillMaxWidth()
                                    .clickable {
                                        when (calendarEasterEggRecordEntity.receiveType) {
                                            "1" -> {
                                                ARouter
                                                    .getInstance()
                                                    .build(Router.ActivityScope.vipIntegralList)
                                                    .navigation()
                                            }

                                            "2" -> {
                                                ARouter
                                                    .getInstance()
                                                    .build(Router.ActivityScope.couponListActivity)
                                                    .navigation()
                                            }

                                            "3" -> {
                                                jumpNewAction(
                                                    linkType = calendarEasterEggRecordEntity.linkType,
                                                    skipValue = calendarEasterEggRecordEntity.skipValue,
                                                    subSkipValue = calendarEasterEggRecordEntity.subSkipValue,
                                                    subSkipType = calendarEasterEggRecordEntity.subSkipType,
                                                    skipName = calendarEasterEggRecordEntity.skipName,
                                                    sourceName = ""
                                                )
                                            }
                                        }
                                    }
                            ) {
                                when (calendarEasterEggRecordEntity.receiveType) {
                                    "1" -> {
                                        Image(
                                            painter = painterResource(R.mipmap.lib_read_ic_easter_egg_integral_bg),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .width(48.dp.actualWidth())
                                                .aspectRatio(1f)
                                        )
                                    }

                                    "2" -> {
                                        Image(
                                            painter = painterResource(R.mipmap.lib_read_ic_easter_egg_coupon_bg),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .width(48.dp.actualWidth())
                                                .aspectRatio(1f)
                                        )
                                    }

                                    "3" -> {
                                        LegoImage(
                                            model = calendarEasterEggRecordEntity.imgUrl,
                                            error = painterResource(R.drawable.lib_read_ic_easter_egg_custom_bg),
                                            modifier = Modifier
                                                .width(48.dp.actualWidth())
                                                .aspectRatio(1f)
                                        )
                                    }
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    LegoText(
                                        text = calendarEasterEggRecordEntity.receiveTitle,
                                        attribute = lego_design_title_04_500,
                                        color = lego_design_color_text_icon_black_2,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    LegoText(
                                        text = "领取时间：${calendarEasterEggRecordEntity.receiveTime}",
                                        attribute = lego_design_label_03_400,
                                        color = lego_design_color_text_icon_black_4,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    if (!canLoadMore) {
                        LegoText(
                            text = "-\u0020到底了\u0020-",
                            attribute = lego_design_body_03_400,
                            color = lego_design_color_text_icon_black_5,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = lego_design_spacing_s)
                        )
                    }
                }

                LaunchedEffect(canLoadMore) {
                    binding.libReadActivityCalendarAchievementRefreshView.setEnableLoadMore(canLoadMore)
                }

                LaunchedEffect(isInLoadMore) {
                    if (!isInLoadMore) {
                        binding.libReadActivityCalendarAchievementRefreshView.finishLoadMore()
                    }
                }
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestCalendarAchievementMainPoster()
        requestLitUpHistory()

        if (isLitUp) {
            /* 显示签到的弹窗 */
            if (!supportFragmentManager.isStateSaved) {
                LitUpDialog().open(supportFragmentManager)
            }
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe
    fun onEvent(any: Any) {
        when (any) {
            is LoginOutEvent -> {
                finish()
            }
        }
    }

    /**
     * 请求头部海报
     */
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
                    response.response?.data?.let { calendarAchievementMainPosterEntity ->
                        binding.libReadActivityCalendarAppBar.loadSrcImage(url = calendarAchievementMainPosterEntity.topImageUrl)

                        binding.libReadActivityCalendarAchievementRuleButton.apply {
                            setOnClickListener {
                                jumpNewAction(
                                    linkType = calendarAchievementMainPosterEntity.linkType,
                                    skipName = calendarAchievementMainPosterEntity.skipName,
                                    skipValue = calendarAchievementMainPosterEntity.skipValue,
                                    subSkipType = calendarAchievementMainPosterEntity.subSkipType,
                                    subSkipValue = calendarAchievementMainPosterEntity.subSkipValue,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 请求领取记录
     */
    private fun requestLitUpHistory() {
        calendarAchievementViewModel.calendarEasterEggRecordListForCompose(CalendarEasterEggRecordRequest(calendarAchievementViewModel.pageNum.intValue))
    }

}