package com.sisyphe.read.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import android.view.animation.ScaleAnimation
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.manager.YearJudgmentManage
import com.sisyphe.framework.share.Type
import com.sisyphe.framework.view.datepicker.DateFormatUtils
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadViewCalendarAnimActionbarViewBinding
import com.sisyphe.share.entity.poster.CalendarAnimShareEntity
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getCalendarShareQrUrl
import com.totoro.Totoro
import com.totoro.config.doPosterChannelInvoke
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope


/**
 * 顶部标题
 */
@AndroidEntryPoint
class CalendarAnimActionBarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private var mBinding = LibReadViewCalendarAnimActionbarViewBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )

    private var mShareIsEnable = true

    private var mTabBarClickListener: TabBarClickListener? = null

    init {

        if (!YearJudgmentManage.isNewYear) {
            mBinding.libReadActivityNativeAnimCalendarGift.setOnClickListener {
                LoginJumpUtils.isLoginJump(context) {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.calendarEasterEggRecordListActivity)
                        .navigation()
                }
            }
        } else {
            mBinding.libReadViewCalendarAnimActionbarViewNewTitle.visibility = View.VISIBLE
            mBinding.libReadActivityNativeAnimCalendarGift.visibility = View.GONE
        }

        if (YearJudgmentManage.isNewYear) {
            mBinding.libReadViewCalendarAnimActionbarViewTitle.visibility = View.GONE
            mBinding.libReadViewCalendarAnimActionbarViewArrow.visibility = View.GONE
        } else {
            mBinding.libReadViewCalendarAnimActionbarViewTitle.setOnClickListener { mTabBarClickListener?.click() }
            mBinding.libReadViewCalendarAnimActionbarViewArrow.setOnClickListener { mTabBarClickListener?.click() }
        }
    }


    fun getNavBack(): ImageView {
        return mBinding.libReadActivityNativeAnimCalendarNavBack
    }

    fun getDatePickerButton(): ImageView {
        return mBinding.libReadActivityNativeAnimCalendarDatePickerButton
    }

    fun getGiftButton(): View {
        return mBinding.libReadActivityNativeAnimCalendarGift
    }

    /**
     * 播放礼盒宝箱动画
     */
    fun playGiftButtonAnimation() {
        mBinding.libReadActivityNativeAnimCalendarGift.startAnimation(
            ScaleAnimation(
                1.0f, 1.2f, 1.0f, 1.2f,
                Animation.RELATIVE_TO_SELF, .5F, Animation.RELATIVE_TO_SELF, .5f
            ).apply {
                duration = 150
                interpolator = LinearInterpolator()
                repeatCount = 1
                repeatMode = Animation.REVERSE
                fillAfter = false
            }
        )
    }

    fun getShareButton(): ImageView {
        return mBinding.libReadActivityNativeAnimCalendarShareButton
    }

    fun setShareEnable(isEnable: Boolean) {
        mShareIsEnable = isEnable
        if (isEnable) {
            mBinding.libReadActivityNativeAnimCalendarShareButton.setImageResource(R.drawable.lib_read_website_ic_share_select)
        } else {
            mBinding.libReadActivityNativeAnimCalendarShareButton.setImageResource(R.drawable.lib_read_website_ic_share_disable)
        }
    }

    /**
     * 回到今天按钮
     */
    fun getBackTodayIcon(): ImageView {
        return mBinding.libReadActivityNativeAnimCalendarBackTodayButton
    }


    fun getNavIcon(): ImageView {
        return mBinding.libReadActivityNativeAnimCalendarNavBack
    }


    fun isShowBackToday(isShow: Boolean) {
        if (!isShow) {
            mBinding.libReadActivityNativeAnimCalendarBackTodayButton.visibility = View.VISIBLE
        } else {
            mBinding.libReadActivityNativeAnimCalendarBackTodayButton.visibility = View.GONE
        }
    }


    fun setOpenState(isOpen: Boolean) {
        if (isOpen) {
            mBinding.libReadViewCalendarAnimActionbarViewArrow.rotation = 180f
        } else {
            mBinding.libReadViewCalendarAnimActionbarViewArrow.rotation = 0f
        }
    }


    /**
     * 设置分享数据
     */
    fun setData(
        data: CalendarListResponse.CalendarEntity?,
        calendarType: Int,
        commentIsEmpty: Boolean = true
    ) {

        if (!mShareIsEnable) {
            return
        }

        data?.let { showShare(it, calendarType, commentIsEmpty) }
    }

    private fun showShare(
        data: CalendarListResponse.CalendarEntity,
        calendarType: Int,
        commentIsEmpty: Boolean = true
    ) {
        Totoro.openPoster(
            context = context,
            posterType = if (commentIsEmpty) Type.PosterType.CALENDAR_ANIM_NO_COMMENT else Type.PosterType.CALENDAR_ANIM
        ) {
            setPosterEntity(
                CalendarAnimShareEntity(
                    calendarEntity = data,
                    calendarType = calendarType,
                    shareUrl = getCalendarShareQrUrl(
                        DateFormatUtils.long2Str(data.calendarDate, false),
                        (calendarType == 2)
                    )
                )
            )

            doPosterChannelInvoke {
//                if (PosterShareChannel.DOWNLOAD == it) {
//                    context.toast("保存到相册成功")
//                }
            }
        }
    }


    fun setTabBarClickListener(tabBarClickListener: TabBarClickListener) {
        mTabBarClickListener = tabBarClickListener
    }

    interface TabBarClickListener {
        fun click()
    }

}

