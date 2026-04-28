package com.sisyphe.share.view.normal

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewTreeObserver
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.toChineseMouth
import com.sisyphe.framework.utils.getOrangeCalendarDayPic
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibShareViewCalendarAnimContentZodiacViewBinding
import com.sisyphe.toolkit.roundPx
import java.text.SimpleDateFormat
import java.util.Locale


/**
 * 新版阅历内容view
 * 共计2个版本
 */
class CalendarAnimContentZodiacView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val mDaySdf by lazy { SimpleDateFormat("d", Locale.CHINA) }
    private val mMouthSdf by lazy { SimpleDateFormat("M", Locale.CHINA) }
    private val mBinding = LibShareViewCalendarAnimContentZodiacViewBinding.inflate(LayoutInflater.from(context), this, true)
    private val mWeekSdf by lazy { SimpleDateFormat("EEEE", Locale.CHINA) }

    /**
     * 数据更新
     */
    fun update(calendarEntity: CalendarListResponse.CalendarEntity?) {
        calendarEntity?.let {
            mBinding.libReadViewCalendarAnimViewDayDescribe.text = String.format("%s", calendarEntity.ask)
            mBinding.libReadViewCalendarAnimViewDayContent.apply {
                viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
                    override fun onPreDraw(): Boolean {
                        viewTreeObserver.removeOnPreDrawListener(this)
                        mBinding.libReadViewCalendarAnimViewDayContent.apply {
                            val customLineHeight = if ("PBCM10" == Build.MODEL) {
                                /* OPPO R15x 实际行高是获取行高的1.3倍，所以这里做特殊处理 */
                                lineHeight * 1.3f
                            } else {
                                lineHeight
                            }
                            maxLines = (height / customLineHeight.toInt())
                        }
                        return false
                    }

                })
                text = String.format("        %s", calendarEntity.excerpt)
            }
            mBinding.libReadViewCalendarAnimContentViewBookTitle.text = String.format("《%s》", calendarEntity.bookName)
            mBinding.libReadViewCalendarAnimContentViewBookContent.text = String.format("%s", calendarEntity.author)
            mBinding.libReadViewCalendarAnimContentViewAlertLeft.text = String.format("%s", calendarEntity.lunarCalendar)
            val chatter = if (calendarEntity.chatter == "") {
                "吃早餐 多运动 不熬夜 常反思"
            } else {
                calendarEntity.chatter
            }
            chatter.let { text ->
                val chatterText = text.replace("", "\n").trim()
                mBinding.libReadViewCalendarAnimContentViewAlertRight.text = chatterText
            }
            mBinding.libReadViewCalendarAnimContentViewAlertFestival.text = String.format("%s", calendarEntity.specialDay)
            mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft0.text = it.chineseEra?.substring(0, 1)
            mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft1.text = it.chineseEra?.substring(1, 2)
            mBinding.libReadViewCalendarAnimContentViewDragonFount.loadSrcImage(
                url = it.shengxiaoUrl ?: ""
            )
            mBinding.libReadViewCalendarAnimContentViewBook.loadSrcImage(
                url = it.appImgUrl,
                placeResource = R.mipmap.lib_framework_product_default,
                errorResource = R.mipmap.lib_framework_product_default,
            )

            if (!it.isLitUp) {
                mBinding.libReadViewCalendarAnimContentViewDragonFount.alpha = 0.5f
            }
            showData(it)
        }
    }

    private fun showData(calendarEntity: CalendarListResponse.CalendarEntity) {
        calendarEntity.calendarDate.let {
            val dayCount = mDaySdf.format(calendarEntity.calendarDate)
            val mouth = mMouthSdf.format(calendarEntity.calendarDate)
            mBinding.libReadViewCalendarAnimViewTitleMouth.text = String.format("%s月", mouth.toChineseMouth())
            val week = mWeekSdf.format(calendarEntity.calendarDate)

            //特殊日字体变红
            if (week == "星期六" || week == "星期日") {
                val specialColor = Color.parseColor("#B93A21")
                mBinding.libReadViewCalendarAnimViewDayDescribe.setTextColor(specialColor)
                mBinding.libReadViewCalendarAnimViewDayImage.setColorFilter(specialColor)
                val grad = GradientDrawable()
                grad.setStroke(1.roundPx(), specialColor)
                grad.shape = GradientDrawable.OVAL

                if (mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft0.text.isNotEmpty()) {
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft0.background = grad
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft0.setTextColor(specialColor)
                }

                if (mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft1.text.isNotEmpty()) {
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft1.background = grad
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft1.setTextColor(specialColor)
                }


                if (mBinding.libReadViewCalendarAnimContentZodiacViewEraRight0.text.isNotEmpty()) {
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraRight0.background = grad
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraRight0.setTextColor(specialColor)
                }

                if (mBinding.libReadViewCalendarAnimContentZodiacViewEraRight1.text.isNotEmpty()) {
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraRight1.background = grad
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraRight1.setTextColor(specialColor)
                }
            } else {
                val normColor = Color.parseColor("#DBA45B")
                val grad = GradientDrawable()
                grad.setStroke(1.roundPx(), normColor)
                grad.shape = GradientDrawable.OVAL
                mBinding.libReadViewCalendarAnimViewDayDescribe.setTextColor(normColor)
                mBinding.libReadViewCalendarAnimViewDayImage.clearColorFilter()

                if (mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft0.text.isNotEmpty()) {
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft0.setTextColor(normColor)
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft0.background = grad
                }

                if (mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft1.text.isNotEmpty()) {
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft1.background = grad
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraLeft1.setTextColor(normColor)
                }

                if (mBinding.libReadViewCalendarAnimContentZodiacViewEraRight1.text.isNotEmpty()) {
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraRight1.background = grad
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraRight1.setTextColor(normColor)
                }

                if (mBinding.libReadViewCalendarAnimContentZodiacViewEraRight0.text.isNotEmpty()) {
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraRight0.background = grad
                    mBinding.libReadViewCalendarAnimContentZodiacViewEraRight0.setTextColor(normColor)
                }

            }
            mBinding.libReadViewCalendarAnimViewTitle.text = week
            val index = dayCount.toInt() - 1
            mBinding.libReadViewCalendarAnimViewDayImage.setImageResource((index.toUInt()).getOrangeCalendarDayPic())
        }
    }

}

