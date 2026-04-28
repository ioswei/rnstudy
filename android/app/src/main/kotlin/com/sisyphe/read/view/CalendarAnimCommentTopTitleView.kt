package com.sisyphe.read.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet

import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.toChineseMouth
import com.sisyphe.framework.utils.getGreenCalendarDayPic
import com.sisyphe.framework.utils.getOrangeCalendarDayPic
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.mobile.databinding.LibReadViewCalendarAnimCommentTopTitleViewBinding
import com.sisyphe.toolkit.roundPx
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import java.text.SimpleDateFormat
import java.util.Locale


/**
 * 评论置顶之后的布局
 */
class CalendarAnimCommentTopTitleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private var mBinding: LibReadViewCalendarAnimCommentTopTitleViewBinding =
        LibReadViewCalendarAnimCommentTopTitleViewBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )

    private val translationY = 300.roundPx()
    private val translationX = screenWidth / 2
    private val mMouthSdf by lazy { SimpleDateFormat("M", Locale.CHINA) }
    private val mDaySdf by lazy { SimpleDateFormat("d", Locale.CHINA) }
    private val mWeekSdf by lazy { SimpleDateFormat("EEEE", Locale.CHINA) }
    private var shareBlock: (() -> Unit)? = null

    init {
        mBinding.libReadViewCalendarAnimCommentTopTitleViewBookShare.setRepeatClickListener {
            shareBlock?.invoke()
        }
    }


    /**
     * 0-1
     * 1表示完全置顶
     */
    fun setSlideValue(value: Float) {
        val transValueY = translationY - (translationY * value)
        val transValueX = translationX - (translationX * value)

        //日历相关动画
        mBinding.libReadViewCalendarAnimCommentTopTitleViewBookBg.translationY = transValueY
        mBinding.libReadViewCalendarAnimCommentTopTitleViewBookBg.translationX = transValueX
        mBinding.libReadViewCalendarAnimCommentTopTitleViewBookBg.scaleX = 6f - (5f * value)
        mBinding.libReadViewCalendarAnimCommentTopTitleViewBookBg.scaleY = 6f - (5f * value)

        if (value == 1f) {
            showTitleView(true)
        } else {
            showTitleView(false)
        }
    }


    /**
     * 显示除了书本信息外所有东西
     */
    private fun showTitleView(isShow: Boolean) {
        if (isShow) {
            mBinding.libReadViewCalendarAnimCommentTopTitleViewBookTitle.visibility = View.VISIBLE
            mBinding.libReadViewCalendarAnimCommentTopTitleViewBookContent.visibility = View.VISIBLE
            mBinding.libReadViewCalendarAnimCommentTopTitleViewBookShare.visibility = View.VISIBLE
        } else {
            mBinding.libReadViewCalendarAnimCommentTopTitleViewBookTitle.visibility = View.GONE
            mBinding.libReadViewCalendarAnimCommentTopTitleViewBookContent.visibility = View.GONE
            mBinding.libReadViewCalendarAnimCommentTopTitleViewBookShare.visibility = View.GONE
        }
    }


    fun setData(data: CalendarListResponse.CalendarEntity, calendarType: Int = 0) {
        mBinding.libReadViewCalendarAnimCommentTopTitleViewBookContent.text = data.ask
        val mouth = mMouthSdf.format(data.calendarDate).toChineseMouth()
        mBinding.libReadViewCalendarAnimCommentTopTitleViewBookMouth.text =
            String.format("%s月", mouth)
        val date = mDaySdf.format(data.calendarDate)
        val index = date.toInt() - 1
        val week = mWeekSdf.format(data.calendarDate)
        val specialDay = data.specialDay

        //特殊日字体变红
        if (week == "星期六" || week == "星期日" || specialDay.isNotEmpty()) {
            val specialColor = Color.parseColor("#B93A21")
            mBinding.libReadViewCalendarAnimCommentTopTitleViewBookDay.setColorFilter(specialColor)
        } else {
            mBinding.libReadViewCalendarAnimCommentTopTitleViewBookDay.clearColorFilter()
        }
        if (calendarType == 2) {
            mBinding.libReadViewCalendarAnimCommentTopTitleViewBookDay.setImageResource((index.toUInt()).getOrangeCalendarDayPic())
        } else {
            mBinding.libReadViewCalendarAnimCommentTopTitleViewBookDay.setImageResource((index.toUInt()).getGreenCalendarDayPic())
        }
    }

    fun setShareBlock(shareBlock: (() -> Unit)) {
        this.shareBlock = shareBlock
    }

}

