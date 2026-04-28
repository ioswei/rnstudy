package com.sisyphe.share.view.normal

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewTreeObserver.OnPreDrawListener
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.toChineseMouth
import com.sisyphe.framework.utils.getGreenCalendarDayPic
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibShareViewCalendarAnimContentNormViewBinding
import java.text.SimpleDateFormat
import java.util.Locale


/**
 * 新版阅历内容view
 * 共计2个版本
 */
class CalendarAnimContentNormView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var mCalendarEntity: CalendarListResponse.CalendarEntity? = null
    private val mDaySdf by lazy { SimpleDateFormat("d", Locale.CHINA) }
    private val mMouthSdf by lazy { SimpleDateFormat("M", Locale.CHINA) }
    private var mBinding: LibShareViewCalendarAnimContentNormViewBinding
    private val mWeekSdf by lazy { SimpleDateFormat("EEEE", Locale.CHINA) }

    init {
        mBinding = LibShareViewCalendarAnimContentNormViewBinding.inflate(LayoutInflater.from(context), this, true)
    }

    /**
     * 数据更新
     */
    fun update(calendarEntity: CalendarListResponse.CalendarEntity?) {
        this.mCalendarEntity = calendarEntity
        calendarEntity?.let {
            mBinding.libReadViewCalendarAnimViewDayDescribe.text = String.format("%s", calendarEntity.ask)
            mBinding.libReadViewCalendarAnimViewDayContent.apply {
                viewTreeObserver.addOnPreDrawListener(object : OnPreDrawListener {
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
            mBinding.libReadViewCalendarAnimContentViewAlertLeft.text = String.format("%s年·%s", calendarEntity.chineseEra?.let { chineseEra ->
                if (chineseEra.length > 2) {
                    chineseEra.substring(0, 2)
                } else {
                    chineseEra
                }
            }, calendarEntity.lunarCalendar)
            val chatter = if (calendarEntity.chatter == "") {
                "吃早餐 多运动 不熬夜 常反思"
            } else {
                calendarEntity.chatter
            }
            chatter.let { text ->
                val chatterText = text.replace("", "\n").trim()
                mBinding.libReadViewCalendarAnimContentViewAlertRight.text = chatterText
            }
            mBinding.libReadViewCalendarAnimContentViewAlertFestivalNorm.text = String.format("%s", calendarEntity.specialDay)
            mBinding.libReadViewCalendarAnimContentViewBook.loadSrcImage(
                url = it.appImgUrl,
                placeResource = R.mipmap.lib_framework_product_default,
                errorResource = R.mipmap.lib_framework_product_default,
            )

            showData(it)
        }
    }

    private fun showData(calendarEntity: CalendarListResponse.CalendarEntity) {
        calendarEntity.calendarDate.let {
            val dayCount = mDaySdf.format(calendarEntity.calendarDate)
            val mouth = mMouthSdf.format(calendarEntity.calendarDate)
            mBinding.libReadViewCalendarAnimViewTitleMouth.text = String.format("%s月", mouth.toChineseMouth())
            val week = mWeekSdf.format(calendarEntity.calendarDate)
            val specialDay = calendarEntity.specialDay
            //特殊日字体变红
            if (week == "星期六" || week == "星期日") {
                val specialColor = Color.parseColor("#B93A21")
                mBinding.libReadViewCalendarAnimViewDayDescribe.setTextColor(specialColor)
                mBinding.libReadViewCalendarAnimViewDay.setColorFilter(specialColor)
            } else {
                mBinding.libReadViewCalendarAnimViewDayDescribe.setTextColor(Color.parseColor("#046626"))
                mBinding.libReadViewCalendarAnimViewDay.clearColorFilter()
            }
            mBinding.libReadViewCalendarAnimViewTitle.text = week
            val index = dayCount.toInt() - 1
            mBinding.libReadViewCalendarAnimViewDay.setImageResource((index.toUInt()).getGreenCalendarDayPic())
        }
    }

}

